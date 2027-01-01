package com.skd.warhost.structure.event;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.network.PacketStructureEntry;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.level.ChunkWatchEvent;

/** Sends the structure entry of a chunk to players that start watching it (1.12 EventHandler). */
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EventHandler {
    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        ServerLevel level = event.getLevel();
        int chunkX = event.getChunk().getPos().x;
        int chunkZ = event.getChunk().getPos().z;
        StructureMap.get(level).getStructureAt(level, chunkX, chunkZ).ifPresent(entry ->
                NetworkHandler.sendToPlayer(event.getPlayer(), new PacketStructureEntry(
                        StructureMap.getDimensionId(level), chunkX, chunkZ, entry)));
    }

    private EventHandler() {
    }
}
