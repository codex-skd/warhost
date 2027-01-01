package com.skd.warhost.core;

import com.skd.warhost.automation.AutomationCapabilities;
import com.skd.warhost.automation.AutomationEvents;
import com.skd.warhost.automation.AutomationModEvents;
import com.skd.warhost.automation.worksite.WorksiteManager;
import com.skd.warhost.core.command.WarhostCommands;
import com.skd.warhost.core.crafting.ResearchRecipeLoader;
import com.skd.warhost.core.init.AWCoreLoot;
import com.skd.warhost.core.inventory.compat.BlockHandlers;
import com.skd.warhost.core.registry.RegistryLoader;
import com.skd.warhost.core.research.ResearchDataLoader;
import com.skd.warhost.core.research.ResearchTracker;
import com.skd.warhost.npc.NpcAttributes;
import com.skd.warhost.npc.NpcDataLoader;
import com.skd.warhost.structure.builder.StructureBuildManager;
import com.skd.warhost.structure.item.ItemLootChestPlacer;
import com.skd.warhost.structure.item.ItemSpawnerPlacer;
import com.skd.warhost.structure.town.WorldTownGenerator;
import com.skd.warhost.structure.worldgen.WorldGenLoader;
import com.skd.warhost.structure.worldgen.WorldGenTickHandler;
import com.skd.warhost.structure.worldgen.WorldStructureGenerator;

/**
 * Common/server event and capability registration entry point. Must be called from
 * {@code onInitialize} after all registries are registered.
 */
public final class CommonEvents {
    public static void register() {
        BlockHandlers.install();
        CoreCapabilities.register();
        AutomationCapabilities.register();
        AutomationModEvents.registerTicketControllers();
        NpcAttributes.register();
        RegistryLoader.registerEvents();
        NpcDataLoader.registerEvents();
        ResearchDataLoader.registerEvents();
        ResearchRecipeLoader.registerEvents();
        AutomationEvents.registerEvents();
        com.skd.warhost.structure.tile.TileGravestone.registerEvents();
        WorksiteManager.registerEvents();
        StructureBuildManager.registerEvents();
        WorldGenTickHandler.registerEvents();
        WorldGenLoader.registerEvents();
        WorldStructureGenerator.registerEvents();
        WorldTownGenerator.registerEvents();
        ResearchTracker.registerEvents();
        com.skd.warhost.npc.event.EventHandler.registerEvents();
        CoreEvents.registerEvents();
        AWCoreLoot.registerEvents();
        WarhostCommands.registerEvents();
        ItemLootChestPlacer.registerEvents();
        ItemSpawnerPlacer.registerEvents();
        com.skd.warhost.structure.event.EventHandler.registerEvents();
    }

    private CommonEvents() {
    }
}
