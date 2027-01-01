package com.skd.warhost.core.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.concurrent.CompletableFuture;

/**
 * Forge adapter that keeps the NeoForge {@code IPayloadContext} surface used by the payload handlers
 * ({@link #player()} and {@link #enqueueWork(Runnable)}) on top of {@link CustomPayloadEvent.Context}.
 */
public final class IPayloadContext {
    private final CustomPayloadEvent.Context context;

    IPayloadContext(CustomPayloadEvent.Context context) {
        this.context = context;
    }

    /** The sending player on the server, or the local player when the payload arrives on the client. */
    public Player player() {
        ServerPlayer sender = context.getSender();
        return sender != null ? sender : ClientNetworkAccess.localPlayer();
    }

    public CompletableFuture<Void> enqueueWork(Runnable work) {
        return context.enqueueWork(work);
    }
}
