package com.skd.warhost.npc.block;

import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.tile.TileTownHall;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** 1.12 BlockTownHall. */
public class BlockTownHall extends BlockBaseNPC implements EntityBlock {
    public BlockTownHall() {
        super(BlockBehaviour.Properties.of().strength(2.0F).noOcclusion());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileTownHall(AWNPCBlocks.TOWN_HALL_BE.get(), pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != AWNPCBlocks.TOWN_HALL_BE.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> TileTownHall.serverTick(lvl, pos, st, (TileTownHall) be);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileTownHall townHall) {
            townHall.onBlockClicked(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block,
                                BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileTownHall townHall) {
            townHall.alarmActive = level.hasNeighborSignal(pos);
        }
    }
}
