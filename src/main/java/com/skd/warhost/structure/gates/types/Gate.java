package com.skd.warhost.structure.gates.types;

import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.gates.IGateType;
import com.skd.warhost.structure.init.AWStructureBlocks;
import com.skd.warhost.structure.init.AWStructureItems;
import com.skd.warhost.structure.init.AWStructureSounds;
import com.skd.warhost.structure.tile.TEGateProxy;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Base gate type and the registry of the seven original gate variants. */
public class Gate implements IGateType {
    private static final Gate[] GATE_TYPES = new Gate[16];
    public static final String GATE_TYPE_TAG = "gateType";

    private static final Gate BASIC_WOOD = new Gate(0, "_wood_1.png", AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE_BREAK.get(), 80).setName("gateBasicWood").setVariant(Variant.WOOD_BASIC);
    private static final Gate BASIC_IRON = new Gate(1, "_iron_1.png", AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE_BREAK.get(), 160).setName("gateBasicIron").setVariant(Variant.IRON_BASIC).setModel(1);
    private static final Gate SINGLE_WOOD = new GateSingle(4, "_wood_1.png", AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE_BREAK.get(), 80).setName("gateSingleWood").setVariant(Variant.WOOD_SINGLE);
    private static final Gate SINGLE_IRON = new GateSingle(5, "_iron_1.png", AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE_BREAK.get(), 160).setName("gateSingleIron").setVariant(Variant.IRON_SINGLE).setModel(1);
    private static final Gate DOUBLE_WOOD = new GateDouble(8, "_wood_1.png", AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE_BREAK.get(), 80).setName("gateDoubleWood").setVariant(Variant.WOOD_DOUBLE);
    private static final Gate DOUBLE_IRON = new GateDouble(9, "_iron_1.png", AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE.get(), AWStructureSounds.IRON_GATE_BREAK.get(), 160).setName("gateDoubleIron").setVariant(Variant.IRON_DOUBLE).setModel(1);
    private static final Gate ROTATING_BRIDGE = new GateRotatingBridge(12, "_bridge_wood_1.png", AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE.get(), AWStructureSounds.WOODEN_GATE_BREAK.get(), 80);

    private static final Map<String, Integer> GATE_ID_BY_NAME = new HashMap<>();

    static {
        GATE_ID_BY_NAME.put("gate.verticalWooden", 0);
        GATE_ID_BY_NAME.put("gate.verticalIron", 1);
        GATE_ID_BY_NAME.put("gate.singleWood", 4);
        GATE_ID_BY_NAME.put("gate.singleIron", 5);
        GATE_ID_BY_NAME.put("gate.doubleWood", 8);
        GATE_ID_BY_NAME.put("gate.doubleIron", 9);
        GATE_ID_BY_NAME.put("gate.drawbridge", 12);
    }

    public enum Variant {
        WOOD_BASIC, IRON_BASIC, WOOD_SINGLE, IRON_SINGLE, WOOD_DOUBLE, IRON_DOUBLE, WOOD_ROTATING
    }

    private final int globalID;
    protected String displayName = "";
    protected String tooltip = "";
    protected Variant variant = Variant.WOOD_BASIC;
    protected int maxHealth = 80;
    private int modelType = 0;
    public SoundEvent moveSound;
    public SoundEvent hurtSound;
    public SoundEvent breakSound;
    protected boolean canSoldierInteract = true;
    protected float moveSpeed = 0.5f * 0.05f;
    private final ResourceLocation textureLocation;

    public Gate(int id, String textureLocation, SoundEvent moveSound, SoundEvent hurtSound, SoundEvent breakSound, int maxHealth) {
        this.globalID = id;
        this.tooltip = "item.gate." + id + ".tooltip";
        if (id >= 0 && id < GATE_TYPES.length && GATE_TYPES[id] == null) {
            GATE_TYPES[id] = this;
        }
        this.textureLocation = ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/structure/gate/gate" + textureLocation);
        this.moveSound = moveSound;
        this.hurtSound = hurtSound;
        this.breakSound = breakSound;
        this.maxHealth = maxHealth;
    }

    protected final Gate setName(String name) {
        displayName = name;
        return this;
    }

    protected final Gate setVariant(Variant variant) {
        this.variant = variant;
        return this;
    }

    protected final Gate setModel(int type) {
        modelType = type;
        return this;
    }

    public Variant getVariant() {
        return variant;
    }

    public boolean isWood(Variant variant) {
        return variant == Variant.WOOD_BASIC || variant == Variant.WOOD_SINGLE || variant == Variant.WOOD_DOUBLE || variant == Variant.WOOD_ROTATING;
    }

    @Override
    public int getGlobalID() {
        return globalID;
    }

