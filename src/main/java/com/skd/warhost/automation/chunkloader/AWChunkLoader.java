package com.skd.warhost.automation.chunkloader;

import com.skd.warhost.automation.tile.TileChunkLoaderSimple;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/**
 * 1.12 AWChunkLoader. Forge tickets are replaced by a NeoForge TicketController; the block
 * position is the ticket owner so persisted chunks are automatically attributed to the loader.
 */
public final class AWChunkLoader {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("warhost", "chunk_loader");

    public static final TicketController CONTROLLER = new TicketController(ID, (level, helper) -> {
        for (BlockPos pos : helper.getBlockTickets().keySet()) {
            if (!(level.getBlockEntity(pos) instanceof TileChunkLoaderSimple)) {
                helper.removeAllTickets(pos);
            }
        }
    });

    public static void forceChunk(ServerLevel level, BlockPos owner, ChunkPos chunkPos, boolean add) {
        CONTROLLER.forceChunk(level, owner, chunkPos.x, chunkPos.z, add, false);
    }

    private AWChunkLoader() {
    }
}
