package com.skd.warhost.structure.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Items that draw a world-space preview box (1.12 IBoxRenderer). */
public interface IBoxRenderer {
    void renderBox(Player player, InteractionHand hand, ItemStack stack, PoseStack poseStack, VertexConsumer consumer, Vec3 cameraPos, float partialTick);
}
