package com.skd.warhost.core.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ItemTools {
    private ItemTools() {
    }

    public static JsonElement serializeToJson(ItemStack stack) {
        JsonObject ret = new JsonObject();
        ret.addProperty("name", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (stack.getCount() > 1) {
            ret.addProperty("count", stack.getCount());
        }

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && !customData.copyTag().isEmpty()) {
            ret.addProperty("nbt", customData.copyTag().toString());
        }

        return ret;
    }
}
