package com.skd.warhost.core.item.compat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface SwingInterceptor {
    boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand);
}
