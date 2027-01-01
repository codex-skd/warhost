package com.skd.warhost.automation.tile.torque.multiblock;

import com.skd.warhost.automation.block.BlockWindmillBlade;
import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.tile.torque.TileWindmillController;
import com.skd.warhost.core.tile.TileUpdatable;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 1.12 TileWindmillBlade; connected blade counting replaces BlockFinder cross scan. */
public class TileWindmillBlade extends TileUpdatable {
    private static final String IS_CONTROL_TAG = "isControl";
    private static final String CONTROL_POS_TAG = "controlPos";
    private static final String DIRECTION_TAG = "direction";
    private static final int MAX_ARM = 8;
    private static final int RENDER_CACHE_TICKS = 20;

    public enum BladeRenderKind {
        NONE,
        HUB,
        FURLED
    }

    private final double bladeRpt = 20.d * AWAutomationStatics.rpmToRpt;
    private BlockPos controlPos;
    private boolean isControl;
    protected float rotation;
    private float lastRotationDiff;
    private int windmillSize;
    private int sizeCheckTicks;
    public double energy;
    private Direction windmillDirection = Direction.NORTH;

    private BladeRenderKind renderKind = BladeRenderKind.FURLED;
    private int hubRadius;
    private Direction renderFront = Direction.NORTH;
    private Direction.Axis renderPlaneAxis = Direction.Axis.Z;
    private int renderCacheTicks;

    public TileWindmillBlade(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWindmillBlade(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_BLADE_BE.get(), pos, state);
    }

    public boolean isControl() {
        return isControl;
    }

    public boolean isFormed() {
        return controlPos != null;
    }

    public Direction getDirection() {
        return windmillDirection;
    }

