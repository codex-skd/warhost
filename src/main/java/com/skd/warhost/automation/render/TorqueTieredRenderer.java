package com.skd.warhost.automation.render;

import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 TorqueTieredRenderer. */
public abstract class TorqueTieredRenderer<T extends TileTorqueBase> extends TorqueAnimationRenderer<T> {
    protected TorqueTieredRenderer(BlockEntityRendererProvider.Context context, String textureBase) {
        super(context, textureBase);
    }
}
