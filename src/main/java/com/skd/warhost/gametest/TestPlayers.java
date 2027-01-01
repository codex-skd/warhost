package com.skd.warhost.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/** Builds a real survival ServerPlayer with an embedded outbound packet channel. */
final class TestPlayers {
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private final ServerPlayer player;
    private final EmbeddedChannel channel;

    private TestPlayers(ServerLevel level, double x, double y, double z, GameType gameType) {
        String name = "t" + Integer.toString(COUNTER.incrementAndGet(), 36);
        if (name.length() > 16) {
            name = name.substring(0, 16);
        }
        GameProfile profile = new GameProfile(UUID.randomUUID(), name);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer created = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel embedded = new EmbeddedChannel(connection);
        // Without declared channels NeoForge refuses to open modded menus.
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, created, cookie);
        created.setGameMode(gameType);
        created.moveTo(x, y, z, 0.0F, 0.0F);
        created.invulnerableTime = 0;
        this.player = created;
        this.channel = embedded;
    }

    static TestPlayers create(ServerLevel level, double x, double y, double z) {
        return new TestPlayers(level, x, y, z, GameType.SURVIVAL);
    }

    static TestPlayers createCreative(ServerLevel level, double x, double y, double z) {
        return new TestPlayers(level, x, y, z, GameType.CREATIVE);
    }

    ServerPlayer player() {
        return player;
    }

    void setGameMode(GameType gameType) {
        player.setGameMode(gameType);
    }

    List<Object> outboundMessages() {
        return new ArrayList<>(channel.outboundMessages());
    }

    List<Object> drainOutboundMessages() {
        List<Object> messages = new ArrayList<>();
        Queue<Object> queue = channel.outboundMessages();
        Object next;
        while ((next = queue.poll()) != null) {
            messages.add(next);
        }
        return messages;
    }

    void remove() {
        if (player.getServer() != null) {
            player.getServer().getPlayerList().remove(player);
        }
        channel.finishAndReleaseAll();
    }
}
