package com.skd.warhost;

import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.init.AWAutomationItems;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.core.CommonEvents;
import com.skd.warhost.core.Config;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.chunk.compat.ChunkTickets;
import com.skd.warhost.core.crafting.ResearchRecipes;
import com.skd.warhost.core.init.AWCoreBlocks;
import com.skd.warhost.core.init.AWCoreItems;
import com.skd.warhost.core.init.AWCoreLoot;
import com.skd.warhost.core.manual.ManualContentRegistry;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.platform.compat.Platform;
import com.skd.warhost.core.registry.RegistryLoader;
import com.skd.warhost.core.registry.compat.RegistryBootstrap;
import com.skd.warhost.core.research.ResearchDefaults;
import com.skd.warhost.npc.crafting.AWNpcCrafting;
import com.skd.warhost.npc.faction.FactionDefaults;
import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.init.AWNPCSounds;
import com.skd.warhost.npc.order.OrderDefaults;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.npc.registry.FactionTradeListRegistry;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.registry.TargetRegistry;
import com.skd.warhost.structure.init.AWStructureBlocks;
import com.skd.warhost.structure.init.AWStructureItems;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.init.AWStructureSounds;
import com.skd.warhost.structure.registry.StructureBlockRegistry;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import com.skd.warhost.vehicle.init.AWVehicleItems;
import com.skd.warhost.vehicle.init.AWVehicleMenus;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Warhost implements ModInitializer {
    public static final String MOD_ID = "warhost";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Platform.trackServer();
        Config.load();
        AWVehicleItems.init();
        registerRegistries();
        AWCoreLoot.init();
        registerParsers();
        FactionDefaults.registerAll();
        OrderDefaults.registerAll();
        ResearchDefaults.registerAll();
        NetworkHandler.register();
        CommonEvents.register();
        ChunkTickets.init();
        LOGGER.info("Warhost initialized.");
    }

    private static void registerRegistries() {
        RegistryBootstrap.registerAll(
                Registration.BLOCKS,
                Registration.ITEMS,
                Registration.CREATIVE_TABS,
                Registration.BLOCK_ENTITY_TYPES,
                Registration.MENUS,
                Registration.ENTITIES,
                AWNPCEntities.ENTITIES,
                AWNPCSounds.SOUNDS,
                AWNPCItems.ITEMS,
                AWNPCBlocks.BLOCKS,
                AWNPCBlocks.ITEMS,
                AWNPCBlocks.BLOCK_ENTITIES,
                AWNPCMenus.MENUS,
                AWVehicleEntities.ENTITIES,
                AWVehicleSounds.SOUNDS,
                AWVehicleItems.ITEMS,
                AWVehicleMenus.MENUS,
                AWNpcCrafting.TYPES,
                AWNpcCrafting.SERIALIZERS,
                AWStructureBlocks.BLOCKS,
                AWStructureBlocks.ITEMS,
                AWStructureBlocks.BLOCK_ENTITIES,
                AWStructureItems.ITEMS,
                AWStructureMenus.MENUS,
                AWStructureSounds.SOUNDS,
                AWAutomationBlocks.BLOCKS,
                AWAutomationBlocks.ITEMS,
                AWAutomationBlocks.BLOCK_ENTITIES,
                AWAutomationItems.ITEMS,
                AWAutomationMenus.MENUS,
                AWCoreBlocks.BLOCKS,
                AWCoreBlocks.ITEMS,
                AWCoreBlocks.BLOCK_ENTITIES,
                AWCoreItems.ITEMS,
                ResearchRecipes.TYPES,
                ResearchRecipes.SERIALIZERS);
    }

    private static void registerParsers() {
        RegistryLoader.registerParser(new ManualContentRegistry.ManualContentParser());
        RegistryLoader.registerParser(new StructureBlockRegistry.Parser());
        RegistryLoader.registerParser(new TargetRegistry.TargetListParser());
        RegistryLoader.registerParser(new FactionRegistry.FactionParser());
        RegistryLoader.registerParser(new NpcDefaultsRegistry.FactionNpcDefaultsParser());
        RegistryLoader.registerParser(new NpcDefaultsRegistry.OwnedNpcDefaultsParser());
        RegistryLoader.registerParser(new FactionTradeListRegistry.Parser());
    }
}
