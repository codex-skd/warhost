package com.skd.warhost.core.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * 1.12 PacketHandler replacement. NeoForge dispatches payloads to the handlers declared in
 * {@link NetworkHandler}; this class is kept as the named entry point of the network module.
 */
public final class PacketHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        NetworkHandler.register(event);
    }

    private PacketHandler() {
    }
}
