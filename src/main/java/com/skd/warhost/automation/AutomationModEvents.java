package com.skd.warhost.automation;

import com.skd.warhost.automation.chunkloader.AWChunkLoader;
import com.skd.warhost.core.chunk.compat.ChunkTickets;

public final class AutomationModEvents {
    public static void registerTicketControllers() {
        ChunkTickets.register(AWChunkLoader.CONTROLLER);
    }

    private AutomationModEvents() {
    }
}
