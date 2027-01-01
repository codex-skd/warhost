package com.skd.warhost.core.interfaces;

import net.minecraft.server.level.Ticket;

public interface IChunkLoaderTile {
    // 1.12 used ForgeChunkManager.Ticket; vanilla 1.21 exposes net.minecraft.server.level.Ticket instead.
    void setTicket(Ticket<?> ticket);
}
