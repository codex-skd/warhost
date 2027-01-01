package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 1.12 TileWaterwheelGenerator, water detection adapted to fluid tags. */
public class TileWaterwheelGenerator extends TileTorqueSingleCell {
    public float wheelRotation;
    public float lastWheelRotationDiff;
    public boolean validSetup;

    private final float rotTick;
    private byte rotationDirection = 1;
    private int updateTick;
    private boolean syncedValidSetup;
    private byte syncedRotationDirection = 1;

    public TileWaterwheelGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        torqueCell = new TorqueCell(0, 4, AWAutomationStatics.low_transfer_max, AWAutomationStatics.low_efficiency_factor);
        rotTick = 20 * AWAutomationStatics.rpmToRpt;
    }

    public TileWaterwheelGenerator(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WATERWHEEL_BE.get(), pos, state);
    }

    @Override
    protected double getEfficiency() {
        return AWAutomationStatics.low_efficiency_factor;
    }

    @Override
    protected double getMaxTransfer() {
        return 4.d;
    }

    @Override
    protected void tickServer() {
        if (--updateTick <= 0) {
            updateTick = 20;
            validSetup = validateBlocks();
        }
        if (validSetup) {
            torqueCell.setEnergy(torqueCell.getEnergy() + AWAutomationStatics.waterwheel_generator_output);
        }
        super.tickServer();
    }

    private boolean validateBlocks() {
        Direction direction = orientation.getOpposite();
        BlockPos inner = worldPosition.relative(direction);
        if (!level.getBlockState(inner).isAir() || !level.getBlockState(inner.above()).isAir()) {
            return false;
        }
        int water = 0;
        for (Direction side : new Direction[]{direction.getClockWise(), direction.getCounterClockWise()}) {
            for (int y = -1; y <= 1; y++) {
                if (level.getFluidState(inner.relative(side, 1).offset(0, y, 0)).is(FluidTags.WATER)) {
                    water++;
                }
            }
        }
        if (water > 0) {
            rotationDirection = (byte) (inner.getX() % 2 == 0 ? 1 : -1);
        }
        return water >= 2;
    }

    @Override
    protected void updateRotation() {
        super.updateRotation();
        if (validSetup) {
            lastWheelRotationDiff = rotTick * rotationDirection * com.skd.warhost.core.util.Trig.TORADIANS;
            wheelRotation += lastWheelRotationDiff;
            wheelRotation %= com.skd.warhost.core.util.Trig.PI * 2;
        } else {
            lastWheelRotationDiff = 0;
        }
    }

    @Override
    protected void serverNetworkSynch() {
        super.serverNetworkSynch();
        if (validSetup != syncedValidSetup || rotationDirection != syncedRotationDirection) {
            syncedValidSetup = validSetup;
            syncedRotationDirection = rotationDirection;
            clientStateChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("validSetup", validSetup);
        tag.putByte("rotationDirection", rotationDirection);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("validSetup")) {
            validSetup = tag.getBoolean("validSetup");
        }
        if (tag.contains("rotationDirection")) {
            rotationDirection = tag.getByte("rotationDirection");
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putBoolean("validSetup", validSetup);
        tag.putByte("rotationDirection", rotationDirection);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains("validSetup")) {
            validSetup = tag.getBoolean("validSetup");
        }
        if (tag.contains("rotationDirection")) {
            rotationDirection = tag.getByte("rotationDirection");
        }
    }

    // Forge calls this method, NeoForge reaches it through the renderer.
    public AABB getRenderBoundingBox() {
        BlockPos pos = worldPosition;
        Direction.Axis axis = orientation.getAxis();
        BlockPos behind = pos.relative(orientation.getOpposite());
        double minX = Math.min(pos.getX(), behind.getX());
        double maxX = Math.max(pos.getX(), behind.getX()) + 1d;
        double minY = Math.min(pos.getY(), behind.getY());
        double maxY = Math.max(pos.getY(), behind.getY()) + 1d;
        double minZ = Math.min(pos.getZ(), behind.getZ());
        double maxZ = Math.max(pos.getZ(), behind.getZ()) + 1d;
        if (axis != Direction.Axis.X) {
            minX -= 1d;
            maxX += 1d;
        }
        if (axis != Direction.Axis.Y) {
            minY -= 1d;
            maxY += 1d;
        }
        if (axis != Direction.Axis.Z) {
            minZ -= 1d;
            maxZ += 1d;
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public float getClientOutputRotation(Direction from, float delta) {
        return from == orientation.getOpposite()
                ? getRenderRotation(wheelRotation, lastWheelRotationDiff, delta)
                : super.getClientOutputRotation(from, delta);
    }
}
