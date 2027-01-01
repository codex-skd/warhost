package com.skd.warhost.core.manual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.skd.warhost.core.util.parsing.JsonHelper;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ItemElement implements IContentElement {
    private final ItemStack[] itemStacks;

    private ItemElement(ItemStack... itemStacks) {
        this.itemStacks = itemStacks;
    }

    public ItemStack[] getItemStacks() {
        return itemStacks;
    }

    public static IContentElement parse(JsonObject elementJson) {
        if (elementJson.has("items")) {
            List<ItemStack> stacks = new ArrayList<>();
            for (JsonElement element : elementJson.getAsJsonArray("items")) {
                stacks.add(JsonHelper.getItemStack(element));
            }
            return new ItemElement(stacks.toArray(new ItemStack[0]));
        }
        return new ItemElement(JsonHelper.getItemStack(elementJson));
    }
}