    @Override
    public int getModelType() {
        return modelType;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getTooltip() {
        return tooltip;
    }

    @Override
    public ItemStack getConstructingItem() {
        ItemStack stack = new ItemStack(AWStructureItems.GATE_SPAWNER.get());
        ItemData.putInt(stack, GATE_TYPE_TAG, globalID);
        return stack;
    }

    @Override
    public ItemStack getDisplayStack() {
        return getConstructingItem();
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    @Override
    public float getMoveSpeed() {
        return moveSpeed;
    }

    @Override
    public ResourceLocation getTexture() {
        return textureLocation;
    }

    @Override
    public boolean canActivate(EntityGate gate, boolean open) {
        return true;
    }

    @Override
    public boolean canSoldierActivate() {
        return canSoldierInteract;
    }

    public static String getGateNameFor(EntityGate gate) {
        int id = gate.getGateType().getGlobalID();
        for (Map.Entry<String, Integer> entry : GATE_ID_BY_NAME.entrySet()) {
            if (entry.getValue() == id) {
                return entry.getKey();
            }
        }
        return "gate.verticalWooden";
    }

    public static Gate getGateByName(String name) {
        return getGateByID(GATE_ID_BY_NAME.getOrDefault(name, 0));
    }

    public static Gate getGateByID(int id) {
        if (id >= 0 && id < GATE_TYPES.length && GATE_TYPES[id] != null) {
            return GATE_TYPES[id];
        }
        return BASIC_WOOD;
    }

    public void updateRenderBoundingBox(EntityGate gate) {
        if (gate.getRenderBoundingBox().getSize() == 0) {
            BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
            BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
            gate.setRenderBoundingBox(getRenderBoundingBox(gate, min, max));
        }
    }

    protected AABB getRenderBoundingBox(EntityGate gate, BlockPos min, BlockPos max) {
        return new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 2, max.getZ() + 1);
    }

    protected AABB getSlidRenderBoundingBox(EntityGate gate, BlockPos min, BlockPos max, double margin) {
        double minX = min.getX();
        double minY = min.getY();
        double minZ = min.getZ();
        double maxX = max.getX() + 1;
        double maxY = max.getY() + 1;
        double maxZ = max.getZ() + 1;
        Direction orientation = gate.gateOrientation;
        if (orientation == null || orientation.getAxis() == Direction.Axis.Z) {
            minX -= margin;
            maxX += margin;
        } else {
            minZ -= margin;
            maxZ += margin;
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public void setCollisionBoundingBox(EntityGate gate) {
        if (gate.pos1 == null || gate.pos2 == null) {
            return;
        }
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        if (gate.edgePosition > 0) {
            gate.setBoundingBox(new AABB(min.getX(), max.getY() + 0.5d, min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1));
        } else {
            gate.setBoundingBox(new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1));
        }
    }

    @Override
    public boolean arePointsValidPair(BlockPos pos1, BlockPos pos2) {
        return pos1.getX() == pos2.getX() || pos1.getZ() == pos2.getZ();
    }

    @Override
    public void setInitialBounds(EntityGate gate, BlockPos pos1, BlockPos pos2) {
        BlockPos min = BlockTools.getMin(pos1, pos2);
        BlockPos max = BlockTools.getMax(pos1, pos2);
        boolean wideOnXAxis = min.getX() != max.getX();
        float width = wideOnXAxis ? max.getX() - min.getX() + 1 : max.getZ() - min.getZ() + 1;
        float xOffset = wideOnXAxis ? width * 0.5f : 0.5f;
        float zOffset = wideOnXAxis ? 0.5f : width * 0.5f;
        gate.setPositions(min, max);
        gate.setRenderBoundingBox(getRenderBoundingBox(gate, min, max));
        gate.edgeMax = max.getY() - min.getY() + 1;
        gate.setPos(min.getX() + xOffset, min.getY(), min.getZ() + zOffset);
    }

    @Override
    public void onGateFinishOpen(EntityGate gate) {
    }

    @Override
    public void onGateStartClose(EntityGate gate) {
    }

    @Override
    public void onGateFinishClose(EntityGate gate) {
        if (gate.level().isClientSide()) {
            return;
        }
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        closeBetween(gate, min, max);
    }

    protected final void closeBetween(EntityGate gate, BlockPos min, BlockPos max) {
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            placeProxyIfNotPresent(gate, pos.immutable());
        }
        gate.setRenderedTilePos(min);
    }

    public void setRenderedTileIfNotPresent(EntityGate gate) {
        if (gate.getRenderedTilePos().isPresent()) {
            return;
        }
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            placeProxyIfNotPresent(gate, pos.immutable());
        }
        gate.setRenderedTilePos(min);
    }

    protected void placeProxyIfNotPresent(EntityGate gate, BlockPos pos) {
        Level level = gate.level();
        if (!level.getBlockState(pos).is(AWStructureBlocks.GATE_PROXY.get())) {
            if (!level.isEmptyBlock(pos)) {
                Block.dropResources(level.getBlockState(pos), level, pos);
            }
            level.setBlock(pos, AWStructureBlocks.GATE_PROXY.get().defaultBlockState(), 3);
        }
        if (level.getBlockEntity(pos) instanceof TEGateProxy proxy) {
            proxy.setOwner(gate.getUUID());
        }
    }

    public static Optional<EntityGate> constructGate(Level level, BlockPos pos1, BlockPos pos2, Gate type, Direction facing, Owner owner) {
        BlockPos min = BlockTools.getMin(pos1, pos2);
        BlockPos max = BlockTools.getMax(pos1, pos2);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!level.isEmptyBlock(pos)) {
                return Optional.empty();
            }
        }
        Direction rotatedFacing = facing;
        if (pos1.getX() == pos2.getX()) {
            if (facing == Direction.SOUTH || facing == Direction.NORTH) {
                rotatedFacing = facing.getClockWise();
            }
        } else if (pos1.getZ() == pos2.getZ() && (facing == Direction.EAST || facing == Direction.WEST)) {
            rotatedFacing = facing.getClockWise();
        }
        EntityGate gate = new EntityGate(com.skd.warhost.core.Registration.GATE.get(), level);
        gate.setGateType(type);
        gate.gateOrientation = rotatedFacing;
        type.setInitialBounds(gate, pos1, pos2);
        type.onGateFinishClose(gate);
        gate.setOwner(owner);
        return Optional.of(gate);
    }

    public static ItemStack getItemToConstruct(int type) {
        return getGateByID(type).getConstructingItem();
    }
}
