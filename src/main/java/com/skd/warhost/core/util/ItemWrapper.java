package com.skd.warhost.core.util;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

import java.util.ArrayList;

public class ItemWrapper {
    private static final Logger LOG = LogUtils.getLogger();

    public final Item item;
    public final int damage;

    public ItemWrapper(Item item, int damage) {
        this.item = item;
        this.damage = damage;
    }

    public static ArrayList<ItemWrapper> buildList(String listName, String[] input) {
        ArrayList<ItemWrapper> outputList = new ArrayList<>();

        LOG.info("Building {}...", listName);

        for (String itemName : input) {
            itemName = itemName.trim();
            if (!itemName.isEmpty()) {
                String[] itemId = itemName.split(":");
                if (itemId.length != 2 && itemId.length != 3) {
                    LOG.warn(" - Invalid item (bad length of {}): {}", itemId.length, itemName);
                    continue;
                }

                ResourceLocation key = ResourceLocation.tryParse(itemId[0] + ":" + itemId[1]);
                Item item = key == null ? null : BuiltInRegistries.ITEM.get(key);

                if (item == null || item == net.minecraft.world.item.Items.AIR) {
                    LOG.warn(" - Skipping missing item: {}", itemName);
                    continue;
                }
                short damage = -1;
                if (itemId.length == 3) {
                    try {
                        damage = Short.parseShort(itemId[2]);
                    } catch (NumberFormatException e) {
                        LOG.warn(" - Damage value invalid : '{}', must be a number between 0 and {}", itemId[2], Short.MAX_VALUE);
                        continue;
                    }
                }
                outputList.add(new ItemWrapper(item, damage));
            }
        }

        LOG.info("...added {} items to {}", outputList.size(), listName);

        return outputList;
    }
}
