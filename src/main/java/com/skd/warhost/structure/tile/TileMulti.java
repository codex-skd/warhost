package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.block.BlockMulti;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/** Port of 1.12 TileMulti: a visible main block and invisible companion cells. */
public abstract class TileMulti extends BlockEntity {
    private static final String MAIN_BLOCK_POS_TAG = "mainBlockPos";
    private BlockPos mainBlockPos = null;

    protected TileMulti(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        writeNBT(compound);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        readNBT(compound);
    }

    protected void readNBT(CompoundTag compound) {
        if (compound.contains(MAIN_BLOCK_POS_TAG)) {
            mainBlockPos = BlockPos.of(compound.getLong(MAIN_BLOCK_POS_TAG));
        }
    }

    protected void writeNBT(CompoundTag compound) {
        if (mainBlockPos != null) {
            compound.putLong(MAIN_BLOCK_POS_TAG, mainBlockPos.asLong());
        }
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        writeNBT(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, net.minecraft.core.HolderLookup.Provider registries) {
        super.onDataPacket(net, pkt, registries);
        readNBT(pkt.getTag());
    }

    public void setMainBlockPos(BlockPos mainBlockPos) {
        this.mainBlockPos = mainBlockPos;
    }

    public Optional<BlockPos> getMainBlockPos() {
        return Optional.ofNullable(mainBlockPos);
    }

    public void onBlockBroken(BlockState state) {
        Optional<BlockPos> mainPos = getMainBlockPos();
        Level world = getLevel();
        if (world == null) {
            return;
        }
        if (mainPos.isPresent() && !mainPos.get().equals(worldPosition)) {
            BlockState mainState = world.getBlockState(mainPos.get());
            if (!mainState.isAir()) {
                if (world.getBlockEntity(mainPos.get()) instanceof TileMulti tileMulti) {
                    tileMulti.onBlockBroken(mainState);
                }
                world.removeBlock(mainPos.get(), false);
            }
            return;
        }
        for (BlockPos position : getAdditionalPositions(state)) {
            world.removeBlock(position, false);
        }
    }

    public abstract Set<BlockPos> getAdditionalPositions(BlockState state);

    protected <T, U extends TileMulti> T getValueFromMain(Class<U> teClass, Function<U, T> getValue, T value, Supplier<T> getDefaultValue) {
        Level world = getLevel();
        Optional<BlockPos> mainPos = getMainBlockPos();
        if (world == null || mainPos.isEmpty() || mainPos.get().equals(worldPosition)) {
            return value;
        }
        BlockEntity be = world.getBlockEntity(mainPos.get());
        return teClass.isInstance(be) ? getValue.apply(teClass.cast(be)) : getDefaultValue.get();
    }

    public void setPlacementDirection(Level world, BlockPos pos, BlockState state, Direction horizontalFacing, float rotationYaw) {
        // noop by default
    }

    public void setMainPosOnAdditionalBlocks() {
        Level world = getLevel();
        if (world == null) {
            return;
        }
        for (BlockPos additionalPos : getAdditionalPositions(world.getBlockState(worldPosition))) {
            if (world.getBlockEntity(additionalPos) instanceof TileMulti teAdditional) {
                teAdditional.setMainBlockPos(worldPosition);
            }
        }
    }

    public static double getMaxRenderDistanceSquared() {
        return 65536.0D;
    }
}
