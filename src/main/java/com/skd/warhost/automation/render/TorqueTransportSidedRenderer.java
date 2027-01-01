package com.skd.warhost.automation.render;

import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 TorqueTransportSidedRenderer. */
public class TorqueTransportSidedRenderer<T extends TileTorqueBase> extends TorqueAnimationRenderer<T> {
    public TorqueTransportSidedRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "torque_transport");
    }
}
