package com.skd.warhost.core.interfaces;

public interface IChunkLoaderTile {
    // 1.12 used ForgeChunkManager.Ticket; Forge 1.21 tracks tickets internally by owner.
    void setTicket(Object ticket);
}
