package com.skd.warhost.structure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Set;

public class ItemConstructionToolLakes extends ItemBaseStructure {
    public ItemConstructionToolLakes(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        HitResult hitResult = player.pick(5.0d, 0.0f, true);
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = blockHit.getBlockPos();
        if (!world.getBlockState(pos).canBeReplaced()) {
            return InteractionResultHolder.pass(stack);
        }
        BlockState state = world.getBlockState(pos);
        Set<BlockPos> blocks = new FloodFillPathfinder(world, pos, state.getBlock(), state, false, true).doFloodFill();
        for (BlockPos p : blocks) {
            world.setBlock(p, Blocks.WATER.defaultBlockState(), 3);
        }
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }
}
