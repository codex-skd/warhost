package com.skd.warhost.core;

import com.skd.warhost.core.init.AWCoreBlocks;
import com.skd.warhost.core.init.AWCoreItems;
import com.skd.warhost.core.inventory.ItemHandlerBackpack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = "warhost")
public final class CoreCapabilities {
    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AWCoreBlocks.RESEARCH_STATION_BE.get(),
                (blockEntity, side) -> blockEntity.resourceInventory);
        event.registerItem(Capabilities.ItemHandler.ITEM,
                (stack, context) -> new ItemHandlerBackpack(stack, com.skd.warhost.core.item.ItemBackpack.getSlots(stack)),
                AWCoreItems.BACKPACK.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                com.skd.warhost.npc.init.AWNPCBlocks.TOWN_HALL_BE.get(),
                (blockEntity, side) -> blockEntity.getInventory());
        event.registerEntity(Capabilities.ItemHandler.ENTITY,
                com.skd.warhost.vehicle.init.AWVehicleEntities.VEHICLE.get(),
                (vehicle, side) -> vehicle.inventory == null ? null : vehicle.inventory.storageInventory);
    }

    private CoreCapabilities() {
    }
}
