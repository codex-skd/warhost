package com.skd.warhost.core.chunk.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import java.util.Map;
import java.util.Set;

public final class TicketHelper {
    private final TicketSavedData data;

    TicketHelper(TicketSavedData data) {
        this.data = data;
    }

    public Map<BlockPos, Set<ChunkPos>> getBlockTickets() {
        return data.getBlockTicketsView();
    }

    public void removeAllTickets(BlockPos owner) {
        data.removeOwner(owner);
    }
}
