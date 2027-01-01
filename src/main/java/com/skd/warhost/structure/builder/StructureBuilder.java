package com.skd.warhost.structure.builder;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.registry.StructureBlockRegistry;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.TemplateRuleEntityNpc;
import com.skd.warhost.structure.template.TemplateRuleGates;
import com.skd.warhost.structure.template.TemplateRuleVehicle;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Port of the original structure builder. The block placement order is the same as the 1.12
 * builder: four build passes (fixed blocks first), then entities. The legacy static helpers keep
 * the anchoring used by the existing port call sites.
 */
public class StructureBuilder implements com.skd.warhost.structure.api.IStructureBuilder {

    protected StructureTemplate template;
    protected Level world;
    protected BlockPos buildOrigin;
    protected Direction buildFace;
    protected int turns;
    protected int maxPriority = 3;
    protected int currentPriority;
    protected Vec3i curTempPos;
    protected BlockPos destination;

    protected StructureBB bb;

    private boolean isFinished = false;
    private String biomePath;
    private final Map<BlockPos, BlockState> statesToSetAgain = new HashMap<>();
    private final Map<BlockPos, BlockState> positionsToUpdate = new HashMap<>();
    private final Map<BlockPos, BlockState> comfortsBeds = new LinkedHashMap<>();

    public StructureBuilder(Level world, StructureTemplate template, Direction face, BlockPos pos) {
        this(world, template, face, pos, new StructureBB(pos, face, template));
    }

    public StructureBuilder(Level world, StructureTemplate template, Direction face, BlockPos buildKey, StructureBB bb) {
        this.world = world;
        this.template = template;
        this.buildFace = face;
        this.bb = bb;
        this.buildOrigin = buildKey;
        this.destination = BlockPos.ZERO;
        this.curTempPos = Vec3i.ZERO;
        this.currentPriority = 0;
        this.turns = (face.get2DDataValue() + 2) % 4;
        this.biomePath = getBiomePath(buildKey);
        incrementDestination();
    }

    /**
     * Legacy anchoring used by the 1.21 port before this step (origin is the minimum corner offset
     * by the template offset). Kept so the existing game tests keep their expected placement.
     */
    public StructureBuilder(Level world, StructureTemplate template, int turns, StructureBB bb) {
        this.world = world;
        this.template = template;
        this.bb = bb;
        this.buildOrigin = bb.min;
        this.destination = BlockPos.ZERO;
        this.curTempPos = Vec3i.ZERO;
        this.currentPriority = 0;
        this.turns = turns;
        this.buildFace = Direction.from2DDataValue((turns + 2) % 4);
        this.biomePath = getBiomePath(bb.min);
        incrementDestination();
    }

    protected StructureBuilder() {
        this.destination = BlockPos.ZERO;
        this.buildOrigin = BlockPos.ZERO;
        this.curTempPos = Vec3i.ZERO;
    }

    private String getBiomePath(BlockPos pos) {
        return world.getBiome(pos).unwrapKey().map(key -> key.location().getPath()).orElse("");
    }

    public StructureTemplate getTemplate() {
        return template;
    }

    public StructureBB getBoundingBox() {
        return bb;
    }

    public void setWorld(Level world) {
        this.world = world;
    }

    public Level getWorld() {
        return world;
    }

    public Direction getBuildFace() {
        return buildFace;
    }

    public void instantConstruction() {
        while (!this.isFinished()) {
            BlockState state = getStateAt(curTempPos);
            if (state != null) {
                placeCurrentPosition(state);
            } else if (currentPriority == 0) {
                placeAir();
            }
            increment();
        }
        setStateAgainForSpecialBlocks();
        placeMissingBedHalves();
        updateNeighbors();
        // The 1.21 biome storage is read-only through the section API, so biome replacement is
        // handled by the world-gen validator (see C1a deviation 8).
        this.placeEntities();
    }

