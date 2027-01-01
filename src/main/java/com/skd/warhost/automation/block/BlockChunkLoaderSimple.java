package com.skd.warhost.automation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class BlockChunkLoaderSimple extends BlockBaseAutomation implements EntityBlock {
    private final Supplier<? extends BlockEntityType<?>> type;

    public BlockChunkLoaderSimple(Supplier<? extends BlockEntityType<?>> type) {
        super();
        this.type = type;
    }

    @Override
    public com.skd.warhost.core.block.BlockRotationHandler.RotationType getRotationType() {
        return com.skd.warhost.core.block.BlockRotationHandler.RotationType.NONE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type.get().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return (lvl, pos, st, be) -> {
            if (be instanceof com.skd.warhost.automation.tile.TileChunkLoaderSimple loader) {
                loader.tick();
            }
        };
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof com.skd.warhost.automation.tile.TileChunkLoaderSimple loader) {
            loader.onBlockBroken(state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
