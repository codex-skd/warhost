package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class Sapling implements ISapling {
    private final Predicate<ItemStack> matcher;
    private final boolean rightClick;

    public Sapling(Predicate<ItemStack> matcher, boolean rightClick) {
        this.matcher = matcher;
        this.rightClick = rightClick;
    }

    @Override
    public boolean matches(ItemStack stack) {
        return matcher.test(stack);
    }

    @Override
    public boolean requiresRightClick() {
        return rightClick;
    }
}