    private BlockState getStateAt(Vec3i pos) {
        if (template.getTemplateData() == null) {
            return null;
        }
        int index = (pos.getY() * template.sizeX * template.sizeZ) + (pos.getZ() * template.sizeX) + pos.getX();
        if (index < 0 || index >= template.getTemplateData().length) {
            return null;
        }
        int ruleId = template.getTemplateData()[index];
        if (ruleId == 0) {
            return null;
        }
        String blockName = template.getBlockRules().get(ruleId);
        if (blockName == null) {
            return null;
        }
        String rawRuleData = template.getBlockRuleData().get(ruleId);
        BlockState state = rawRuleData != null
                ? BlockStateConverter.convertFromRuleData(rawRuleData)
                : BlockStateConverter.convert(blockName, 0);
        if (state.isAir()) {
            return null;
        }
        return state;
    }

    private void updateNeighbors() {
        for (Map.Entry<BlockPos, BlockState> entry : positionsToUpdate.entrySet()) {
            Block block = entry.getValue().getBlock();
            world.updateNeighborsAt(entry.getKey(), block);
            if (entry.getValue().hasAnalogOutputSignal()) {
                world.updateNeighbourForOutputSignal(entry.getKey(), block);
            }
            // Spread the update over the next 40 ticks in case a build placed a lot of redstone.
            world.scheduleTick(entry.getKey(), block, world.random.nextInt(40));
        }
    }

    private void setStateAgainForSpecialBlocks() {
        for (Map.Entry<BlockPos, BlockState> entry : statesToSetAgain.entrySet()) {
            world.setBlock(entry.getKey(), entry.getValue(), 2);
        }
    }

    private void placeEntities() {
        // Gates clear their cuboid and rebuild proxy blocks, so they must be placed before any
        // other entity rule that could be standing inside that cuboid. Vehicles and NPCs follow so
        // the generic entity rules are placed last.
        for (TemplateRuleEntityBase rule : template.getEntityRules()) {
            if (rule instanceof TemplateRuleGates) {
                placeEntity(rule);
            }
        }
        for (TemplateRuleEntityBase rule : template.getEntityRules()) {
            if (rule instanceof TemplateRuleVehicle || rule instanceof TemplateRuleEntityNpc) {
                placeEntity(rule);
            }
        }
        for (TemplateRuleEntityBase rule : template.getEntityRules()) {
            if (!(rule instanceof TemplateRuleGates) && !(rule instanceof TemplateRuleVehicle)
                    && !(rule instanceof TemplateRuleEntityNpc)) {
                placeEntity(rule);
            }
        }
    }

    private void placeEntity(TemplateRuleEntityBase rule) {
        BlockPos rulePos = rule.getPosition();
        if (rulePos == null) {
            return;
        }
        destination = BlockTools.rotateInArea(rulePos, template.sizeX, template.sizeZ, turns).offset(bb.min);
        rule.handlePlacement(world, turns, destination);
    }

    @Override
    public boolean placeBlock(BlockPos pos, BlockState state, int priority) {
        if (pos.getY() <= world.getMinBuildHeight() || pos.getY() >= world.getMaxBuildHeight()) {
            return false;
        }

        BlockState adjustedState = state;
        if (template.getValidationSettings() != null && template.getValidationSettings().isBlockSwap()) {
            adjustedState = getBiomeSpecificBlockState(state);
        }

        BlockState rotated = BlockTools.rotateFacing(adjustedState, turns);
        boolean result = world.setBlock(pos, rotated, 2);
        if (result) {
            if (isComfortsBed(rotated.getBlock())) {
                comfortsBeds.put(pos.immutable(), rotated);
            }
            if (DOUBLE_SET_BLOCKS.contains(rotated.getBlock())) {
                statesToSetAgain.put(pos, rotated);
            }
            if (rotated.isSignalSource()) {
                positionsToUpdate.put(pos, rotated);
            }
            if (!rotated.isAir()) {
                TemplateTileData.apply(world, pos, rotated, template.getBlockRuleData().get(getRuleIdAt(curTempPos)));
            }
        }
        return result;
    }

    private int getRuleIdAt(Vec3i pos) {
        if (template.getTemplateData() == null) {
            return 0;
        }
        int index = (pos.getY() * template.sizeX * template.sizeZ) + (pos.getZ() * template.sizeX) + pos.getX();
        return index >= 0 && index < template.getTemplateData().length ? template.getTemplateData()[index] : 0;
    }

