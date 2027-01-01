package com.skd.warhost.core.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Forge replacement for the 1.12 AWFakePlayer. */
public final class AWFakePlayer {
    private static final String PLAYER_NAME = "AncientWarfareFakePlayer";
    private static final GameProfile PROFILE = new GameProfile(UUID.nameUUIDFromBytes(PLAYER_NAME.getBytes()), PLAYER_NAME);
    private static final Map<ServerLevel, ServerPlayer> FAKE_PLAYERS = new WeakHashMap<>();

    @Nullable
    public static Player get(Level world) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return null;
        }
        return FAKE_PLAYERS.computeIfAbsent(serverLevel,
                level -> new ServerPlayer(level.getServer(), level, PROFILE, ClientInformation.createDefault()));
    }

    public static void onWorldUnload(ServerLevel level) {
        FAKE_PLAYERS.remove(level);
    }

    private AWFakePlayer() {
    }
}
