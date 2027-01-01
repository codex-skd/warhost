package com.skd.warhost;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.research.ResearchDefaults;
import com.skd.warhost.npc.faction.FactionDefaults;
import com.skd.warhost.npc.order.OrderDefaults;
import com.skd.warhost.core.Registration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Warhost.MOD_ID)
public final class Warhost {
    public static final String MOD_ID = "warhost";

    public Warhost(IEventBus modEventBus, ModContainer modContainer) {
        com.skd.warhost.vehicle.init.AWVehicleItems.init();
        Registration.BLOCKS.register(modEventBus);
        Registration.ITEMS.register(modEventBus);
        Registration.CREATIVE_TABS.register(modEventBus);
        Registration.BLOCK_ENTITY_TYPES.register(modEventBus);
        Registration.MENUS.register(modEventBus);
        Registration.ENTITIES.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCEntities.ENTITIES.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCSounds.SOUNDS.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCItems.ITEMS.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCBlocks.BLOCKS.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCBlocks.ITEMS.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCBlocks.BLOCK_ENTITIES.register(modEventBus);
        com.skd.warhost.npc.init.AWNPCMenus.MENUS.register(modEventBus);
        com.skd.warhost.vehicle.init.AWVehicleEntities.ENTITIES.register(modEventBus);
        com.skd.warhost.vehicle.init.AWVehicleSounds.SOUNDS.register(modEventBus);
        com.skd.warhost.vehicle.init.AWVehicleItems.ITEMS.register(modEventBus);
        com.skd.warhost.vehicle.init.AWVehicleMenus.MENUS.register(modEventBus);
        com.skd.warhost.npc.crafting.AWNpcCrafting.TYPES.register(modEventBus);
        com.skd.warhost.npc.crafting.AWNpcCrafting.SERIALIZERS.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureBlocks.BLOCKS.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureBlocks.ITEMS.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureBlocks.BLOCK_ENTITIES.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureItems.ITEMS.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureMenus.MENUS.register(modEventBus);
        com.skd.warhost.structure.init.AWStructureSounds.SOUNDS.register(modEventBus);
        com.skd.warhost.automation.init.AWAutomationBlocks.BLOCKS.register(modEventBus);
        com.skd.warhost.automation.init.AWAutomationBlocks.ITEMS.register(modEventBus);
        com.skd.warhost.automation.init.AWAutomationBlocks.BLOCK_ENTITIES.register(modEventBus);
        com.skd.warhost.automation.init.AWAutomationItems.ITEMS.register(modEventBus);
        com.skd.warhost.automation.init.AWAutomationMenus.MENUS.register(modEventBus);
        com.skd.warhost.core.init.AWCoreBlocks.BLOCKS.register(modEventBus);
        com.skd.warhost.core.init.AWCoreBlocks.ITEMS.register(modEventBus);
        com.skd.warhost.core.init.AWCoreBlocks.BLOCK_ENTITIES.register(modEventBus);
        com.skd.warhost.core.init.AWCoreItems.ITEMS.register(modEventBus);
        com.skd.warhost.core.crafting.ResearchRecipes.TYPES.register(modEventBus);
        com.skd.warhost.core.crafting.ResearchRecipes.SERIALIZERS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        com.skd.warhost.core.init.AWCoreLoot.init();
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.core.manual.ManualContentRegistry.ManualContentParser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.structure.registry.StructureBlockRegistry.Parser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.npc.registry.TargetRegistry.TargetListParser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.npc.registry.FactionRegistry.FactionParser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.npc.registry.NpcDefaultsRegistry.FactionNpcDefaultsParser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.npc.registry.NpcDefaultsRegistry.OwnedNpcDefaultsParser());
        com.skd.warhost.core.registry.RegistryLoader.registerParser(new com.skd.warhost.npc.registry.FactionTradeListRegistry.Parser());
        FactionDefaults.registerAll();
        OrderDefaults.registerAll();
        ResearchDefaults.registerAll();
        com.skd.warhost.compat.epicfight.EpicFightCompat.init(modEventBus);
    }
}
