package com.skd.warhost.structure.init;

import com.skd.warhost.structure.item.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

/** Structure-only items (1.12 AWStructureItems). */
public final class AWStructureItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    public static final DeferredHolder<Item, ItemGateSpawner> GATE_SPAWNER = ITEMS.register("gate_spawner", () -> new ItemGateSpawner(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemStructureScanner> STRUCTURE_SCANNER = ITEMS.register("structure_scanner", () -> new ItemStructureScanner(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemStructureBuilder> STRUCTURE_BUILDER = ITEMS.register("structure_builder", () -> new ItemStructureBuilder(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemStructureBuilderWorldGen> STRUCTURE_BUILDER_WORLD_GEN = ITEMS.register("structure_builder_world_gen", () -> new ItemStructureBuilderWorldGen(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemTownBuilder> TOWN_BUILDER = ITEMS.register("town_builder", () -> new ItemTownBuilder(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemSpawnerPlacer> SPAWNER_PLACER = ITEMS.register("spawner_placer", () -> new ItemSpawnerPlacer(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemConstructionTool> CONSTRUCTION_TOOL = ITEMS.register("construction_tool", () -> new ItemConstructionTool(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemConstructionToolLakes> CONSTRUCTION_TOOL_LAKES = ITEMS.register("construction_tool_lakes", () -> new ItemConstructionToolLakes(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ItemBlockInfo> BLOCK_INFO_CLICKER = ITEMS.register("block_info_clicker", () -> new ItemBlockInfo(new Item.Properties()));
    public static final DeferredHolder<Item, ItemLootChestPlacer> LOOT_CHEST_PLACER = ITEMS.register("loot_chest_placer", () -> new ItemLootChestPlacer(new Item.Properties().stacksTo(1)));

    private AWStructureItems() {
    }
}
