package com.skd.warhost.structure.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Client-only accessor; only loaded when called from client-side code paths. */
public final class ClientPlayerAccess {
    private ClientPlayerAccess() {
    }

    public static Player get() {
        return Minecraft.getInstance().player;
    }
}
