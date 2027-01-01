package com.skd.warhost.automation.init;

import com.skd.warhost.automation.item.ItemWorksiteUpgrade;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AWAutomationItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    public static final DeferredHolder<Item, ItemWorksiteUpgrade> WORKSITE_UPGRADE =
            ITEMS.register("worksite_upgrade", () -> new ItemWorksiteUpgrade(new Item.Properties()));

    private AWAutomationItems() {
    }
}
