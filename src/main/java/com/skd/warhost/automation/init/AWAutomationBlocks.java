package com.skd.warhost.automation.init;

import com.skd.warhost.automation.block.*;
import com.skd.warhost.automation.tile.TileChunkLoaderDeluxe;
import com.skd.warhost.automation.tile.TileChunkLoaderSimple;
import com.skd.warhost.automation.tile.TileMailbox;
import com.skd.warhost.automation.tile.torque.*;
import com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage;
import com.skd.warhost.automation.tile.torque.multiblock.TileWindmillBlade;
import com.skd.warhost.automation.tile.warehouse2.*;
import com.skd.warhost.automation.worksite.TileAutoCrafting;
import com.skd.warhost.automation.worksite.WorksiteAnimalFarm;
import com.skd.warhost.automation.worksite.WorksiteFishFarm;
import com.skd.warhost.automation.worksite.farm.WorksiteFarm;
import com.skd.warhost.automation.worksite.fruitfarm.WorksiteFruitFarm;
import com.skd.warhost.automation.worksite.quarry.WorksiteQuarry;
import com.skd.warhost.automation.worksite.treefarm.WorksiteTreeFarm;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

public final class AWAutomationBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "warhost");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "warhost");

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteQuarry>> QUARRY_BE =
            BLOCK_ENTITIES.register("quarry_tile", () -> BlockEntityType.Builder.of(WorksiteQuarry::new, AWAutomationBlocks.QUARRY.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> QUARRY = BLOCKS.register("quarry", () -> new BlockWorksiteBase(QUARRY_BE));
    public static final DeferredHolder<Item, BlockItem> QUARRY_ITEM = ITEMS.register("quarry", () -> new BlockItem(QUARRY.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteFarm>> CROP_FARM_BE =
            BLOCK_ENTITIES.register("crop_farm_tile", () -> BlockEntityType.Builder.of(WorksiteFarm::new, AWAutomationBlocks.CROP_FARM.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> CROP_FARM = BLOCKS.register("crop_farm", () -> new BlockWorksiteBase(CROP_FARM_BE));
    public static final DeferredHolder<Item, BlockItem> CROP_FARM_ITEM = ITEMS.register("crop_farm", () -> new BlockItem(CROP_FARM.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteTreeFarm>> TREE_FARM_BE =
            BLOCK_ENTITIES.register("forestry_tile", () -> BlockEntityType.Builder.of(WorksiteTreeFarm::new, AWAutomationBlocks.TREE_FARM.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> TREE_FARM = BLOCKS.register("tree_farm", () -> new BlockWorksiteBase(TREE_FARM_BE));
    public static final DeferredHolder<Item, BlockItem> TREE_FARM_ITEM = ITEMS.register("tree_farm", () -> new BlockItem(TREE_FARM.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteFruitFarm>> FRUIT_FARM_BE =
            BLOCK_ENTITIES.register("fruit_farm_tile", () -> BlockEntityType.Builder.of(WorksiteFruitFarm::new, AWAutomationBlocks.FRUIT_FARM.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> FRUIT_FARM = BLOCKS.register("fruit_farm", () -> new BlockWorksiteBase(FRUIT_FARM_BE));
    public static final DeferredHolder<Item, BlockItem> FRUIT_FARM_ITEM = ITEMS.register("fruit_farm", () -> new BlockItem(FRUIT_FARM.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteAnimalFarm>> ANIMAL_FARM_BE =
            BLOCK_ENTITIES.register("animal_farm_tile", () -> BlockEntityType.Builder.of(WorksiteAnimalFarm::new, AWAutomationBlocks.ANIMAL_FARM.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> ANIMAL_FARM = BLOCKS.register("animal_farm", () -> new BlockWorksiteBase(ANIMAL_FARM_BE));
    public static final DeferredHolder<Item, BlockItem> ANIMAL_FARM_ITEM = ITEMS.register("animal_farm", () -> new BlockItem(ANIMAL_FARM.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorksiteFishFarm>> FISH_FARM_BE =
            BLOCK_ENTITIES.register("fish_farm_tile", () -> BlockEntityType.Builder.of(WorksiteFishFarm::new, AWAutomationBlocks.FISH_FARM.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> FISH_FARM = BLOCKS.register("fish_farm", () -> new BlockWorksiteBase(FISH_FARM_BE));
    public static final DeferredHolder<Item, BlockItem> FISH_FARM_ITEM = ITEMS.register("fish_farm", () -> new BlockItem(FISH_FARM.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileAutoCrafting>> AUTO_CRAFTING_BE =
            BLOCK_ENTITIES.register("auto_crafting_tile", () -> BlockEntityType.Builder.of(TileAutoCrafting::new, AWAutomationBlocks.AUTO_CRAFTING.get()).build(null));
    public static final DeferredHolder<Block, BlockAutoCrafting> AUTO_CRAFTING = BLOCKS.register("auto_crafting", () -> new BlockAutoCrafting(AUTO_CRAFTING_BE));
    public static final DeferredHolder<Item, BlockItem> AUTO_CRAFTING_ITEM = ITEMS.register("auto_crafting", () -> new BlockItem(AUTO_CRAFTING.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouse>> WAREHOUSE_CONTROL_BE =
            BLOCK_ENTITIES.register("warehouse_control_tile", () -> BlockEntityType.Builder.of(TileWarehouse::new, AWAutomationBlocks.WAREHOUSE_CONTROL.get()).build(null));
    public static final DeferredHolder<Block, BlockWorksiteBase> WAREHOUSE_CONTROL = BLOCKS.register("warehouse_control", () -> new BlockWorksiteBase(WAREHOUSE_CONTROL_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_CONTROL_ITEM = ITEMS.register("warehouse_control", () -> new BlockItem(WAREHOUSE_CONTROL.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouseStorage>> WAREHOUSE_STORAGE_BE =
            BLOCK_ENTITIES.register("warehouse_storage_small_tile", () -> BlockEntityType.Builder.of(TileWarehouseStorage::new, AWAutomationBlocks.WAREHOUSE_STORAGE.get()).build(null));
    public static final DeferredHolder<Block, BlockWarehouseStorage> WAREHOUSE_STORAGE = BLOCKS.register("warehouse_storage", () -> new BlockWarehouseStorage(WAREHOUSE_STORAGE_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_STORAGE_ITEM = ITEMS.register("warehouse_storage", () -> new BlockItem(WAREHOUSE_STORAGE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouseInterface>> WAREHOUSE_INTERFACE_BE =
            BLOCK_ENTITIES.register("warehouse_interface_tile", () -> BlockEntityType.Builder.of(TileWarehouseInterface::new, AWAutomationBlocks.WAREHOUSE_INTERFACE.get()).build(null));
    public static final DeferredHolder<Block, BlockWarehouseInterface> WAREHOUSE_INTERFACE = BLOCKS.register("warehouse_interface", () -> new BlockWarehouseInterface(WAREHOUSE_INTERFACE_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_INTERFACE_ITEM = ITEMS.register("warehouse_interface", () -> new BlockItem(WAREHOUSE_INTERFACE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouseCraftingStation>> WAREHOUSE_CRAFTING_BE =
            BLOCK_ENTITIES.register("warehouse_crafting_tile", () -> BlockEntityType.Builder.of(TileWarehouseCraftingStation::new, AWAutomationBlocks.WAREHOUSE_CRAFTING.get()).build(null));
    public static final DeferredHolder<Block, BlockWarehouseCraftingStation> WAREHOUSE_CRAFTING = BLOCKS.register("warehouse_crafting", () -> new BlockWarehouseCraftingStation(WAREHOUSE_CRAFTING_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_CRAFTING_ITEM = ITEMS.register("warehouse_crafting", () -> new BlockItem(WAREHOUSE_CRAFTING.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouseStockViewer>> WAREHOUSE_STOCK_VIEWER_BE =
            BLOCK_ENTITIES.register("warehouse_stock_viewer_tile", () -> BlockEntityType.Builder.of(TileWarehouseStockViewer::new, AWAutomationBlocks.WAREHOUSE_STOCK_VIEWER.get()).build(null));
    public static final DeferredHolder<Block, BlockWarehouseStockViewer> WAREHOUSE_STOCK_VIEWER = BLOCKS.register("warehouse_stock_viewer", () -> new BlockWarehouseStockViewer(WAREHOUSE_STOCK_VIEWER_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_STOCK_VIEWER_ITEM = ITEMS.register("warehouse_stock_viewer", () -> new BlockItem(WAREHOUSE_STOCK_VIEWER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWarehouseStockLinker>> WAREHOUSE_STOCK_LINKER_BE =
            BLOCK_ENTITIES.register("warehouse_stock_linker_tile", () -> BlockEntityType.Builder.of(TileWarehouseStockLinker::new, AWAutomationBlocks.WAREHOUSE_STOCK_LINKER.get()).build(null));
    public static final DeferredHolder<Block, BlockWarehouseStockLinker> WAREHOUSE_STOCK_LINKER = BLOCKS.register("warehouse_stock_linker", () -> new BlockWarehouseStockLinker(WAREHOUSE_STOCK_LINKER_BE));
    public static final DeferredHolder<Item, BlockItem> WAREHOUSE_STOCK_LINKER_ITEM = ITEMS.register("warehouse_stock_linker", () -> new BlockItem(WAREHOUSE_STOCK_LINKER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileMailbox>> MAILBOX_BE =
            BLOCK_ENTITIES.register("mailbox_tile", () -> BlockEntityType.Builder.of(TileMailbox::new, AWAutomationBlocks.MAILBOX.get()).build(null));
    public static final DeferredHolder<Block, BlockMailbox> MAILBOX = BLOCKS.register("mailbox", () -> new BlockMailbox(MAILBOX_BE));
    public static final DeferredHolder<Item, BlockItem> MAILBOX_ITEM = ITEMS.register("mailbox", () -> new BlockItem(MAILBOX.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileFlywheelControllerLight>> FLYWHEEL_LIGHT_BE =
            BLOCK_ENTITIES.register("flywheel_light_tile", () -> BlockEntityType.Builder.of(TileFlywheelControllerLight::new, AWAutomationBlocks.FLYWHEEL_CONTROLLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileFlywheelControllerMedium>> FLYWHEEL_MEDIUM_BE =
            BLOCK_ENTITIES.register("flywheel_medium_tile", () -> BlockEntityType.Builder.of(TileFlywheelControllerMedium::new, AWAutomationBlocks.FLYWHEEL_CONTROLLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileFlywheelControllerHeavy>> FLYWHEEL_HEAVY_BE =
            BLOCK_ENTITIES.register("flywheel_large_tile", () -> BlockEntityType.Builder.of(TileFlywheelControllerHeavy::new, AWAutomationBlocks.FLYWHEEL_CONTROLLER.get()).build(null));
    public static final DeferredHolder<Block, BlockFlywheelController> FLYWHEEL_CONTROLLER = BLOCKS.register("flywheel_controller", () -> new BlockFlywheelController(FLYWHEEL_LIGHT_BE));
    public static final DeferredHolder<Item, BlockItem> FLYWHEEL_CONTROLLER_ITEM = ITEMS.register("flywheel_controller", () -> new BlockItem(FLYWHEEL_CONTROLLER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileFlywheelStorage>> FLYWHEEL_STORAGE_BE =
            BLOCK_ENTITIES.register("flywheel_storage_tile", () -> BlockEntityType.Builder.of(TileFlywheelStorage::new, AWAutomationBlocks.FLYWHEEL_STORAGE.get()).build(null));
    public static final DeferredHolder<Block, BlockFlywheelStorage> FLYWHEEL_STORAGE = BLOCKS.register("flywheel_storage", () -> new BlockFlywheelStorage(FLYWHEEL_STORAGE_BE));
    public static final DeferredHolder<Item, BlockItem> FLYWHEEL_STORAGE_ITEM = ITEMS.register("flywheel_storage", () -> new BlockItem(FLYWHEEL_STORAGE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileConduitLight>> CONDUIT_LIGHT_BE =
            BLOCK_ENTITIES.register("torque_junction_light_tile", () -> BlockEntityType.Builder.of(TileConduitLight::new, AWAutomationBlocks.TORQUE_JUNCTION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileConduitMedium>> CONDUIT_MEDIUM_BE =
            BLOCK_ENTITIES.register("torque_junction_medium_tile", () -> BlockEntityType.Builder.of(TileConduitMedium::new, AWAutomationBlocks.TORQUE_JUNCTION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileConduitHeavy>> CONDUIT_HEAVY_BE =
            BLOCK_ENTITIES.register("torque_junction_heavy_tile", () -> BlockEntityType.Builder.of(TileConduitHeavy::new, AWAutomationBlocks.TORQUE_JUNCTION.get()).build(null));
    public static final DeferredHolder<Block, BlockTorqueJunction> TORQUE_JUNCTION = BLOCKS.register("torque_junction", () -> new BlockTorqueJunction(CONDUIT_LIGHT_BE));
    public static final DeferredHolder<Item, BlockItem> TORQUE_JUNCTION_ITEM = ITEMS.register("torque_junction", () -> new BlockItem(TORQUE_JUNCTION.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftLight>> SHAFT_LIGHT_BE =
            BLOCK_ENTITIES.register("torque_shaft_light_tile", () -> BlockEntityType.Builder.of(TileTorqueShaftLight::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftMedium>> SHAFT_MEDIUM_BE =
            BLOCK_ENTITIES.register("torque_shaft_medium_tile", () -> BlockEntityType.Builder.of(TileTorqueShaftMedium::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTorqueShaftHeavy>> SHAFT_HEAVY_BE =
            BLOCK_ENTITIES.register("torque_shaft_heavy_tile", () -> BlockEntityType.Builder.of(TileTorqueShaftHeavy::new, AWAutomationBlocks.TORQUE_SHAFT.get()).build(null));
    public static final DeferredHolder<Block, BlockTorqueTransportShaft> TORQUE_SHAFT = BLOCKS.register("torque_shaft", () -> new BlockTorqueTransportShaft(SHAFT_LIGHT_BE));
    public static final DeferredHolder<Item, BlockItem> TORQUE_SHAFT_ITEM = ITEMS.register("torque_shaft", () -> new BlockItem(TORQUE_SHAFT.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileDistributorLight>> DISTRIBUTOR_LIGHT_BE =
            BLOCK_ENTITIES.register("torque_distributor_light_tile", () -> BlockEntityType.Builder.of(TileDistributorLight::new, AWAutomationBlocks.TORQUE_DISTRIBUTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileDistributorMedium>> DISTRIBUTOR_MEDIUM_BE =
            BLOCK_ENTITIES.register("torque_distributor_medium_tile", () -> BlockEntityType.Builder.of(TileDistributorMedium::new, AWAutomationBlocks.TORQUE_DISTRIBUTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileDistributorHeavy>> DISTRIBUTOR_HEAVY_BE =
            BLOCK_ENTITIES.register("torque_distributor_heavy_tile", () -> BlockEntityType.Builder.of(TileDistributorHeavy::new, AWAutomationBlocks.TORQUE_DISTRIBUTOR.get()).build(null));
    public static final DeferredHolder<Block, BlockTorqueDistributor> TORQUE_DISTRIBUTOR = BLOCKS.register("torque_distributor", () -> new BlockTorqueDistributor(DISTRIBUTOR_LIGHT_BE));
    public static final DeferredHolder<Item, BlockItem> TORQUE_DISTRIBUTOR_ITEM = ITEMS.register("torque_distributor", () -> new BlockItem(TORQUE_DISTRIBUTOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStirlingGenerator>> STIRLING_BE =
            BLOCK_ENTITIES.register("stirling_generator_tile", () -> BlockEntityType.Builder.of(TileStirlingGenerator::new, AWAutomationBlocks.STIRLING_GENERATOR.get()).build(null));
    public static final DeferredHolder<Block, BlockStirlingGenerator> STIRLING_GENERATOR = BLOCKS.register("stirling_generator", () -> new BlockStirlingGenerator(STIRLING_BE));
    public static final DeferredHolder<Item, BlockItem> STIRLING_GENERATOR_ITEM = ITEMS.register("stirling_generator", () -> new BlockItem(STIRLING_GENERATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWaterwheelGenerator>> WATERWHEEL_BE =
            BLOCK_ENTITIES.register("waterwheel_generator_tile", () -> BlockEntityType.Builder.of(TileWaterwheelGenerator::new, AWAutomationBlocks.WATERWHEEL_GENERATOR.get()).build(null));
    public static final DeferredHolder<Block, BlockWaterwheelGenerator> WATERWHEEL_GENERATOR = BLOCKS.register("waterwheel_generator", () -> new BlockWaterwheelGenerator(WATERWHEEL_BE));
    public static final DeferredHolder<Item, BlockItem> WATERWHEEL_GENERATOR_ITEM = ITEMS.register("waterwheel_generator", () -> new BlockItem(WATERWHEEL_GENERATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileHandCrankedGenerator>> HAND_CRANKED_BE =
            BLOCK_ENTITIES.register("hand_cranked_generator_tile", () -> BlockEntityType.Builder.of(TileHandCrankedGenerator::new, AWAutomationBlocks.HAND_CRANKED_GENERATOR.get()).build(null));
    public static final DeferredHolder<Block, BlockHandCrankedGenerator> HAND_CRANKED_GENERATOR = BLOCKS.register("hand_cranked_generator", () -> new BlockHandCrankedGenerator(HAND_CRANKED_BE));
    public static final DeferredHolder<Item, BlockItem> HAND_CRANKED_GENERATOR_ITEM = ITEMS.register("hand_cranked_generator", () -> new BlockItem(HAND_CRANKED_GENERATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWindmillBlade>> WINDMILL_BLADE_BE =
            BLOCK_ENTITIES.register("windmill_blade_tile", () -> BlockEntityType.Builder.of(TileWindmillBlade::new, AWAutomationBlocks.WINDMILL_BLADE.get()).build(null));
    public static final DeferredHolder<Block, BlockWindmillBlade> WINDMILL_BLADE = BLOCKS.register("windmill_blade", () -> new BlockWindmillBlade(WINDMILL_BLADE_BE));
    public static final DeferredHolder<Item, BlockItem> WINDMILL_BLADE_ITEM = ITEMS.register("windmill_blade", () -> new BlockItem(WINDMILL_BLADE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWindmillController>> WINDMILL_GENERATOR_BE =
            BLOCK_ENTITIES.register("windmill_generator_tile", () -> BlockEntityType.Builder.of(TileWindmillController::new, AWAutomationBlocks.WINDMILL_GENERATOR.get()).build(null));
    public static final DeferredHolder<Block, BlockWindmillGenerator> WINDMILL_GENERATOR = BLOCKS.register("windmill_generator", () -> new BlockWindmillGenerator(WINDMILL_GENERATOR_BE));
    public static final DeferredHolder<Item, BlockItem> WINDMILL_GENERATOR_ITEM = ITEMS.register("windmill_generator", () -> new BlockItem(WINDMILL_GENERATOR.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileChunkLoaderSimple>> CHUNK_LOADER_SIMPLE_BE =
            BLOCK_ENTITIES.register("chunk_loader_simple_tile", () -> BlockEntityType.Builder.of(TileChunkLoaderSimple::new, AWAutomationBlocks.CHUNK_LOADER_SIMPLE.get()).build(null));
    public static final DeferredHolder<Block, BlockChunkLoaderSimple> CHUNK_LOADER_SIMPLE = BLOCKS.register("chunk_loader_simple", () -> new BlockChunkLoaderSimple(CHUNK_LOADER_SIMPLE_BE));
    public static final DeferredHolder<Item, BlockItem> CHUNK_LOADER_SIMPLE_ITEM = ITEMS.register("chunk_loader_simple", () -> new BlockItem(CHUNK_LOADER_SIMPLE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileChunkLoaderDeluxe>> CHUNK_LOADER_DELUXE_BE =
            BLOCK_ENTITIES.register("chunk_loader_deluxe_tile", () -> BlockEntityType.Builder.of(TileChunkLoaderDeluxe::new, AWAutomationBlocks.CHUNK_LOADER_DELUXE.get()).build(null));
    public static final DeferredHolder<Block, BlockChunkLoaderDeluxe> CHUNK_LOADER_DELUXE = BLOCKS.register("chunk_loader_deluxe", () -> new BlockChunkLoaderDeluxe(CHUNK_LOADER_DELUXE_BE));
    public static final DeferredHolder<Item, BlockItem> CHUNK_LOADER_DELUXE_ITEM = ITEMS.register("chunk_loader_deluxe", () -> new BlockItem(CHUNK_LOADER_DELUXE.get(), new Item.Properties()));

    private AWAutomationBlocks() {
    }
}
