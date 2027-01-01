package com.skd.warhost.npc.client;

import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.core.util.RayTraceUtils;
import com.skd.warhost.npc.item.ItemCommandBaton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/** 1.12 RenderCommandOverlay: commanded NPC list and current baton target. */
@EventBusSubscriber(modid = "warhost", value = Dist.CLIENT)
public final class NpcCommandOverlayRenderer {
    private NpcCommandOverlayRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null) {
            return;
        }
        ItemStack baton = EntityTools.getItemFromEitherHand(player, ItemCommandBaton.class);
        if (baton.isEmpty()) {
            return;
        }
        HitResult target = RayTraceUtils.getPlayerTarget(player, 120, 0);
        List<Entity> commanded = ItemCommandBaton.getCommandedEntities(player.level(), baton, player.position());
        Vec3 camera = event.getCamera().getPosition();
        var poseStack = event.getPoseStack();
        var bufferSource = minecraft.renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.lines());
        poseStack.pushPose();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        if (target instanceof BlockHitResult blockHit) {
            com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer,
                    new AABB(blockHit.getBlockPos()).inflate(0.1D), Vec3.ZERO, 1.0F, 1.0F, 1.0F);
        } else if (target instanceof EntityHitResult entityHit) {
            AABB box = entityHit.getEntity().getBoundingBox().inflate(0.1D);
            com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer, box, Vec3.ZERO,
                    1.0F, 1.0F, 1.0F);
        }
        for (Entity entity : commanded) {
            com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer,
                    entity.getBoundingBox(), Vec3.ZERO, 1.0F, 0.0F, 0.0F);
        }
        poseStack.popPose();
        bufferSource.endBatch(net.minecraft.client.renderer.RenderType.lines());
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || minecraft.options.hideGui) {
            return;
        }
        ItemStack baton = EntityTools.getItemFromEitherHand(player, ItemCommandBaton.class);
        if (baton.isEmpty()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        HitResult target = RayTraceUtils.getPlayerTarget(player, 120, 0);
        String targetString = null;
        if (target instanceof BlockHitResult blockHit) {
            targetString = blockHit.getBlockPos().toShortString();
        } else if (target instanceof EntityHitResult entityHit) {
            targetString = entityHit.getEntity().getName().getString();
        }
        List<String> names = new ArrayList<>();
        for (Entity entity : ItemCommandBaton.getCommandedEntities(player.level(), baton, player.position())) {
            names.add(entity.getName().getString());
        }
        int x = graphics.guiWidth() - 10;
        Component header = Component.translatable("guistrings.npc.target");
        graphics.drawString(minecraft.font, header, x - minecraft.font.width(header), 0, 0xffffffff, true);
        if (targetString != null) {
            graphics.drawString(minecraft.font, targetString, x - minecraft.font.width(targetString), 10,
                    0xffffffff, true);
        }
        graphics.drawString(minecraft.font, Component.translatable("guistrings.npc.commanded"), 10, 0,
                0xffffffff, true);
        for (int i = 0; i < names.size(); i++) {
            graphics.drawString(minecraft.font, names.get(i), 10, 10 + 10 * i, 0xffffffff, true);
        }
    }
}
