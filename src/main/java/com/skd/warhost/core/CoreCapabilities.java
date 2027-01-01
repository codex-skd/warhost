package com.skd.warhost.core;

import com.skd.warhost.core.init.AWCoreBlocks;
import com.skd.warhost.core.inventory.compat.BlockHandlers;

public final class CoreCapabilities {
    public static void register() {
        // Fabric has no entity inventory lookup, and nothing in the mod reads the backpack through a capability.
        BlockHandlers.register(AWCoreBlocks.RESEARCH_STATION_BE.get(),
                (blockEntity, side) -> blockEntity.resourceInventory);
        BlockHandlers.register(com.skd.warhost.npc.init.AWNPCBlocks.TOWN_HALL_BE.get(),
                (blockEntity, side) -> blockEntity.getInventory());
    }

    private CoreCapabilities() {
    }
}
