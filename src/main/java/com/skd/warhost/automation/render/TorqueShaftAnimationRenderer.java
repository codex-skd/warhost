package com.skd.warhost.automation.render;

import com.skd.warhost.automation.tile.torque.TileTorqueShaft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 TorqueShaftAnimationRenderer. */
public class TorqueShaftAnimationRenderer extends TorqueAnimationRenderer<TileTorqueShaft> {
    public TorqueShaftAnimationRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "torque_shaft");
    }
}
