package com.skd.warhost.automation.render;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 1.12 TorqueDistributorRenderer. */
public class TorqueDistributorRenderer extends TorqueJunctionRenderer {
    public TorqueDistributorRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "torque_distributor");
    }
}
