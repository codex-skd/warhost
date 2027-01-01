package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.block.BlockAdvancedLootChest;
import com.skd.warhost.structure.tile.TileAdvancedLootChest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Renders the advanced loot chest as a vanilla chest (1.12 RenderAdvancedLootChest). */
public class RenderAdvancedLootChest implements BlockEntityRenderer<TileAdvancedLootChest> {
    public RenderAdvancedLootChest(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileAdvancedLootChest chest, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        int light = LevelRenderer.getLightColor(chest.getLevel(), chest.getBlockPos());
        var chestState = Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                chest.getBlockState().getValue(BlockAdvancedLootChest.FACING));
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(chestState, poseStack, buffer, light,
                OverlayTexture.NO_OVERLAY);
    }
}
