package com.skd.warhost.core.interfaces;

import net.neoforged.neoforge.common.ticket.SimpleTicket;

public interface IChunkLoaderTile {
    // 1.12 used ForgeChunkManager.Ticket; NeoForge 1.21 exposes ticket objects instead.
    void setTicket(SimpleTicket<?> ticket);
}
