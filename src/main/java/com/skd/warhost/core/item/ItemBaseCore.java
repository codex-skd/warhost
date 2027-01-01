package com.skd.warhost.core.item;

public class ItemBaseCore extends ItemBase {
    public ItemBaseCore(Properties properties) {
        super(properties);
    }

    public ItemBaseCore(String regName) {
        this(new Properties());
    }
}
