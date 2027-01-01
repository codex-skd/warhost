package com.skd.warhost.core.network;

import net.minecraft.world.entity.player.Player;

public final class PacketContext {
    private final Player player;

    private PacketContext(Player player) {
        this.player = player;
    }

    public static PacketContext of(Player player) {
        return new PacketContext(player);
    }

    public Player player() {
        return player;
    }

    public void enqueueWork(Runnable work) {
        work.run();
    }
}
