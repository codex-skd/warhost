package com.skd.warhost.core.util.compat;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.item.ItemStack;

public final class Fuels {
    private Fuels() {
    }

    public static int burnTime(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Integer burnTime = FuelRegistry.INSTANCE.get(stack.getItem());
        return burnTime == null ? 0 : burnTime;
    }
}
