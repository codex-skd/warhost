package com.skd.warhost.core.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Isolates the client-only class reference so a dedicated server never loads it. */
final class ClientNetworkAccess {
    static Player localPlayer() {
        return Minecraft.getInstance().player;
    }

    private ClientNetworkAccess() {
    }
}
