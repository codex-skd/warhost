package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockLinker;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockViewer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 1.12 WarehouseStockViewerRenderer / WarehouseStockLinkerRenderer text pass. */
public class WarehouseStockViewerRenderer implements BlockEntityRenderer<TileWarehouseStockViewer> {
    public WarehouseStockViewerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileWarehouseStockViewer tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        renderFilters(tile.getFilters(), poseStack, buffer, packedLight);
    }

    static void renderFilters(List<?> filters, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Font font = Minecraft.getInstance().font;
        poseStack.pushPose();
        poseStack.translate(0.5d, 1.05d, 0.5d);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(-0.012f, -0.012f, 0.012f);
        int max = Math.min(filters.size(), 10);
        for (int i = 0; i < max; i++) {
            ItemStack stack = ItemStack.EMPTY;
            int quantity = 0;
            Object filter = filters.get(i);
            if (filter instanceof TileWarehouseStockViewer.WarehouseStockFilter viewerFilter) {
                stack = viewerFilter.getFilterItem();
                quantity = viewerFilter.getQuantity();
            } else if (filter instanceof TileWarehouseStockLinker.WarehouseStockFilter linkerFilter) {
                stack = linkerFilter.getFilterItem();
                quantity = linkerFilter.getQuantity();
            }
            String name = stack.isEmpty() ? "Empty Filter" : stack.getHoverName().getString();
            if (name.length() > 20) {
                name = name.substring(0, 20);
            }
            Component text = Component.literal(name + "  " + quantity);
            font.drawInBatch(text, -font.width(text) / 2f, i * 10f, 0x20ffffff, false, poseStack.last().pose(), buffer,
                    Font.DisplayMode.SEE_THROUGH, 0, packedLight);
            font.drawInBatch(text, -font.width(text) / 2f, i * 10f, 0xffffffff, false, poseStack.last().pose(), buffer,
                    Font.DisplayMode.NORMAL, 0, packedLight);
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(TileWarehouseStockViewer blockEntity) {
        return true;
    }
}
