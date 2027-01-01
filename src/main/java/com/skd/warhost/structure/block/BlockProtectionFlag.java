package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileProtectionFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlockProtectionFlag extends BlockFlag {
    public BlockProtectionFlag(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileProtectionFlag(Registration.PROTECTION_FLAG_BE.get(), pos, state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileProtectionFlag flag) {
            flag.onActivatedBy(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float original = super.getDestroyProgress(state, player, level, pos);
        if (level.getBlockEntity(pos) instanceof TileProtectionFlag flag) {
            return flag.getPlayerRelativeBlockHardness(player, original);
        }
        return original;
    }
}
