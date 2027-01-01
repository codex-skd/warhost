package com.skd.warhost.structure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ItemBlockInfo extends ItemBaseStructure {
    public ItemBlockInfo(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide()) {
            HitResult hit = player.pick(5.0d, 0.0f, false);
            if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                net.minecraft.world.level.block.state.BlockState state = world.getBlockState(pos);
                com.mojang.logging.LogUtils.getLogger().info("block: {}, state: {}",
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()), state);
                if (world.getBlockEntity(pos) != null) {
                    com.mojang.logging.LogUtils.getLogger().info("tile: {}", world.getBlockEntity(pos).getClass());
                }
            }
        }
        return InteractionResultHolder.success(stack);
    }
}
