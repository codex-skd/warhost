package com.skd.warhost.automation;

import com.skd.warhost.automation.init.AWAutomationBlocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = "warhost")
public final class AutomationCapabilities {
    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AWAutomationBlocks.WAREHOUSE_STORAGE_BE.get(),
                (storage, side) -> storage.getInventoryHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AWAutomationBlocks.WAREHOUSE_INTERFACE_BE.get(),
                (warehouseInterface, side) -> warehouseInterface.getInventory());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AWAutomationBlocks.MAILBOX_BE.get(),
                (mailbox, side) -> {
                    if (side != null && mailbox.receivedSides.contains(side)) {
                        return mailbox.receivedInventory;
                    }
                    if (side != null && mailbox.sendSides.contains(side)) {
                        return mailbox.sendInventory;
                    }
                    return null;
                });
    }

    private AutomationCapabilities() {
    }
}
