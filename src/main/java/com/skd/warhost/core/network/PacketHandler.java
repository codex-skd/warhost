package com.skd.warhost.core.network;

/**
 * 1.12 PacketHandler replacement. Forge dispatches payloads to the handlers declared in
 * {@link NetworkHandler}; this class is kept as the named entry point of the network module.
 */
public final class PacketHandler {
    public static void register() {
        NetworkHandler.register();
    }

    private PacketHandler() {
    }
}
