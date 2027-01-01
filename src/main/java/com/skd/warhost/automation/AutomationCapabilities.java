package com.skd.warhost.automation;

import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.core.inventory.compat.BlockHandlers;

public final class AutomationCapabilities {
    public static void register() {
        BlockHandlers.register(AWAutomationBlocks.WAREHOUSE_STORAGE_BE.get(),
                (storage, side) -> storage.getInventoryHandler());
        BlockHandlers.register(AWAutomationBlocks.WAREHOUSE_INTERFACE_BE.get(),
                (warehouseInterface, side) -> warehouseInterface.getInventory());
        BlockHandlers.register(AWAutomationBlocks.MAILBOX_BE.get(), (mailbox, side) -> {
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
