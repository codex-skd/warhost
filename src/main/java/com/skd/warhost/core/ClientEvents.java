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
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "warhost", value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Registration.ENGINEERING_STATION_MENU.get(), GuiEngineeringStation::new);
        event.register(Registration.BACKPACK_MENU.get(), GuiBackpack::new);
        event.register(Registration.INFO_TOOL_MENU.get(), GuiInfoTool::new);
        event.register(Registration.MANUAL_MENU.get(), GuiManual::new);
        event.register(Registration.RESEARCH_BOOK_MENU.get(), GuiResearchBook::new);
        event.register(Registration.RESEARCH_STATION_MENU.get(), GuiResearchStation::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.STRUCTURE_SELECTION.get(), com.skd.warhost.structure.gui.GuiStructureSelection::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.DRAFTING_STATION.get(), com.skd.warhost.structure.gui.GuiDraftingStation::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.TOWN_SELECTION.get(), com.skd.warhost.structure.gui.GuiTownSelection::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.STATUE.get(), com.skd.warhost.structure.gui.GuiStatue::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.STAKE.get(), com.skd.warhost.structure.gui.GuiStake::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.SOUND_BLOCK.get(), com.skd.warhost.structure.gui.GuiSoundBlock::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.LOOT_BASKET.get(), com.skd.warhost.structure.gui.GuiLootBasket::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.LOOT_CHEST_PLACER.get(), com.skd.warhost.structure.gui.GuiLootChestPlacer::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.STRUCTURE_SCANNER.get(), com.skd.warhost.structure.gui.GuiStructureScanner::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.GATE_CONTROL.get(), com.skd.warhost.structure.gui.GuiGateControl::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.SPAWNER_ADVANCED.get(), com.skd.warhost.structure.gui.GuiSpawnerAdvanced::new);
        event.register(com.skd.warhost.structure.init.AWStructureMenus.SPAWNER_ADVANCED_INVENTORY.get(), com.skd.warhost.structure.gui.GuiSpawnerAdvancedInventory::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_INVENTORY.get(), com.skd.warhost.npc.gui.GuiNpcInventory::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_CREATIVE.get(), com.skd.warhost.npc.gui.GuiNpcCreativeControls::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_BARD.get(), com.skd.warhost.npc.gui.GuiNpcBard::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_BARD.get(), com.skd.warhost.npc.gui.GuiNpcFactionBard::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_PLAYER_OWNED_TRADE.get(), com.skd.warhost.npc.gui.GuiNpcPlayerOwnedTrade::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_TRADE_VIEW.get(), com.skd.warhost.npc.gui.GuiNpcFactionTradeView::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.NPC_FACTION_TRADE_SETUP.get(), com.skd.warhost.npc.gui.GuiNpcFactionTradeSetup::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.WORK_ORDER.get(), com.skd.warhost.npc.gui.GuiWorkOrder::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.UPKEEP_ORDER.get(), com.skd.warhost.npc.gui.GuiUpkeepOrder::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.COMBAT_ORDER.get(), com.skd.warhost.npc.gui.GuiCombatOrder::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.ROUTING_ORDER.get(), com.skd.warhost.npc.gui.GuiRoutingOrder::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.TRADE_ORDER.get(), com.skd.warhost.npc.gui.GuiTradeOrder::new);
        event.register(com.skd.warhost.npc.init.AWNPCMenus.TOWN_HALL.get(), com.skd.warhost.npc.gui.GuiTownHallInventory::new);

        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_QUARRY.get(), com.skd.warhost.automation.gui.GuiWorksiteQuarry::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_CROP_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteCropFarm::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_TREE_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteTreeFarm::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FRUIT_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteFruitFarm::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_ANIMAL_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteAnimalFarm::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FISH_FARM.get(), com.skd.warhost.automation.gui.GuiWorksiteFishFarm::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_ANIMAL_CONTROL.get(), com.skd.warhost.automation.gui.GuiWorksiteAnimalControl::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_FISH_CONTROL.get(), com.skd.warhost.automation.gui.GuiWorksiteFishControl::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_BOUNDS.get(), com.skd.warhost.automation.gui.GuiWorksiteBoundsAdjust::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_QUARRY_BOUNDS.get(), com.skd.warhost.automation.gui.GuiWorksiteQuarryBounds::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_INVENTORY_SIDES.get(), com.skd.warhost.automation.gui.GuiWorksiteInventorySideSelection::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WORKSITE_AUTO_CRAFTING.get(), com.skd.warhost.automation.gui.GuiWorksiteAutoCrafting::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.MAILBOX.get(), com.skd.warhost.automation.gui.GuiMailboxInventory::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.CHUNK_LOADER_DELUXE.get(), com.skd.warhost.automation.gui.GuiChunkLoaderDeluxe::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.STIRLING_GENERATOR.get(), com.skd.warhost.automation.gui.GuiStirlingGenerator::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_CONTROL.get(), com.skd.warhost.automation.gui.GuiWarehouseControl::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STORAGE.get(), com.skd.warhost.automation.gui.GuiWarehouseStorage::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_INTERFACE.get(), com.skd.warhost.automation.gui.GuiWarehouseInterface::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_CRAFTING.get(), com.skd.warhost.automation.gui.GuiWarehouseCraftingStation::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STOCK_VIEWER.get(), com.skd.warhost.automation.gui.GuiWarehouseStockViewer::new);
        event.register(com.skd.warhost.automation.init.AWAutomationMenus.WAREHOUSE_STOCK_LINKER.get(), com.skd.warhost.automation.gui.GuiWarehouseStockLinker::new);
        event.register(com.skd.warhost.vehicle.init.AWVehicleMenus.VEHICLE_INVENTORY.get(), com.skd.warhost.vehicle.gui.GuiVehicleInventory::new);
        event.register(com.skd.warhost.vehicle.init.AWVehicleMenus.VEHICLE_AMMO_SELECTION.get(), com.skd.warhost.vehicle.gui.GuiVehicleAmmoSelection::new);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        InputHandler.initKeyBindings(event);
        com.skd.warhost.automation.AutomationInputHandler.initKeyBindings(event);
        com.skd.warhost.vehicle.input.VehicleInputHandler.initKeyBindings(event);
    }
    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new com.skd.warhost.core.crafting.ResearchRecipeLoader());
        event.registerReloadListener(new com.skd.warhost.core.research.ResearchDataLoader());
        event.registerReloadListener(new com.skd.warhost.core.manual.ManualContentLoader());
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (com.skd.warhost.npc.init.AWNPCEntities.NpcDeclaration declaration
                : com.skd.warhost.npc.init.AWNPCEntities.getNpcMap().values()) {
            if (com.skd.warhost.npc.entity.faction.NpcFaction.class.isAssignableFrom(declaration.getEntityClass())) {
                registerFactionRenderer(event, declaration.getEntityType());
            } else {
                registerNpcRenderer(event, declaration.getEntityType());
            }
        }
        registerFactionRenderer(event, com.skd.warhost.npc.init.AWNPCEntities.NPC_FACTION.get());
        event.registerEntityRenderer(Registration.CHAIR_SEAT.get(), NoopRenderer::new);
        event.registerEntityRenderer(Registration.STRUCTURE_SEAT.get(), NoopRenderer::new);
        event.registerEntityRenderer(Registration.GATE.get(), com.skd.warhost.structure.render.gate.GateRenderer::new);
        event.registerEntityRenderer(com.skd.warhost.vehicle.init.AWVehicleEntities.VEHICLE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.vehicle.render.RenderVehicle::new);
        event.registerEntityRenderer(com.skd.warhost.vehicle.init.AWVehicleEntities.MISSILE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.vehicle.render.RenderMissile::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.STATUE_BE.get(), com.skd.warhost.structure.render.statue.StatueRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.STAKE_BE.get(), com.skd.warhost.structure.render.StakeRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.SOUND_BLOCK_BE.get(), com.skd.warhost.structure.render.SoundBlockRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_LOOT_CHEST_BE.get(), com.skd.warhost.structure.render.RenderAdvancedLootChest::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.ADVANCED_SPAWNER_BE.get(), com.skd.warhost.structure.render.RenderAdvancedSpawner::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.PROTECTION_FLAG_BE.get(), com.skd.warhost.structure.render.ProtectionFlagRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.DECORATIVE_FLAG_BE.get(), com.skd.warhost.structure.render.ProtectionFlagRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.WOODEN_COFFIN_BE.get(), com.skd.warhost.structure.render.CoffinRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.STONE_COFFIN_BE.get(), com.skd.warhost.structure.render.CoffinRenderer::new);
        event.registerBlockEntityRenderer(com.skd.warhost.structure.init.AWStructureBlocks.STRUCTURE_SCANNER_BE.get(), com.skd.warhost.structure.render.StructureScannerRenderer::new);
        registerAutomationRenderers(event);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerAutomationRenderers(EntityRenderersEvent.RegisterRenderers event) {
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.QUARRY_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.CROP_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.TREE_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FRUIT_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.ANIMAL_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FISH_FARM_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.AUTO_CRAFTING_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CONTROL_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CRAFTING_BE, com.skd.warhost.automation.render.WorksiteRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_VIEWER_BE, com.skd.warhost.automation.render.WarehouseStockViewerRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_LINKER_BE, com.skd.warhost.automation.render.WarehouseStockLinkerRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.STIRLING_BE, com.skd.warhost.automation.render.StirlingGeneratorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WATERWHEEL_BE, com.skd.warhost.automation.render.WaterwheelGeneratorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.HAND_CRANKED_BE, com.skd.warhost.automation.render.HandCrankedGeneratorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_BLADE_BE, com.skd.warhost.automation.render.WindmillBladeRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.WINDMILL_GENERATOR_BE, com.skd.warhost.automation.render.WindmillGeneratorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_STORAGE_BE, com.skd.warhost.automation.render.FlywheelStorageRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_LIGHT_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_MEDIUM_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.CONDUIT_HEAVY_BE, com.skd.warhost.automation.render.TorqueJunctionRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_LIGHT_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_MEDIUM_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.SHAFT_HEAVY_BE, com.skd.warhost.automation.render.TorqueShaftRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_LIGHT_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_MEDIUM_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.DISTRIBUTOR_HEAVY_BE, com.skd.warhost.automation.render.TorqueDistributorRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_LIGHT_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_MEDIUM_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
        registerBER(event, com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_HEAVY_BE, com.skd.warhost.automation.render.FlywheelControllerRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerBER(EntityRenderersEvent.RegisterRenderers event,
                                    net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, ?> holder,
                                    net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider provider) {
        event.registerBlockEntityRenderer((net.minecraft.world.level.block.entity.BlockEntityType) holder.get(), provider);
    }


    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerNpcRenderer(EntityRenderersEvent.RegisterRenderers event,
                                            net.minecraft.world.entity.EntityType<?> type) {
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) type,
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.npc.client.NpcRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerFactionRenderer(EntityRenderersEvent.RegisterRenderers event,
                                                net.minecraft.world.entity.EntityType<?> type) {
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) type,
                (net.minecraft.client.renderer.entity.EntityRendererProvider) com.skd.warhost.npc.client.NpcFactionRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NpcFactionModel.LAYER, NpcFactionModel::createBodyLayer);
        event.registerLayerDefinition(com.skd.warhost.structure.render.statue.StatueModelBase.LAYER,
                com.skd.warhost.structure.render.statue.StatueModelBase::createBodyLayer);
    }

    private ClientEvents() {
    }
}
