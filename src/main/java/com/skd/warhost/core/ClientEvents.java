package com.skd.warhost.core;

import com.skd.warhost.core.gui.GuiEngineeringStation;
import com.skd.warhost.core.gui.GuiBackpack;
import com.skd.warhost.core.gui.GuiInfoTool;
import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.GuiResearchBook;
import com.skd.warhost.core.gui.GuiResearchStation;
import com.skd.warhost.core.input.InputHandler;
import com.skd.warhost.npc.client.NpcFactionModel;
import com.skd.warhost.npc.client.NpcFactionRenderer;
import com.skd.warhost.core.event.compat.ReloadListeners;
import com.skd.warhost.npc.client.NPCItemColors;
import com.skd.warhost.npc.client.NpcCommandOverlayRenderer;
import com.skd.warhost.npc.client.NpcExtendedReachHandler;
import com.skd.warhost.npc.client.NpcWorkLinesRenderer;
import com.skd.warhost.structure.render.BlockHighlightRenderer;
import com.skd.warhost.structure.render.StructureBoxRenderer;
import com.skd.warhost.structure.render.StructureEntryBBRenderer;
import com.skd.warhost.vehicle.input.VehicleInputHandler;
import com.skd.warhost.vehicle.render.RenderOverlay;
import com.skd.warhost.vehicle.render.RenderOverlayAdvanced;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.ResourceLocation;
import com.skd.warhost.core.registry.compat.DeferredHolder;

