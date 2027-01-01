package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.tile.TileAdvancedSpawner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;

/** Renders the first spawner entity name in creative (1.12 RenderAdvancedSpawner). */
public class RenderAdvancedSpawner implements BlockEntityRenderer<TileAdvancedSpawner> {
    public RenderAdvancedSpawner(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileAdvancedSpawner spawner, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (Minecraft.getInstance().player == null || !Minecraft.getInstance().player.isCreative()) {
            return;
        }
        SpawnerSettings settings = spawner.getSettings();
        if (settings.getSpawnGroups().isEmpty() || settings.getSpawnGroups().get(0).getEntitiesToSpawn().isEmpty()) {
            return;
        }
        SpawnerSettings.EntitySpawnSettings first = settings.getSpawnGroups().get(0).getEntitiesToSpawn().get(0);
        Component name = first.getCustomName().map(Component::literal).orElse(first.getEntityName().isEmpty()
                ? Component.empty() : Component.literal(first.getEntityName()));
        Font font = Minecraft.getInstance().font;
        poseStack.pushPose();
        poseStack.translate(0.5d, 1.5d, 0.5d);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(-0.025f, -0.025f, 0.025f);
        font.drawInBatch(name, -font.width(name) / 2f, 0f, 0x20ffffff, false, poseStack.last().pose(), buffer,
                Font.DisplayMode.SEE_THROUGH, 0, packedLight);
        font.drawInBatch(name, -font.width(name) / 2f, 0f, 0xffffffff, false, poseStack.last().pose(), buffer,
                Font.DisplayMode.NORMAL, 0, packedLight);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileAdvancedSpawner blockEntity) {
        return true;
    }
}
