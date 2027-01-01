package com.skd.warhost.core.platform.compat;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Platform helpers mirroring the NeoForge call sites on purpose:
 * {@code ModList.get().isLoaded}, {@code FMLPaths.CONFIGDIR.get()} and
 * {@code ModList.get().getModFileById(id).getFile().findResource(path)}.
 */
public final class Platform {
    @Nullable
    private static volatile MinecraftServer currentServer;

    private Platform() {
    }

    public static void trackServer() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
    }

    @Nullable
    public static MinecraftServer currentServer() {
        return currentServer;
    }

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static Path findModResource(String modId, String relativePath) {
        Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(modId);
        if (container.isEmpty()) {
            return null;
        }
        Optional<Path> path = container.get().findPath(relativePath);
        if (path.isEmpty() || !Files.exists(path.get())) {
            return null;
        }
        return path.get();
    }
}