public final class ClientEvents {
    public static void registerScreens() {
        MenuScreens.register(Registration.ENGINEERING_STATION_MENU.get(), GuiEngineeringStation::new);
        MenuScreens.register(Registration.BACKPACK_MENU.get(), GuiBackpack::new);
        MenuScreens.register(Registration.INFO_TOOL_MENU.get(), GuiInfoTool::new);
        MenuScreens.register(Registration.MANUAL_MENU.get(), GuiManual::new);
        MenuScreens.register(Registration.RESEARCH_BOOK_MENU.get(), GuiResearchBook::new);
        MenuScreens.register(Registration.RESEARCH_STATION_MENU.get(), GuiResearchStation::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.STRUCTURE_SELECTION.get(), com.skd.warhost.structure.gui.GuiStructureSelection::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.DRAFTING_STATION.get(), com.skd.warhost.structure.gui.GuiDraftingStation::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.TOWN_SELECTION.get(), com.skd.warhost.structure.gui.GuiTownSelection::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.STATUE.get(), com.skd.warhost.structure.gui.GuiStatue::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.STAKE.get(), com.skd.warhost.structure.gui.GuiStake::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.SOUND_BLOCK.get(), com.skd.warhost.structure.gui.GuiSoundBlock::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.LOOT_BASKET.get(), com.skd.warhost.structure.gui.GuiLootBasket::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.LOOT_CHEST_PLACER.get(), com.skd.warhost.structure.gui.GuiLootChestPlacer::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.STRUCTURE_SCANNER.get(), com.skd.warhost.structure.gui.GuiStructureScanner::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.GATE_CONTROL.get(), com.skd.warhost.structure.gui.GuiGateControl::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.SPAWNER_ADVANCED.get(), com.skd.warhost.structure.gui.GuiSpawnerAdvanced::new);
        MenuScreens.register(com.skd.warhost.structure.init.AWStructureMenus.SPAWNER_ADVANCED_INVENTORY.get(), com.skd.warhost.structure.gui.GuiSpawnerAdvancedInventory::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_INVENTORY.get(), com.skd.warhost.npc.gui.GuiNpcInventory::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_CREATIVE.get(), com.skd.warhost.npc.gui.GuiNpcCreativeControls::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_BARD.get(), com.skd.warhost.npc.gui.GuiNpcBard::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_BARD.get(), com.skd.warhost.npc.gui.GuiNpcFactionBard::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_PLAYER_OWNED_TRADE.get(), com.skd.warhost.npc.gui.GuiNpcPlayerOwnedTrade::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_TRADE_VIEW.get(), com.skd.warhost.npc.gui.GuiNpcFactionTradeView::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_TRADE_SETUP.get(), com.skd.warhost.npc.gui.GuiNpcFactionTradeSetup::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.WORK_ORDER.get(), com.skd.warhost.npc.gui.GuiWorkOrder::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.UPKEEP_ORDER.get(), com.skd.warhost.npc.gui.GuiUpkeepOrder::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.COMBAT_ORDER.get(), com.skd.warhost.npc.gui.GuiCombatOrder::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.ROUTING_ORDER.get(), com.skd.warhost.npc.gui.GuiRoutingOrder::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.TRADE_ORDER.get(), com.skd.warhost.npc.gui.GuiTradeOrder::new);
        MenuScreens.register(com.skd.warhost.npc.init.AWNPCMenus.TOWN_HALL.get(), com.skd.warhost.npc.gui.GuiTownHallInventory::new);

        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_QUARRY.get(), com.skd.warhost.automation.gui.GuiWorksiteQuarry::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_CROP_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteCropFarm::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_TREE_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteTreeFarm::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FRUIT_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteFruitFarm::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_ANIMAL_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteAnimalFarm::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FISH_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteFishFarm::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_ANIMAL_CONTROL.get(), com.skd.warhost.automation.gui.GuiWorksiteAnimalControl::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FISH_CONTROL.get(), com.skd.warhost.automation.gui.GuiWorksiteFishControl::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_BOUNDS.get(), com.skd.warhost.automation.gui.GuiWorksiteBoundsAdjust::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_QUARRY_BOUNDS.get(), com.skd.warhost.automation.gui.GuiWorksiteQuarryBounds::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_INVENTORY_SIDES.get(), com.skd.warhost.automation.gui.GuiWorksiteInventorySideSelection::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_AUTO_CRAFTING.get(), com.skd.warhost.automation.gui.GuiWorksiteAutoCrafting::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.MAILBOX.get(), com.skd.warhost.automation.gui.GuiMailboxInventory::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.CHUNK_LOADER_DELUXE.get(), com.skd.warhost.automation.gui.GuiChunkLoaderDeluxe::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.STIRLING_GENERATOR.get(), com.skd.warhost.automation.gui.GuiStirlingGenerator::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_CONTROL.get(), com.skd.warhost.automation.gui.GuiWarehouseControl::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STORAGE.get(), com.skd.warhost.automation.gui.GuiWarehouseStorage::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_INTERFACE.get(), com.skd.warhost.automation.gui.GuiWarehouseInterface::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_CRAFTING.get(), com.skd.warhost.automation.gui.GuiWarehouseCraftingStation::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STOCK_VIEWER.get(), com.skd.warhost.automation.gui.GuiWarehouseStockViewer::new);
        MenuScreens.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STOCK_LINKER.get(), com.skd.warhost.automation.gui.GuiWarehouseStockLinker::new);
        MenuScreens.register(com.skd.warhost.vehicle.init.AWVehicleMenus.VEHICLE_INVENTORY.get(), com.skd.warhost.vehicle.gui.GuiVehicleInventory::new);
        MenuScreens.register(com.skd.warhost.vehicle.init.AWVehicleMenus.VEHICLE_AMMO_SELECTION.get(), com.skd.warhost.vehicle.gui.GuiVehicleAmmoSelection::new);
    }

    public static void registerKeyMappings() {
        InputHandler.initKeyBindings();
        com.skd.warhost.automation.AutomationInputHandler.initKeyBindings();
        VehicleInputHandler.initKeyBindings();
    }
    public static void registerClientReloadListeners() {
        ReloadListeners.registerClientResources(ResourceLocation.fromNamespaceAndPath("warhost", "client_research_recipes"),
                new com.skd.warhost.core.crafting.ResearchRecipeLoader());
        ReloadListeners.registerClientResources(ResourceLocation.fromNamespaceAndPath("warhost", "client_research_data"),
                new com.skd.warhost.core.research.ResearchDataLoader());
        ReloadListeners.registerClientResources(ResourceLocation.fromNamespaceAndPath("warhost", "manual_content"),
                new com.skd.warhost.core.manual.ManualContentLoader());
    }

    /**
     * Fabric ignores the "render_type" key that NeoForge reads from block models, so those layers are declared here.
     */
    public static void registerBlockRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(),
                com.skd.warhost.npc.init.AWNPCBlocks.TOWN_HALL.get(),
                com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER.get(),
                com.skd.warhost.structure.init.AWStructureBlocks.BRAZIER_FLAME.get());
    }

    public static void registerRenderers() {
        for (com.skd.warhost.npc.init.AWNPCEntities.NpcDeclaration declaration
                : com.skd.warhost.npc.init.AWNPCEntities.getNpcMap().values()) {
            if (com.skd.warhost.npc.entity.faction.NpcFaction.class.isAssignableFrom(declaration.getEntityClass())) {
                registerFactionRenderer(declaration.getEntityType());
            } else {
                registerNpcRenderer(declaration.getEntityType());
            }
        }
        registerFactionRenderer(com.skd.warhost.npc.init.AWNPCEntities.NPC_FACTION.get());
        EntityRendererRegistry.register(Registration.CHAIR_SEAT.get(), NoopRenderer::new);
        EntityRendererRegistry.register(Registration.STRUCTURE_SEAT.get(), NoopRenderer::new);
        EntityRendererRegistry.register(Registration.CATAPULT.get(), NoopRenderer::new);
        EntityRendererRegistry.register(Registration.BASIC_MISSILE.get(), NoopRenderer::new);
        EntityRendererRegistry.register(Registration.GATE.get(), com.skd.warhost.structure.render.gate.GateRenderer::new);
        EntityRendererRegistry.register(com.skd.warhost.vehicle.init.AWVehicleEntities.VEHICLE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.vehicle.render.RenderVehicle::new);
        EntityRendererRegistry.register(com.skd.warhost.vehicle.init.AWVehicleEntities.MISSILE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.vehicle.render.RenderMissile::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.STATUE_BE.get(), com.skd.warhost.structure.render.statue.StatueRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.STAKE_BE.get(), com.skd.warhost.structure.render.StakeRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.SOUND_BLOCK_BE.get(), com.skd.warhost.structure.render.SoundBlockRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_LOOT_CHEST_BE.get(), com.skd.warhost.structure.render.RenderAdvancedLootChest::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER_BE.get(), com.skd.warhost.structure.render.RenderAdvancedSpawner::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.PROTECTION_FLAG_BE.get(), com.skd.warhost.structure.render.ProtectionFlagRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.DECORATIVE_FLAG_BE.get(), com.skd.warhost.structure.render.ProtectionFlagRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.WOODEN_COFFIN_BE.get(), com.skd.warhost.structure.render.CoffinRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.STONE_COFFIN_BE.get(), com.skd.warhost.structure.render.CoffinRenderer::new);
        BlockEntityRenderers.register(com.skd.warhost.structure.init.AWStructureBlocks.STRUCTURE_SCANNER_BE.get(), com.skd.warhost.structure.render.StructureScannerRenderer::new);
        registerAutomationRenderers();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerAutomationRenderers() {
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.QUARRY_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.CROP_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.TREE_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FRUIT_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.ANIMAL_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FISH_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.AUTO_CRAFTING_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CONTROL_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CRAFTING_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_VIEWER_BE, com.skd.warhost.automation.render.WarehouseStockViewerRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_LINKER_BE, com.skd.warhost.automation.render.WarehouseStockLinkerRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.STIRLING_BE, com.skd.warhost.automation.render.StirlingGeneratorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WATERWHEEL_BE, com.skd.warhost.automation.render.WaterwheelGeneratorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.HAND_CRANKED_BE, com.skd.warhost.automation.render.HandCrankedGeneratorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_BLADE_BE, com.skd.warhost.automation.render.WindmillBladeRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_GENERATOR_BE, com.skd.warhost.automation.render.WindmillGeneratorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_STORAGE_BE, com.skd.warhost.automation.render.FlywheelStorageRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_LIGHT_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_MEDIUM_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_HEAVY_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_LIGHT_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_MEDIUM_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_HEAVY_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_LIGHT_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_MEDIUM_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_HEAVY_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_LIGHT_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_MEDIUM_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
        registerBER(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_HEAVY_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerBER(DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, ?> holder,
                                    net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider provider) {
        BlockEntityRenderers.register((net.minecraft.world.level.block.entity.BlockEntityType) holder.get(), provider);
    }


    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerNpcRenderer(net.minecraft.world.entity.EntityType<?> type) {
        EntityRendererRegistry.register((net.minecraft.world.entity.EntityType) type,
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.npc.client.NpcRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerFactionRenderer(net.minecraft.world.entity.EntityType<?> type) {
        EntityRendererRegistry.register((net.minecraft.world.entity.EntityType) type,
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.npc.client.NpcFactionRenderer::new);
    }

    public static void registerLayerDefinitions() {
        EntityModelLayerRegistry.registerModelLayer(NpcFactionModel.LAYER, NpcFactionModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(com.skd.warhost.structure.render.statue.StatueModelBase.LAYER,
                com.skd.warhost.structure.render.statue.StatueModelBase::createBodyLayer);
    }

    /**
     * Must be called from {@code onInitializeClient} after all registries are registered.
     */
    public static void register() {
        registerKeyMappings();
        registerScreens();
        registerClientReloadListeners();
        registerLayerDefinitions();
        registerRenderers();
        registerBlockRenderLayers();
        NPCItemColors.registerItemColors();
        NPCItemColors.clientSetup();
        ClientCommands.registerEvents();
        InputHandler.registerEvents();
        VehicleInputHandler.registerEvents();
        NpcExtendedReachHandler.registerEvents();
        NpcCommandOverlayRenderer.registerEvents();
        NpcWorkLinesRenderer.registerEvents();
        BlockHighlightRenderer.registerEvents();
        StructureBoxRenderer.registerEvents();
        StructureEntryBBRenderer.registerEvents();
        RenderOverlayAdvanced.registerEvents();
        RenderOverlay.registerEvents();
    }

    private ClientEvents() {
    }
}
