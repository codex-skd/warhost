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
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class AWCoreItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    // "manual" is registered by Registration already; keep the 1.12 accessor as a lazy alias.
    public static RegistryObject<ItemManual> manual() {
        return Registration.MANUAL;
    }

    public static final RegistryObject<ItemBaseCore> STEEL_INGOT = ITEMS.register("steel_ingot",
            () -> new ItemBaseCore(new Item.Properties()));

    public static final RegistryObject<ItemBackpack> BACKPACK = ITEMS.register("backpack",
            () -> new ItemBackpack(new Item.Properties()));

    public static final RegistryObject<ItemComponent> COMPONENT = ITEMS.register("component",
            () -> new ItemComponent(new Item.Properties()));

    public static final RegistryObject<ItemInfoTool> INFO_TOOL = ITEMS.register("info_tool",
            () -> new ItemInfoTool(new Item.Properties()));

    public static final RegistryObject<ItemResearchBook> RESEARCH_BOOK = ITEMS.register("research_book",
            () -> new ItemResearchBook(new Item.Properties()));

    public static final RegistryObject<ItemResearchNotes> RESEARCH_NOTE = ITEMS.register("research_note",
            () -> new ItemResearchNotes(new Item.Properties()));

    public static final RegistryObject<ItemHammer> WOODEN_HAMMER = ITEMS.register("wooden_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.WOOD));
    public static final RegistryObject<ItemHammer> STONE_HAMMER = ITEMS.register("stone_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.STONE));
    public static final RegistryObject<ItemHammer> IRON_HAMMER = ITEMS.register("iron_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.IRON));
    public static final RegistryObject<ItemHammer> GOLD_HAMMER = ITEMS.register("gold_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.GOLD));
    public static final RegistryObject<ItemHammer> DIAMOND_HAMMER = ITEMS.register("diamond_hammer",
            () -> new ItemHammer(new Item.Properties(), Tiers.DIAMOND));

    public static final RegistryObject<ItemQuill> WOODEN_QUILL = ITEMS.register("wooden_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.WOOD));
    public static final RegistryObject<ItemQuill> STONE_QUILL = ITEMS.register("stone_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.STONE));
    public static final RegistryObject<ItemQuill> IRON_QUILL = ITEMS.register("iron_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.IRON));
    public static final RegistryObject<ItemQuill> GOLD_QUILL = ITEMS.register("gold_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.GOLD));
    public static final RegistryObject<ItemQuill> DIAMOND_QUILL = ITEMS.register("diamond_quill",
            () -> new ItemQuill(new Item.Properties(), Tiers.DIAMOND));

    private AWCoreItems() {
    }
}
