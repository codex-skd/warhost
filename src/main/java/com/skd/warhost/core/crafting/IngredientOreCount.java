package com.skd.warhost.core.crafting;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Ore dictionary entry with a required count. In 1.21 the ore dictionary is represented by item
 * tags; the tag location is resolved from the 1.12 ore name by {@link #oreTag(String)}.
 */
public class IngredientOreCount extends IngredientCount {
    private final String ore;

    public IngredientOreCount(String ore, int count) {
        super(Ingredient.of(oreTag(ore)), count);
        this.ore = ore;
    }

    public String getOre() {
        return ore;
    }

    public static TagKey<Item> oreTag(String ore) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", toTagPath(ore)));
    }

    private static String toTagPath(String ore) {
        String name = ore.toLowerCase(java.util.Locale.ROOT);
        if (name.startsWith("ingot")) {
            return "ingots/" + name.substring("ingot".length());
        }
        if (name.startsWith("plate")) {
            return "plates/" + name.substring("plate".length());
        }
        if (name.startsWith("gear")) {
            return "gears/" + name.substring("gear".length());
        }
        if (name.startsWith("nugget")) {
            return "nuggets/" + name.substring("nugget".length());
        }
        if (name.startsWith("dust")) {
            return "dusts/" + name.substring("dust".length());
        }
        if (name.startsWith("block")) {
            return "storage_blocks/" + name.substring("block".length());
        }
        return name;
    }
}
