package com.skd.warhost.core.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** NeoForge replacement for the 1.12 AWFakePlayer. */
public final class AWFakePlayer {
    private static final String PLAYER_NAME = "AncientWarfareFakePlayer";
    private static final GameProfile PROFILE = new GameProfile(UUID.nameUUIDFromBytes(PLAYER_NAME.getBytes()), PLAYER_NAME);

    @Nullable
    public static Player get(Level world) {
        return world instanceof ServerLevel serverLevel ? FakePlayerFactory.get(serverLevel, PROFILE) : null;
    }

    public static void onWorldUnload(ServerLevel level) {
        FakePlayerFactory.unloadLevel(level);
    }

    private AWFakePlayer() {
    }
}
