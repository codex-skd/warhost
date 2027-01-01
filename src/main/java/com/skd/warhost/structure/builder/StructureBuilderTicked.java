package com.skd.warhost.structure.builder;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.core.util.MathUtils;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.registry.StructureBlockRegistry;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port of the 1.12 ticked builder: first the whole bounding box is cleared (one block and one
 * drop per tick at most), then blocks are placed one at a time following the four build passes.
 */
public class StructureBuilderTicked extends StructureBuilder {
    private static final String CLEAR_POS_TAG = "clearPos";
    private static final String CLEARED_TAG = "cleared";
    private static final String CURRENT_PRIORITY_TAG = "currentPriority";
    private static final String DESTINATION_TAG = "destination";
    public boolean invalid = false;
    private boolean hasClearedArea;
    private BlockPos clearPos;

    public StructureBuilderTicked(Level world, StructureTemplate template, Direction face, BlockPos pos) {
        super(world, template, face, pos);
        clearPos = new BlockPos(bb.min.getX(), bb.max.getY(), bb.min.getZ());
    }

    public StructureBuilderTicked(Level world, StructureTemplate template, int turns, StructureBB bb) {
        super(world, template, turns, bb);
        clearPos = new BlockPos(bb.min.getX(), bb.max.getY(), bb.min.getZ());
    }

    public StructureBuilderTicked(Level world, StructureTemplate template, Direction face, BlockPos pos, StructureBB bb) {
        super(world, template, face, pos, bb);
        clearPos = new BlockPos(bb.min.getX(), bb.max.getY(), bb.min.getZ());
    }

    public StructureBuilderTicked() {
        // nbt constructor
    }

    public void tick() {
        if (!hasClearedArea) {
            while (!breakClearTargetBlock()) {
                if (!incrementClear()) {
                    hasClearedArea = true;
                    break;
                }
            }
            if (!incrementClear()) {
                hasClearedArea = true;
            }
        } else if (!this.isFinished()) {
            while (!this.isFinished()) {
                if (placeAtCurrentPos()) {
                    break;
                }
            }
            increment();
        }
        if (this.isFinished()) {
            placeMissingBedHalves();
        }
    }

    private boolean placeAtCurrentPos() {
        BlockState state = getStateForTick(curTempPos);
        if (state == null || !com.skd.warhost.structure.api.TemplateRuleBlock.placeInSurvival(state)
                || StructureBlockRegistry.getBuildPass(state) != currentPriority) {
            increment();
        } else {
            placeRule(state);
            return true;
        }
        return false;
    }

    private BlockState getStateForTick(Vec3i pos) {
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
        return state.isAir() ? null : state;
    }

    private boolean breakClearTargetBlock() {
        return BlockTools.breakBlockAndDrop(world, clearPos);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private boolean incrementClear() {
        clearPos = clearPos.east();
        if (clearPos.getX() > bb.max.getX()) {
            clearPos = new BlockPos(bb.min.getX(), clearPos.getY(), clearPos.getZ());
            clearPos = clearPos.south();
            if (clearPos.getZ() > bb.max.getZ()) {
                clearPos = new BlockPos(bb.min.getX(), clearPos.below().getY(), bb.min.getZ());
                return clearPos.getY() >= bb.min.getY();
            }
        }
        return true;
    }

    public void readFromNBT(CompoundTag tag) {
        String name = tag.getString("name");
        StructureTemplate loaded = StructureTemplateManager.get(name);
        if (loaded != null) {
            this.template = loaded;
            curTempPos = MathUtils.fromLong(tag.getLong("pos"));
            this.clearPos = BlockPos.of(tag.getLong(CLEAR_POS_TAG));
            this.hasClearedArea = tag.getBoolean(CLEARED_TAG);
            this.turns = tag.getInt("turns");
            this.buildFace = Direction.from3DDataValue(tag.getByte("buildFace"));
            this.maxPriority = tag.getInt("maxPriority");
            this.currentPriority = tag.getInt(CURRENT_PRIORITY_TAG);
            this.destination = BlockPos.of(tag.getLong(DESTINATION_TAG));

            this.bb = new StructureBB(BlockPos.of(tag.getLong("bbMin")), BlockPos.of(tag.getLong("bbMax")));
            this.buildOrigin = BlockPos.of(tag.getLong("buildOrigin"));
            incrementDestination();
        } else {
            invalid = true;
        }
    }

    public void writeToNBT(CompoundTag tag) {
        tag.putString("name", template.name);
        tag.putByte("face", (byte) getBuildFace().get3DDataValue());
        tag.putInt("turns", turns);
        tag.putInt("maxPriority", maxPriority);
        tag.putInt(CURRENT_PRIORITY_TAG, currentPriority);
        tag.putLong("pos", MathUtils.toLong(curTempPos));
        tag.putLong(CLEAR_POS_TAG, clearPos.asLong());
        tag.putBoolean(CLEARED_TAG, hasClearedArea);
        tag.putLong(DESTINATION_TAG, destination.asLong());

        tag.putLong("buildOrigin", buildOrigin.asLong());
        tag.putLong("bbMin", bb.min.asLong());
        tag.putLong("bbMax", bb.max.asLong());
    }

    public CompoundTag serializeProgressData() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(CURRENT_PRIORITY_TAG, currentPriority);
        tag.putLong("pos", MathUtils.toLong(curTempPos));
        tag.putLong(CLEAR_POS_TAG, clearPos.asLong());
        tag.putBoolean(CLEARED_TAG, hasClearedArea);
        tag.putLong(DESTINATION_TAG, destination.asLong());
        return tag;
    }

    public void deserializeProgressData(CompoundTag tag) {
        currentPriority = tag.getInt(CURRENT_PRIORITY_TAG);
        curTempPos = MathUtils.fromLong(tag.getLong("pos"));
        clearPos = BlockPos.of(tag.getLong(CLEAR_POS_TAG));
        hasClearedArea = tag.getBoolean(CLEARED_TAG);
        destination = BlockPos.of(tag.getLong(DESTINATION_TAG));
    }

    public float getPercentDoneClearing() {
        float max = getTotalBlocks();
        BlockPos relativeClearPos = clearPos.offset(-bb.min.getX(), -bb.max.getY(), -bb.min.getZ());
        float current = (float) -relativeClearPos.getY() * (bb.getXSize() * bb.getZSize());
        current += relativeClearPos.getZ() * bb.getXSize();
        current += relativeClearPos.getX();
        return current / max;
    }

    public boolean hasClearedArea() {
        return hasClearedArea;
    }
}