    public int getWindmillSize() {
        return windmillSize;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public BladeRenderKind getRenderKind() {
        ensureRenderCache();
        return renderKind;
    }

    public int getHubRadius() {
        ensureRenderCache();
        return hubRadius;
    }

    public Direction getRenderFront() {
        ensureRenderCache();
        return renderFront;
    }

    public Direction.Axis getRenderPlaneAxis() {
        ensureRenderCache();
        return renderPlaneAxis;
    }

    public void ensureRenderCache() {
        if (renderCacheTicks <= 0) {
            renderCacheTicks = RENDER_CACHE_TICKS;
            computeRenderCache();
        }
    }

    public void blockPlaced() {
        validateSetup();
    }

    public void blockBroken() {
        if (level != null && !level.isClientSide()) {
            for (Direction direction : Direction.values()) {
                if (level.getBlockEntity(worldPosition.relative(direction)) instanceof TileWindmillBlade blade) {
                    blade.validateSetup();
                }
            }
        }
    }

    private void validateSetup() {
        if (level == null || level.isClientSide()) {
            return;
        }
        int radius = Math.max(hubRadiusAt(worldPosition, Direction.Axis.Z), hubRadiusAt(worldPosition, Direction.Axis.X));
        int size = radius >= 1 ? 1 + 4 * radius : 1;
        boolean changed = windmillSize != size || !isControl || !worldPosition.equals(controlPos);
        windmillSize = size;
        isControl = true;
        controlPos = worldPosition;
        if (changed) {
            setChanged();
            BlockTools.notifyBlockUpdate(this);
        }
    }

    public float getRotation(float delta) {
        return rotation - lastRotationDiff * (1 - delta);
    }

    public void tick() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide()) {
            if (--sizeCheckTicks <= 0) {
                sizeCheckTicks = 20;
                validateSetup();
            }
            if (isControl) {
                energy = windmillSize * AWAutomationStatics.windmill_per_size_output;
            }
        } else {
            if (isControl) {
                lastRotationDiff = (float) (bladeRpt * com.skd.warhost.core.util.Trig.TORADIANS);
                rotation = (rotation + lastRotationDiff) % (com.skd.warhost.core.util.Trig.PI * 2);
            }
            if (--renderCacheTicks <= 0) {
                renderCacheTicks = RENDER_CACHE_TICKS;
                computeRenderCache();
            }
        }
    }

    private void computeRenderCache() {
        renderKind = BladeRenderKind.FURLED;
        hubRadius = 0;
        renderFront = Direction.NORTH;
        renderPlaneAxis = Direction.Axis.Z;
        if (level == null || !level.isClientSide()) {
            return;
        }
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.Z, Direction.Axis.X}) {
            int[] arms = armLengths(worldPosition, axis);
            if (arms[0] >= 1 && arms[0] == arms[1] && arms[0] == arms[2] && arms[0] == arms[3]) {
                renderKind = BladeRenderKind.HUB;
                hubRadius = arms[0];
                renderPlaneAxis = axis;
                renderFront = frontForPlane(worldPosition, axis);
                return;
            }
        }
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.Z, Direction.Axis.X}) {
            if (isCoveredByHub(worldPosition, axis)) {
                renderKind = BladeRenderKind.NONE;
                renderPlaneAxis = axis;
                renderFront = frontForPlane(worldPosition, axis);
                return;
            }
        }
        Direction generatorDir = adjacentGeneratorDirection(worldPosition);
        if (generatorDir != null) {
            renderPlaneAxis = generatorDir.getAxis();
            renderFront = generatorDir.getOpposite();
            return;
        }
        boolean zNeighbor = isBlade(worldPosition.relative(Direction.NORTH)) || isBlade(worldPosition.relative(Direction.SOUTH));
        boolean xNeighbor = isBlade(worldPosition.relative(Direction.EAST)) || isBlade(worldPosition.relative(Direction.WEST));
        if (zNeighbor && !xNeighbor) {
            renderPlaneAxis = Direction.Axis.X;
            renderFront = Direction.WEST;
        }
    }

    private int[] armLengths(BlockPos pos, Direction.Axis normalAxis) {
        Direction horizontal = normalAxis == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        return new int[]{
                countArm(pos, horizontal),
                countArm(pos, horizontal.getOpposite()),
                countArm(pos, Direction.UP),
                countArm(pos, Direction.DOWN)
        };
    }

    private int countArm(BlockPos origin, Direction direction) {
        int count = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(origin.getX(), origin.getY(), origin.getZ());
        for (int i = 0; i < MAX_ARM; i++) {
            cursor.move(direction);
            if (!isBlade(cursor)) {
                break;
            }
            count++;
        }
        return count;
    }

    private boolean isCoveredByHub(BlockPos origin, Direction.Axis normalAxis) {
        Direction horizontal = normalAxis == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
        for (int du = -MAX_ARM; du <= MAX_ARM; du++) {
            for (int dv = -MAX_ARM; dv <= MAX_ARM; dv++) {
                if (du == 0 && dv == 0) {
                    continue;
                }
                candidate.set(origin.getX() + horizontal.getStepX() * du, origin.getY() + dv, origin.getZ() + horizontal.getStepZ() * du);
                if (!isBlade(candidate)) {
                    continue;
                }
                int radius = hubRadiusAt(candidate, normalAxis);
                if (radius >= 1 && Math.abs(du) <= radius && Math.abs(dv) <= radius) {
                    return true;
                }
            }
        }
        return false;
    }

    private int hubRadiusAt(BlockPos pos, Direction.Axis normalAxis) {
        Direction horizontal = normalAxis == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        int positive = countArm(pos, horizontal);
        if (positive < 1) {
            return 0;
        }
        if (countArm(pos, horizontal.getOpposite()) != positive) {
            return 0;
        }
        if (countArm(pos, Direction.UP) != positive) {
            return 0;
        }
        if (countArm(pos, Direction.DOWN) != positive) {
            return 0;
        }
        return positive;
    }

    private Direction frontForPlane(BlockPos pos, Direction.Axis normalAxis) {
        Direction along = normalAxis == Direction.Axis.Z ? Direction.SOUTH : Direction.EAST;
        for (Direction direction : new Direction[]{along, along.getOpposite()}) {
            if (level != null && level.getBlockEntity(pos.relative(direction)) instanceof TileWindmillController) {
                return direction.getOpposite();
            }
        }
        return normalAxis == Direction.Axis.Z ? Direction.NORTH : Direction.WEST;
    }

    private Direction adjacentGeneratorDirection(BlockPos pos) {
        if (level == null) {
            return null;
        }
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof TileWindmillController) {
                return direction;
            }
        }
        return null;
    }

    private boolean isBlade(BlockPos pos) {
        return level != null && level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof BlockWindmillBlade;
    }

    // Forge calls this method, NeoForge reaches it through the renderer.
    public AABB getRenderBoundingBox() {
        double minX = worldPosition.getX();
        double minY = worldPosition.getY();
        double minZ = worldPosition.getZ();
        double maxX = minX + 1d;
        double maxY = minY + 1d;
        double maxZ = minZ + 1d;
        if (getRenderKind() == BladeRenderKind.HUB) {
            int radius = getHubRadius() + 1;
            if (getRenderPlaneAxis() == Direction.Axis.X) {
                minZ -= radius;
                maxZ += radius;
                minX -= 1d;
                maxX += 1d;
            } else {
                minX -= radius;
                maxX += radius;
                minZ -= 1d;
                maxZ += 1d;
            }
            minY -= radius;
            maxY += radius;
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putBoolean(IS_CONTROL_TAG, isControl);
        tag.putInt("size", windmillSize);
        tag.putInt(DIRECTION_TAG, windmillDirection.ordinal());
        tag.putDouble("energy", energy);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(IS_CONTROL_TAG)) {
            isControl = tag.getBoolean(IS_CONTROL_TAG);
        }
        if (tag.contains("size")) {
            windmillSize = tag.getInt("size");
        }
        if (tag.contains(DIRECTION_TAG)) {
            windmillDirection = Direction.values()[Math.floorMod(tag.getInt(DIRECTION_TAG), Direction.values().length)];
        }
        if (tag.contains("energy")) {
            energy = tag.getDouble("energy");
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(IS_CONTROL_TAG, isControl);
        if (controlPos != null) {
            tag.putLong(CONTROL_POS_TAG, controlPos.asLong());
        }
        tag.putInt("size", windmillSize);
        tag.putInt(DIRECTION_TAG, windmillDirection.ordinal());
        tag.putDouble("energy", energy);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(CONTROL_POS_TAG)) {
            controlPos = BlockPos.of(tag.getLong(CONTROL_POS_TAG));
        }
        if (tag.contains(IS_CONTROL_TAG)) {
            isControl = tag.getBoolean(IS_CONTROL_TAG);
        }
        if (tag.contains("size")) {
            windmillSize = tag.getInt("size");
        }
        if (tag.contains(DIRECTION_TAG)) {
            windmillDirection = Direction.values()[Math.floorMod(tag.getInt(DIRECTION_TAG), Direction.values().length)];
        }
        if (tag.contains("energy")) {
            energy = tag.getDouble("energy");
        }
    }
}
