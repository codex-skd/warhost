package com.skd.warhost.core.chunk.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

import java.util.Comparator;
import java.util.Objects;

/**
 * Mirrors the small part of NeoForge's {@code TicketController} used by the mod.
 */
public final class TicketController {
    @FunctionalInterface
    public interface ValidationCallback {
        void validate(ServerLevel level, TicketHelper helper);
    }

    private final ResourceLocation id;
    private final ValidationCallback callback;
    private final TicketType<ChunkPos> ticketType;

    public TicketController(ResourceLocation id, ValidationCallback callback) {
        this.id = Objects.requireNonNull(id, "id");
        this.callback = Objects.requireNonNull(callback, "callback");
        Comparator<ChunkPos> comparator = Comparator.comparingLong(ChunkPos::toLong);
        this.ticketType = TicketType.create("warhost_" + id.getPath(), comparator);
    }

    public ResourceLocation getId() {
        return id;
    }

    public ValidationCallback getCallback() {
        return callback;
    }

    public TicketType<ChunkPos> getTicketType() {
        return ticketType;
    }

    public void forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        ChunkTickets.forceChunk(this, level, owner, new ChunkPos(chunkX, chunkZ), add, ticking);
    }
}
