package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.world.item.ItemStack;

public interface ISapling {
    boolean matches(ItemStack stack);

    boolean requiresRightClick();
}
