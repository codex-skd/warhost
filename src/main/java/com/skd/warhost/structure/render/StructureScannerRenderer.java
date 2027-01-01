package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.item.ItemStructureScanner;
import com.skd.warhost.structure.item.ItemStructureSettings;
import com.skd.warhost.structure.tile.TileStructureScanner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the selected scanner bounds (1.12 StructureScannerRenderer). */
public class StructureScannerRenderer implements BlockEntityRenderer<TileStructureScanner> {
    public StructureScannerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileStructureScanner scanner, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack stack = scanner.getScannerInventory().getStackInSlot(0);
        if (!scanner.getBoundsActive() || stack.isEmpty() || !ItemStructureScanner.readyToExport(stack)) {
            return;
        }
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
        AABB box = settings.getBoundingBox().move(-scanner.getBlockPos().getX(), -scanner.getBlockPos().getY(), -scanner.getBlockPos().getZ());
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        var consumer = bufferSource.getBuffer(RenderType.lines());
        StructureBoxRendering.drawBox(poseStack, consumer, box, Vec3.ZERO, 1f, 1f, 1f);
        bufferSource.endBatch(RenderType.lines());
    }

    @Override
    public boolean shouldRenderOffScreen(TileStructureScanner blockEntity) {
        return true;
    }
}
