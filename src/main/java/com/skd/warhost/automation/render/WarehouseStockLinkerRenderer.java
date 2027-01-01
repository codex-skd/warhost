package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockLinker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 WarehouseStockLinkerRenderer. */
public class WarehouseStockLinkerRenderer implements BlockEntityRenderer<TileWarehouseStockLinker> {
    public WarehouseStockLinkerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileWarehouseStockLinker tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        WarehouseStockViewerRenderer.renderFilters(tile.getFilters(), poseStack, buffer, packedLight);
    }

    @Override
    public boolean shouldRenderOffScreen(TileWarehouseStockLinker blockEntity) {
        return true;
    }
}
