package com.skd.warhost.structure.event;

import com.skd.warhost.core.event.compat.WarhostServerEvents;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.network.PacketStructureEntry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

/** Sends the structure entry of a chunk to players that start watching it (1.12 EventHandler). */
public final class EventHandler {
    public static void registerEvents() {
        WarhostServerEvents.CHUNK_WATCH.register(EventHandler::onChunkWatch);
    }

    public static void onChunkWatch(ServerPlayer player, LevelChunk chunk, ServerLevel level) {
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;
        StructureMap.get(level).getStructureAt(level, chunkX, chunkZ).ifPresent(entry ->
                NetworkHandler.sendToPlayer(player, new PacketStructureEntry(
                        StructureMap.getDimensionId(level), chunkX, chunkZ, entry)));
    }

    private EventHandler() {
    }
}
