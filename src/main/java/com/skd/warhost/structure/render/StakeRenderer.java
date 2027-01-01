package com.skd.warhost.structure.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.skd.warhost.structure.block.BlockStake;
import com.skd.warhost.structure.tile.TileStake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;

/** Renders the entity impaled on a stake (1.12 StakeRenderer). */
public class StakeRenderer implements BlockEntityRenderer<TileStake> {
    public StakeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileStake stake, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Entity entity = stake.getRenderEntity().orElse(null);
        if (entity == null) {
            return;
        }
        Direction facing = stake.getBlockState().hasProperty(BlockStake.FACING)
                ? stake.getBlockState().getValue(BlockStake.FACING) : Direction.NORTH;
        float yaw = facing.toYRot();
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        if (stake.isEntityOnFire()) {
            entity.setRemainingFireTicks(1);
        } else {
            entity.clearFire();
        }
        int light = LevelRenderer.getLightColor(stake.getLevel(), stake.getBlockPos().above());
        Minecraft.getInstance().getEntityRenderDispatcher().render(entity,
                0.5d + facing.getStepX() * 0.3d, 0.6d, 0.5d + facing.getStepZ() * 0.3d,
                yaw, partialTick, poseStack, buffer, light);
    }
}
