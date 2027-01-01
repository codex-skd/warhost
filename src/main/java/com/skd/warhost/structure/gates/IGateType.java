package com.skd.warhost.structure.gates;

import com.skd.warhost.structure.entity.EntityGate;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Behaviour/type contract of a gate (1.12 IGateType). */
public interface IGateType {
    int getGlobalID();

    String getDisplayName();

    String getTooltip();

    ResourceLocation getTexture();

    float getMoveSpeed();

    int getMaxHealth();

    void setCollisionBoundingBox(EntityGate gate);

    void onGateFinishOpen(EntityGate gate);

    void onGateStartClose(EntityGate gate);

    void onGateFinishClose(EntityGate gate);

    void setInitialBounds(EntityGate gate, BlockPos pos1, BlockPos pos2);

    boolean arePointsValidPair(BlockPos pos1, BlockPos pos2);

    boolean canActivate(EntityGate gate, boolean open);

    boolean canSoldierActivate();

    int getModelType();

    ItemStack getConstructingItem();

    ItemStack getDisplayStack();
}
