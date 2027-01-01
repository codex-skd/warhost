package com.skd.warhost.core.item;

import net.minecraft.world.item.Item;

public abstract class ItemBase extends Item {
    protected ItemBase(Properties properties) {
        super(properties);
    }

    protected ItemBase(String modID, String regName) {
        this(new Properties());
    }
}
