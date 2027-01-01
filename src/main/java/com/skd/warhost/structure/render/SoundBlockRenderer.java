package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.tile.TileSoundBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Renders the sound block as its disguise block (1.12 SoundBlockRenderer). */
public class SoundBlockRenderer implements BlockEntityRenderer<TileSoundBlock> {
    public SoundBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileSoundBlock soundBlock, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = soundBlock.getDisguiseState();
        if (state == null) {
            state = Blocks.JUKEBOX.defaultBlockState();
        }
        int light = LevelRenderer.getLightColor(soundBlock.getLevel(), soundBlock.getBlockPos());
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
    }
}