    private void placeCurrentPosition(BlockState state) {
        if (StructureBlockRegistry.getBuildPass(state) == currentPriority) {
            this.placeRule(state);
        }
    }

    protected boolean increment() {
        if (isFinished) {
            return false;
        }
        if (incrementPosition()) {
            incrementDestination();
        } else {
            this.isFinished = true;
        }
        return !isFinished;
    }

    private void placeAir() {
        if (template.getValidationSettings() == null || !template.getValidationSettings().isPreserveBlocks()) {
            world.setBlock(destination, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    /**
     * Legacy Comforts templates store only one half of each hammock/sleeping bag. Vanilla removes a
     * lone bed half on the next neighbour update, so the missing half is placed after the whole
     * template has been built. A cell that already holds a template block is never overwritten.
     */
    void placeMissingBedHalves() {
        if (comfortsBeds.isEmpty()) {
            return;
        }
        List<Map.Entry<BlockPos, BlockState>> halves = new ArrayList<>(comfortsBeds.entrySet());
        comfortsBeds.clear();
        for (Map.Entry<BlockPos, BlockState> entry : halves) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            BedPart part = state.getValue(BedBlock.PART);
            Direction facing = state.getValue(BedBlock.FACING);
            Direction toOther = part == BedPart.FOOT ? facing : facing.getOpposite();
            BlockPos otherPos = pos.relative(toOther);
            if (!world.getBlockState(otherPos).isAir()) {
                continue;
            }
            BedPart otherPart = part == BedPart.FOOT ? BedPart.HEAD : BedPart.FOOT;
            world.setBlock(otherPos, state.setValue(BedBlock.PART, otherPart), 2);
        }
    }

    private static boolean isComfortsBed(Block block) {
        if (!(block instanceof BedBlock)) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (id == null || !"comforts".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        return path.startsWith("hammock_") || path.startsWith("sleeping_bag_");
    }

    void placeRule(BlockState state) {
        if (destination.getY() <= world.getMinBuildHeight()) {
            return;
        }
        this.placeBlock(destination, state, currentPriority);
    }

    void incrementDestination() {
        destination = BlockTools.rotateInArea(new BlockPos(curTempPos), template.sizeX, template.sizeZ, turns).offset(bb.min);
    }

    private boolean incrementPosition() {
        int currentX = curTempPos.getX();
        int currentY = curTempPos.getY();
        int currentZ = curTempPos.getZ();
        currentX++;
        if (currentX >= template.sizeX) {
            currentX = 0;
            currentZ++;
            if (currentZ >= template.sizeZ) {
                currentZ = 0;
                currentY++;
                if (currentY >= template.sizeY) {
                    currentY = 0;
                    currentPriority++;
                    if (currentPriority > maxPriority) {
                        currentPriority = 0;
                        return false;
                    }
                }
            }
        }
        curTempPos = new Vec3i(currentX, currentY, currentZ);
        return true;
    }

    public boolean isFinished() {
        return isFinished;
    }

    float getTotalBlocks() {
        return (float) template.sizeX * template.sizeZ * template.sizeY;
    }

    public float getPercentDoneWithPass() {
        float max = getTotalBlocks();
        float current = (float) curTempPos.getY() * (template.sizeX * template.sizeZ);
        current += curTempPos.getZ() * template.sizeX;
        current += curTempPos.getX();
        return current / max;
    }

    public int getPass() {
        return currentPriority;
    }

    public int getMaxPasses() {
        return maxPriority;
    }

    private BlockState getBiomeSpecificBlockState(BlockState originalBlockState) {
        if (biomePath == null || biomePath.isEmpty()) {
            return originalBlockState;
        }
        if (biomePath.contains("desert")) {
            if (originalBlockState.is(BlockTags.LOGS) || originalBlockState.is(Blocks.COBBLESTONE) || originalBlockState.is(Blocks.GRAVEL)) {
                return Blocks.SANDSTONE.defaultBlockState();
            }
            if (originalBlockState.is(BlockTags.PLANKS)) {
                return Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            }
            if (originalBlockState.is(Blocks.OAK_STAIRS) || originalBlockState.is(Blocks.STONE_STAIRS)) {
                return copyFacing(originalBlockState, Blocks.SANDSTONE_STAIRS.defaultBlockState());
            }
        } else if (biomePath.contains("taiga")) {
            if (originalBlockState.is(BlockTags.LOGS)) {
                return copyAxis(originalBlockState, Blocks.SPRUCE_LOG.defaultBlockState());
            }
            if (originalBlockState.is(BlockTags.PLANKS)) {
                return Blocks.SPRUCE_PLANKS.defaultBlockState();
            }
            if (originalBlockState.is(Blocks.OAK_STAIRS)) {
                return copyFacing(originalBlockState, Blocks.SPRUCE_STAIRS.defaultBlockState());
            }
            if (originalBlockState.is(Blocks.OAK_FENCE)) {
                return Blocks.SPRUCE_FENCE.defaultBlockState();
            }
        } else if (biomePath.contains("savanna")) {
            if (originalBlockState.is(BlockTags.LOGS)) {
                return copyAxis(originalBlockState, Blocks.ACACIA_LOG.defaultBlockState());
            }
            if (originalBlockState.is(BlockTags.PLANKS)) {
                return Blocks.ACACIA_PLANKS.defaultBlockState();
            }
            if (originalBlockState.is(Blocks.OAK_STAIRS)) {
                return copyFacing(originalBlockState, Blocks.ACACIA_STAIRS.defaultBlockState());
            }
            if (originalBlockState.is(Blocks.COBBLESTONE)) {
                return copyAxis(originalBlockState, Blocks.ACACIA_LOG.defaultBlockState());
            }
            if (originalBlockState.is(Blocks.OAK_FENCE)) {
                return Blocks.ACACIA_FENCE.defaultBlockState();
            }
        }
        return originalBlockState;
    }

    private static BlockState copyAxis(BlockState from, BlockState to) {
        if (from.hasProperty(RotatedPillarBlock.AXIS)) {
            return to.setValue(RotatedPillarBlock.AXIS, from.getValue(RotatedPillarBlock.AXIS));
        }
        return to;
    }

    private static BlockState copyFacing(BlockState from, BlockState to) {
        if (from.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return to.setValue(StairBlock.FACING, from.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }
        return to;
    }

    private static final Set<Block> DOUBLE_SET_BLOCKS = Set.of(Blocks.RAIL, Blocks.ACTIVATOR_RAIL, Blocks.DETECTOR_RAIL, Blocks.POWERED_RAIL);

    // ---------------------------------------------------------------------------------------------
    // Legacy static helpers kept for the existing port call sites (commands, game tests, scanner).
    // ---------------------------------------------------------------------------------------------

    public static void build(Level level, BlockPos origin, StructureTemplate template) {
        build(level, origin, template, 0);
    }

    public static void build(Level level, BlockPos origin, StructureTemplate template, int turns) {
        if (template.getTemplateData() == null) {
            return;
        }
        StructureBB bb = legacyBoundingBox(origin, template);
        new StructureBuilder(level, template, turns, bb).instantConstruction();
        BlockStateConverter.logAirFallbackSummary();
    }

    public static void buildTicked(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick) {
        buildTicked(level, origin, template, blocksPerTick, 0);
    }

    public static void buildTicked(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick, int turns) {
        StructureBB bb = legacyBoundingBox(origin, template);
        StructureBuildManager.enqueue(new StructureBuildTask(level, template, blocksPerTick <= 0 ? 256 : blocksPerTick, turns, bb));
    }

    private static StructureBB legacyBoundingBox(BlockPos origin, StructureTemplate template) {
        BlockPos min = origin.offset(-template.offsetX, -template.offsetY, -template.offsetZ);
        BlockPos max = min.offset(template.sizeX - 1, template.sizeY - 1, template.sizeZ - 1);
        return new StructureBB(min, max);
    }
}
