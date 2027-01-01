package com.skd.warhost.vehicle.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class ItemBaseVehicle extends Item {
    public ItemBaseVehicle(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(this).getPath();
        return Component.translatable("item." + path + ".name");
    }
}
