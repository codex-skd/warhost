package com.skd.warhost.core.init;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.item.ItemBackpack;
import com.skd.warhost.core.item.ItemBaseCore;
import com.skd.warhost.core.item.ItemComponent;
import com.skd.warhost.core.item.ItemHammer;
import com.skd.warhost.core.item.ItemInfoTool;
import com.skd.warhost.core.item.ItemManual;
import com.skd.warhost.core.item.ItemQuill;
import com.skd.warhost.core.item.ItemResearchBook;
import com.skd.warhost.core.item.ItemResearchNotes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

public final class AWCoreItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    // "manual" is registered by Registration already; keep the 1.12 accessor as a lazy alias.
    public static DeferredHolder<Item, ItemManual> manual() {
        return Registration.MANUAL;
    }

    public static final DeferredHolder<Item, ItemBaseCore> STEEL_INGOT = ITEMS.register("steel_ingot",
            () -> new ItemBaseCore(new Item.Properties()));

    public static final DeferredHolder<Item, ItemBackpack> BACKPACK = ITEMS.register("backpack",
            () -> new ItemBackpack(new Item.Properties()));

    public static final DeferredHolder<Item, ItemComponent> COMPONENT = ITEMS.register("component",
            () -> new ItemComponent(new Item.Properties()));

    public static final DeferredHolder<Item, ItemInfoTool> INFO_TOOL = ITEMS.register("info_tool",
            () -> new ItemInfoTool(new Item.Properties()));

    public static final DeferredHolder<Item, ItemResearchBook> RESEARCH_BOOK = ITEMS.register("research_book",
            () -> new ItemResearchBook(new Item.Properties()));

    public static final DeferredHolder<Item, ItemResearchNotes> RESEARCH_NOTE = ITEMS.register("research_note",
            () -> new ItemResearchNotes(new Item.Properties()));

    public static final DeferredHolder<Item, ItemHammer> WOODEN_HAMMER = ITEMS.register("wooden_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.WOOD));
    public static final DeferredHolder<Item, ItemHammer> STONE_HAMMER = ITEMS.register("stone_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.STONE));
    public static final DeferredHolder<Item, ItemHammer> IRON_HAMMER = ITEMS.register("iron_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.IRON));
    public static final DeferredHolder<Item, ItemHammer> GOLD_HAMMER = ITEMS.register("gold_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.GOLD));
    public static final DeferredHolder<Item, ItemHammer> DIAMOND_HAMMER = ITEMS.register("diamond_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.DIAMOND));

    public static final DeferredHolder<Item, ItemQuill> WOODEN_QUILL = ITEMS.register("wooden_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.WOOD));
    public static final DeferredHolder<Item, ItemQuill> STONE_QUILL = ITEMS.register("stone_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.STONE));
    public static final DeferredHolder<Item, ItemQuill> IRON_QUILL = ITEMS.register("iron_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.IRON));
    public static final DeferredHolder<Item, ItemQuill> GOLD_QUILL = ITEMS.register("gold_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.GOLD));
    public static final DeferredHolder<Item, ItemQuill> DIAMOND_QUILL = ITEMS.register("diamond_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.DIAMOND));

    private AWCoreItems() {
    }
}
