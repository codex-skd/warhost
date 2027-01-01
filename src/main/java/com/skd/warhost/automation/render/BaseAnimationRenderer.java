package com.skd.warhost.automation.render;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 1.12 FastTESR base retained as a type alias for the vanilla BER in this port. */
public abstract class BaseAnimationRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    protected BaseAnimationRenderer() {
    }
}
