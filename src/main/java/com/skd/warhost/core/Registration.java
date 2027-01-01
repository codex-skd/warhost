package com.skd.warhost.core;

import com.skd.warhost.core.item.ItemManual;
import com.skd.warhost.core.item.ItemBackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class Registration {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "warhost");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "warhost");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "warhost");
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "warhost");

    public static final RegistryObject<ItemManual> MANUAL = ITEMS.register("manual", () -> new ItemManual(new Item.Properties()));

    public static final RegistryObject<com.skd.warhost.structure.block.BlockEngineeringStation> ENGINEERING_STATION = BLOCKS.register("engineering_station", com.skd.warhost.structure.block.BlockEngineeringStation::new);
    public static final RegistryObject<BlockItem> ENGINEERING_STATION_ITEM = ITEMS.register("engineering_station", () -> new BlockItem(ENGINEERING_STATION.get(), new Item.Properties()));

    public static final RegistryObject<com.skd.warhost.structure.block.BlockStructureDoor> STRUCTURE_DOOR = BLOCKS.register("structure_door", () -> new com.skd.warhost.structure.block.BlockStructureDoor(BlockBehaviour.Properties.of().strength(3.0f).noOcclusion()));

    public static final RegistryObject<BlockItem> STRUCTURE_DOOR_ITEM = ITEMS.register("structure_door", () -> new BlockItem(STRUCTURE_DOOR.get(), new Item.Properties()));

    // The item always places an oak chair; the other wood variants currently only come from converted structures.
    public static final RegistryObject<com.skd.warhost.structure.block.BlockChair> CHAIR = BLOCKS.register("chair", () -> new com.skd.warhost.structure.block.BlockChair(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion()));
    public static final RegistryObject<BlockItem> CHAIR_ITEM = ITEMS.register("chair", () -> new BlockItem(CHAIR.get(), new Item.Properties()));

    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerEngineeringStation>> ENGINEERING_STATION_MENU = MENUS.register("engineering_station", () -> IForgeMenuType.create(com.skd.warhost.core.container.ContainerEngineeringStation::new));

    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerBackpack>> BACKPACK_MENU = MENUS.register("backpack", () -> IForgeMenuType.create(com.skd.warhost.core.container.ContainerBackpack::new));
    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerInfoTool>> INFO_TOOL_MENU = MENUS.register("info_tool", () -> new MenuType<>(com.skd.warhost.core.container.ContainerInfoTool::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerManual>> MANUAL_MENU = MENUS.register("manual", () -> new MenuType<>(com.skd.warhost.core.container.ContainerManual::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerResearchBook>> RESEARCH_BOOK_MENU = MENUS.register("research_book", () -> new MenuType<>(com.skd.warhost.core.container.ContainerResearchBook::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static final RegistryObject<MenuType<com.skd.warhost.core.container.ContainerResearchStation>> RESEARCH_STATION_MENU = MENUS.register("research_station", () -> IForgeMenuType.create(com.skd.warhost.core.container.ContainerResearchStation::new));

    public static final RegistryObject<BlockEntityType<com.skd.warhost.structure.block.entity.TileEngineeringStation>> ENGINEERING_STATION_BE = BLOCK_ENTITY_TYPES.register("engineering_station", () -> BlockEntityType.Builder.of(com.skd.warhost.structure.block.entity.TileEngineeringStation::new, ENGINEERING_STATION.get()).build(null));

    public static final RegistryObject<EntityType<com.skd.warhost.npc.entity.faction.NpcFaction>> NPC_FACTION = com.skd.warhost.npc.init.AWNPCEntities.NPC_FACTION;
    public static final RegistryObject<EntityType<com.skd.warhost.vehicle.missile.BasicMissile>> BASIC_MISSILE = ENTITIES.register("basic_missile", () -> EntityType.Builder.of(com.skd.warhost.vehicle.missile.BasicMissile::new, MobCategory.MISC).sized(0.5f, 0.5f).build("basic_missile"));
    public static final RegistryObject<EntityType<com.skd.warhost.vehicle.catapult.Catapult>> CATAPULT = ENTITIES.register("catapult", () -> EntityType.Builder.of(com.skd.warhost.vehicle.catapult.Catapult::new, MobCategory.MISC).sized(2.0f, 2.0f).build("catapult"));
    public static final RegistryObject<EntityType<com.skd.warhost.vehicle.entity.VehicleBase>> VEHICLE = com.skd.warhost.vehicle.init.AWVehicleEntities.VEHICLE;
    public static final RegistryObject<EntityType<com.skd.warhost.vehicle.missiles.MissileBase>> MISSILE = com.skd.warhost.vehicle.init.AWVehicleEntities.MISSILE;
    public static final RegistryObject<EntityType<com.skd.warhost.structure.block.ChairSeatEntity>> CHAIR_SEAT = ENTITIES.register("chair_seat", () -> EntityType.Builder.of(com.skd.warhost.structure.block.ChairSeatEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).build("chair_seat"));
    public static final RegistryObject<EntityType<com.skd.warhost.structure.block.SeatEntity>> STRUCTURE_SEAT = ENTITIES.register("structure_seat", () -> EntityType.Builder.of(com.skd.warhost.structure.block.SeatEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).build("structure_seat"));
    public static final RegistryObject<EntityType<com.skd.warhost.structure.entity.EntityGate>> GATE = ENTITIES.register("gate", () -> EntityType.Builder.of(com.skd.warhost.structure.entity.EntityGate::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).build("gate"));

    // Core module registrations live in core/init. Kept here as aliases for module code.
    public static final RegistryObject<? extends Block> RESEARCH_STATION = com.skd.warhost.core.init.AWCoreBlocks.RESEARCH_STATION;
    public static final RegistryObject<? extends Item> RESEARCH_STATION_ITEM = com.skd.warhost.core.init.AWCoreBlocks.RESEARCH_STATION_ITEM;
    public static final RegistryObject<? extends BlockEntityType<?>> RESEARCH_STATION_BE = com.skd.warhost.core.init.AWCoreBlocks.RESEARCH_STATION_BE;
    public static final RegistryObject<? extends Item> STEEL_INGOT = com.skd.warhost.core.init.AWCoreItems.STEEL_INGOT;

    public static final RegistryObject<ItemBackpack> ITEM_BACKPACK = com.skd.warhost.core.init.AWCoreItems.BACKPACK;
    public static final RegistryObject<com.skd.warhost.core.item.ItemComponent> ITEM_COMPONENT = com.skd.warhost.core.init.AWCoreItems.COMPONENT;
    public static final RegistryObject<com.skd.warhost.core.item.ItemInfoTool> ITEM_INFO_TOOL = com.skd.warhost.core.init.AWCoreItems.INFO_TOOL;
    public static final RegistryObject<com.skd.warhost.core.item.ItemResearchBook> ITEM_RESEARCH_BOOK = com.skd.warhost.core.init.AWCoreItems.RESEARCH_BOOK;
    public static final RegistryObject<com.skd.warhost.core.item.ItemResearchNotes> ITEM_RESEARCH_NOTE = com.skd.warhost.core.init.AWCoreItems.RESEARCH_NOTE;

    // Structure module aliases (S1). Registrations live in structure/init/AWStructureBlocks and AWStructureItems.
    public static final RegistryObject<? extends Block> ADVANCED_SPAWNER = com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER;
    public static final RegistryObject<? extends Block> PROTECTION_FLAG = com.skd.warhost.structure.init.AWStructureBlocks.PROTECTION_FLAG;
    public static final RegistryObject<? extends Block> DECORATIVE_FLAG = com.skd.warhost.structure.init.AWStructureBlocks.DECORATIVE_FLAG;
    public static final RegistryObject<? extends Block> TOTEM_PART = com.skd.warhost.structure.init.AWStructureBlocks.TOTEM_PART;
    public static final RegistryObject<? extends Item> ADVANCED_SPAWNER_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER_ITEM;
    public static final RegistryObject<? extends Item> PROTECTION_FLAG_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.PROTECTION_FLAG_ITEM;
    public static final RegistryObject<? extends Item> DECORATIVE_FLAG_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.DECORATIVE_FLAG_ITEM;
    public static final RegistryObject<? extends Item> TOTEM_PART_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.TOTEM_PART_ITEM;
    public static final RegistryObject<? extends Item> STOOL_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.STOOL_ITEM;
    public static final RegistryObject<? extends Item> TABLE_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.TABLE_ITEM;
    public static final RegistryObject<? extends Item> BENCH_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.BENCH_ITEM;
    public static final RegistryObject<? extends Item> URN_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.URN_ITEM;
    public static final RegistryObject<? extends Item> GRAVESTONE_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.GRAVESTONE_ITEM;
    public static final RegistryObject<? extends Item> WOODEN_COFFIN_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.WOODEN_COFFIN_ITEM;
    public static final RegistryObject<? extends Item> STONE_COFFIN_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.STONE_COFFIN_ITEM;
    public static final RegistryObject<? extends Item> FIRE_PIT_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.FIRE_PIT_ITEM;
    public static final RegistryObject<? extends Item> BRAZIER_FLAME_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.BRAZIER_FLAME_ITEM;
    public static final RegistryObject<? extends Item> BRAZIER_EMBER_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.BRAZIER_EMBER_ITEM;
    public static final RegistryObject<? extends Item> COIN_STACK_COPPER_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.COIN_STACK_COPPER_ITEM;
    public static final RegistryObject<? extends Item> LOOT_BASKET_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.LOOT_BASKET_ITEM;
    public static final RegistryObject<? extends Item> ADVANCED_LOOT_CHEST_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_LOOT_CHEST_ITEM;
    public static final RegistryObject<? extends Item> STRUCTURE_BUILDER_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.STRUCTURE_BUILDER_TICKED_ITEM;
    public static final RegistryObject<? extends Item> STRUCTURE_SCANNER = com.skd.warhost.structure.init.AWStructureItems.STRUCTURE_SCANNER;
    public static final RegistryObject<? extends Item> ALTAR_CANDLE_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.ALTAR_CANDLE_ITEM;
    public static final RegistryObject<? extends Item> ALTAR_SHORT_CLOTH_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.ALTAR_SHORT_CLOTH_ITEM;
    public static final RegistryObject<? extends Item> ALTAR_LONG_CLOTH_ITEM = com.skd.warhost.structure.init.AWStructureBlocks.ALTAR_LONG_CLOTH_ITEM;
    public static final RegistryObject<? extends BlockEntityType<?>> ADVANCED_SPAWNER_BE = com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> GATE_PROXY_BE = com.skd.warhost.structure.init.AWStructureBlocks.GATE_PROXY_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> DRAFTING_STATION_BE = com.skd.warhost.structure.init.AWStructureBlocks.DRAFTING_STATION_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> STRUCTURE_BUILDER_BE = com.skd.warhost.structure.init.AWStructureBlocks.STRUCTURE_BUILDER_BE;
    public static final RegistryObject<? extends Block> SOUND_BLOCK = com.skd.warhost.structure.init.AWStructureBlocks.SOUND_BLOCK;
    public static final RegistryObject<? extends Block> LOOT_BASKET = com.skd.warhost.structure.init.AWStructureBlocks.LOOT_BASKET;
    public static final RegistryObject<? extends BlockEntityType<?>> SOUND_BLOCK_BE = com.skd.warhost.structure.init.AWStructureBlocks.SOUND_BLOCK_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> STRUCTURE_SCANNER_BE = com.skd.warhost.structure.init.AWStructureBlocks.STRUCTURE_SCANNER_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> ADVANCED_LOOT_CHEST_BE = com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_LOOT_CHEST_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> TOTEM_PART_BE = com.skd.warhost.structure.init.AWStructureBlocks.TOTEM_PART_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> COLORED_BE = com.skd.warhost.structure.init.AWStructureBlocks.COLORED_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> ALTAR_CANDLE_BE = com.skd.warhost.structure.init.AWStructureBlocks.ALTAR_CANDLE_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> PROTECTION_FLAG_BE = com.skd.warhost.structure.init.AWStructureBlocks.PROTECTION_FLAG_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> DECORATIVE_FLAG_BE = com.skd.warhost.structure.init.AWStructureBlocks.DECORATIVE_FLAG_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> LOOT_BASKET_BE = com.skd.warhost.structure.init.AWStructureBlocks.LOOT_BASKET_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> WOODEN_COFFIN_BE = com.skd.warhost.structure.init.AWStructureBlocks.WOODEN_COFFIN_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> STONE_COFFIN_BE = com.skd.warhost.structure.init.AWStructureBlocks.STONE_COFFIN_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> URN_BE = com.skd.warhost.structure.init.AWStructureBlocks.URN_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> STAKE_BE = com.skd.warhost.structure.init.AWStructureBlocks.STAKE_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> STATUE_BE = com.skd.warhost.structure.init.AWStructureBlocks.STATUE_BE;
    public static final RegistryObject<? extends BlockEntityType<?>> GRAVESTONE_BE = com.skd.warhost.structure.init.AWStructureBlocks.GRAVESTONE_BE;


    public static final RegistryObject<net.minecraft.world.item.SpawnEggItem> NPC_FACTION_SPAWN_EGG = ITEMS.register("npc_faction_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(com.skd.warhost.core.Registration.NPC_FACTION, 0x8B4513, 0xDEB887, new Item.Properties()));

    public static final RegistryObject<? extends Block> QUARRY_BLOCK = com.skd.warhost.automation.init.AWAutomationBlocks.QUARRY;
    public static final RegistryObject<? extends Item> QUARRY_BLOCK_ITEM = com.skd.warhost.automation.init.AWAutomationBlocks.QUARRY_ITEM;
    public static final RegistryObject<? extends Block> FARM_BLOCK = com.skd.warhost.automation.init.AWAutomationBlocks.CROP_FARM;
    public static final RegistryObject<? extends Item> FARM_BLOCK_ITEM = com.skd.warhost.automation.init.AWAutomationBlocks.CROP_FARM_ITEM;
    public static final RegistryObject<? extends Block> TREE_FARM_BLOCK = com.skd.warhost.automation.init.AWAutomationBlocks.TREE_FARM;
    public static final RegistryObject<? extends Item> TREE_FARM_BLOCK_ITEM = com.skd.warhost.automation.init.AWAutomationBlocks.TREE_FARM_ITEM;

    public static final RegistryObject<CreativeModeTab> WARHOST_TAB = CREATIVE_TABS.register("warhost", () -> CreativeModeTab.builder()
            .title(net.minecraft.network.chat.Component.translatable("itemGroup.warhost"))
            .icon(() -> MANUAL.get().getDefaultInstance())
            .displayItems((params, output) -> { output.accept(MANUAL.get()); output.accept(NPC_FACTION_SPAWN_EGG.get()); output.accept(ENGINEERING_STATION_ITEM.get()); output.accept(STRUCTURE_DOOR_ITEM.get()); output.accept(CHAIR_ITEM.get()); output.accept(QUARRY_BLOCK_ITEM.get()); output.accept(FARM_BLOCK_ITEM.get()); output.accept(TREE_FARM_BLOCK_ITEM.get()); com.skd.warhost.core.init.AWCoreBlocks.ITEMS.getEntries().forEach(holder -> output.accept(holder.get())); com.skd.warhost.core.init.AWCoreItems.ITEMS.getEntries().forEach(holder -> output.accept(holder.get())); com.skd.warhost.structure.init.AWStructureBlocks.ITEMS.getEntries().forEach(holder -> output.accept(holder.get())); com.skd.warhost.structure.init.AWStructureItems.ITEMS.getEntries().forEach(holder -> output.accept(holder.get()));
                for (int size = 0; size < 4; size++) {
                    output.accept(com.skd.warhost.core.item.ItemBackpack.createWithSize(com.skd.warhost.core.init.AWCoreItems.BACKPACK.get(), size));
                }
                for (int subtype : com.skd.warhost.core.init.AWCoreItems.COMPONENT.get().getSubTypes()) {
                    output.accept(com.skd.warhost.core.init.AWCoreItems.COMPONENT.get().getSubItem(subtype));
                }
                for (net.minecraft.world.item.ItemStack note : com.skd.warhost.core.init.AWCoreItems.RESEARCH_NOTE.get().getDisplayItems()) {
                    output.accept(note);
                }
                for (int gateId : new int[]{0, 1, 4, 5, 8, 9, 12}) {
                    output.accept(com.skd.warhost.structure.gates.types.Gate.getItemToConstruct(gateId));
                }
                com.skd.warhost.npc.AWNPCTab.addItems(output);
                com.skd.warhost.automation.AWAutomationTab.addItems(output);
                com.skd.warhost.vehicle.init.AWVehicleItems.addItems(output);
            })
            .build());

    private Registration() {
    }
}
