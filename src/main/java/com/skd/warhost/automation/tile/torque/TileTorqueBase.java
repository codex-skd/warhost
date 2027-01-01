package com.skd.warhost.automation.tile.torque;

import com.skd.warhost.automation.block.BlockTorqueBase;
import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.interfaces.ITorque.ITorqueTile;
import com.skd.warhost.core.tile.TileUpdatable;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileTorqueBase: neighbour cache, orientation and torque statistics. */
public abstract class TileTorqueBase extends TileUpdatable implements ITorqueTile, IInteractableTile, IRotatableTile {
    public static final int DIRECTION_LENGTH = Direction.values().length;
    private static final String ORIENTATION_TAG = "orientation";

    protected Direction orientation = Direction.NORTH;
    protected int networkUpdateTicks;
    protected double torqueIn;
    protected double torqueOut;
    protected double torqueLoss;
    protected double prevEnergy;
    protected boolean clientStateDirty;

    private ITorqueTile[] torqueCache;

    protected TileTorqueBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        orientation = facingFromState(state, orientation);
    }

    public final ITorqueTile[] getTorqueCache() {
        if (torqueCache != null) {
            return torqueCache;
        }
        ITorqueTile[] cache = new ITorqueTile[DIRECTION_LENGTH];
        if (level == null) {
            return cache;
        }
        boolean loaded = true;
        for (Direction direction : Direction.values()) {
            if (!canOutputTorque(direction) && !canInputTorque(direction)) {
                continue;
            }
            BlockPos offset = worldPosition.relative(direction);
            if (!level.isLoaded(offset)) {
                loaded = false;
                continue;
            }
            BlockEntity be = level.getBlockEntity(offset);
            if (be instanceof ITorqueTile tile) {
                cache[direction.ordinal()] = tile;
            }
        }
        if (loaded) {
            torqueCache = cache;
        }
        return cache;
    }

    public void onNeighborTileChanged() {
        invalidateTorqueCache();
        onNeighborCacheInvalidated();
    }

    protected final void invalidateTorqueCache() {
        torqueCache = null;
    }

    protected void onNeighborCacheInvalidated() {
    }

    @Override
    public final void setPrimaryFacing(Direction direction) {
        orientation = direction;
        onNeighborTileChanged();
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(com.skd.warhost.automation.block.BlockTorqueBase.FACING)) {
                level.setBlock(worldPosition, state.setValue(com.skd.warhost.automation.block.BlockTorqueBase.FACING, direction), 3);
            }
        }
        BlockTools.notifyBlockUpdate(this);
    }

    @Override
    public final Direction getPrimaryFacing() {
        return orientation;
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (level != null && !level.isClientSide() && player.getItemInHand(hand == null ? InteractionHand.MAIN_HAND : hand).isEmpty()) {
            player.displayClientMessage(Component.translatable("guistrings.automation.torque.values",
                    String.format("%.2f", getTotalTorque()), String.format("%.2f", torqueIn),
                    String.format("%.2f", torqueOut), String.format("%.2f", torqueLoss)).withStyle(ChatFormatting.GRAY), false);
        }
        return true;
    }

    protected abstract double getTotalTorque();

    protected void serverNetworkSynch() {
    }

    protected void clientNetworkUpdate() {
    }

    protected void updateRotation() {
    }

    protected void clientStateChanged() {
        clientStateDirty = true;
    }

    protected void serverNetworkUpdate() {
        if (--networkUpdateTicks <= 0) {
            networkUpdateTicks = AWAutomationStatics.energyMinNetworkUpdateFrequency;
            serverNetworkSynch();
            if (clientStateDirty) {
                clientStateDirty = false;
                BlockTools.notifyBlockUpdate(this);
            }
        }
    }

    protected final double transferPowerTo(Direction from) {
        ITorqueTile[] cache = getTorqueCache();
        ITorqueTile target = cache[from.ordinal()];
        if (target instanceof BlockEntity be && be.isRemoved()) {
            invalidateTorqueCache();
            cache = getTorqueCache();
            target = cache[from.ordinal()];
        }
        if (target != null && target.canInputTorque(from.getOpposite())) {
            return drainTorque(from, target.addTorque(from.getOpposite(), getMaxTorqueOutput(from)));
        }
        return 0;
    }

    protected final double applyPowerDrain(com.skd.warhost.core.interfaces.ITorque.TorqueCell cell) {
        double energy = cell.getEnergy();
        cell.setEnergy(energy * cell.getEfficiency());
        return cell.getEnergy() - energy;
    }

    protected final float getRenderRotation(double rotation, double lastRotationDiff, float partialTicks) {
        return (float) (rotation - (lastRotationDiff * (1 - partialTicks)));
    }

    /** Called by the block ticker. */
    public void tick() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide()) {
            serverNetworkUpdate();
            tickServer();
        } else {
            clientNetworkUpdate();
            updateRotation();
        }
    }

    protected void tickServer() {
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        Direction newOrientation = facingFromState(state, orientation);
        if (newOrientation != orientation) {
            orientation = newOrientation;
            onNeighborTileChanged();
        }
    }

    private static Direction facingFromState(BlockState state, Direction fallback) {
        return state.hasProperty(BlockTorqueBase.FACING) ? state.getValue(BlockTorqueBase.FACING) : fallback;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        Direction previous = orientation;
        super.loadAdditional(tag, registries);
        if (tag.contains(ORIENTATION_TAG)) {
            orientation = Direction.values()[Math.floorMod(tag.getInt(ORIENTATION_TAG), Direction.values().length)];
        }
        orientation = facingFromState(getBlockState(), orientation);
        if (orientation != previous) {
            onNeighborTileChanged();
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(ORIENTATION_TAG)) {
            orientation = Direction.values()[Math.floorMod(tag.getInt(ORIENTATION_TAG), Direction.values().length)];
        }
        orientation = facingFromState(getBlockState(), orientation);
    }
}
