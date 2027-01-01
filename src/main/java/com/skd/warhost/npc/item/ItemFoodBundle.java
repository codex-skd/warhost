package com.skd.warhost.npc.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/** 1.12 ItemFoodBundle: 15 nutrition, always edible. */
public class ItemFoodBundle extends ItemBaseNPC {
    public ItemFoodBundle() {
        super(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(15)
                .saturationModifier(1.0F)
                .alwaysEdible()
                .build()));
    }
}
