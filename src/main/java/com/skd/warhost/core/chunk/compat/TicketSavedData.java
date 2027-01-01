package com.skd.warhost.core.chunk.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

final class TicketSavedData extends SavedData {
    private final Map<BlockPos, Map<ChunkPos, Boolean>> owners = new LinkedHashMap<>();
    private final Map<ChunkPos, Integer> refCounts = new HashMap<>();
    private final Map<ChunkPos, Boolean> appliedTicking = new HashMap<>();
    private boolean applied;

    Map<BlockPos, Set<ChunkPos>> getBlockTicketsView() {
        Map<BlockPos, Set<ChunkPos>> view = new LinkedHashMap<>();
        for (Map.Entry<BlockPos, Map<ChunkPos, Boolean>> entry : owners.entrySet()) {
            view.put(entry.getKey(), new LinkedHashSet<>(entry.getValue().keySet()));
        }
        return view;
    }

    void removeOwner(BlockPos owner) {
        if (owners.remove(owner) != null) {
            rebuildDerived();
            setDirty();
        }
    }

    void addTicket(TicketType<ChunkPos> type, ServerLevel level, BlockPos owner, ChunkPos pos, boolean ticking) {
        Map<ChunkPos, Boolean> ownerTickets = owners.computeIfAbsent(owner, key -> new LinkedHashMap<>());
        if (ownerTickets.containsKey(pos)) {
            return;
        }
        ownerTickets.put(pos, ticking);
        int count = refCounts.getOrDefault(pos, 0) + 1;
        refCounts.put(pos, count);
        if (count == 1) {
            appliedTicking.put(pos, ticking);
            int distance = ticking ? 2 : 1;
            level.getChunkSource().addRegionTicket(type, pos, distance, pos);
        }
        setDirty();
    }

    void removeTicket(TicketType<ChunkPos> type, ServerLevel level, BlockPos owner, ChunkPos pos) {
        Map<ChunkPos, Boolean> ownerTickets = owners.get(owner);
        if (ownerTickets == null || !ownerTickets.containsKey(pos)) {
            return;
        }
        ownerTickets.remove(pos);
        if (ownerTickets.isEmpty()) {
            owners.remove(owner);
        }
        int count = refCounts.getOrDefault(pos, 1) - 1;
        if (count <= 0) {
            refCounts.remove(pos);
            Boolean wasTicking = appliedTicking.remove(pos);
            int distance = Boolean.TRUE.equals(wasTicking) ? 2 : 1;
            level.getChunkSource().removeRegionTicket(type, pos, distance, pos);
        } else {
            refCounts.put(pos, count);
        }
        setDirty();
    }

    void applyAll(ServerLevel level, TicketType<ChunkPos> type) {
        if (applied) {
            return;
        }
        rebuildDerived();
        for (Map.Entry<ChunkPos, Boolean> entry : appliedTicking.entrySet()) {
            int distance = Boolean.TRUE.equals(entry.getValue()) ? 2 : 1;
            level.getChunkSource().addRegionTicket(type, entry.getKey(), distance, entry.getKey());
        }
        applied = true;
    }

    private void rebuildDerived() {
        refCounts.clear();
        appliedTicking.clear();
        for (Map<ChunkPos, Boolean> ownerTickets : owners.values()) {
            for (Map.Entry<ChunkPos, Boolean> entry : ownerTickets.entrySet()) {
                ChunkPos pos = entry.getKey();
                int count = refCounts.getOrDefault(pos, 0) + 1;
                refCounts.put(pos, count);
                if (count == 1) {
                    appliedTicking.put(pos, entry.getValue());
                } else if (Boolean.TRUE.equals(entry.getValue())) {
                    appliedTicking.put(pos, true);
                }
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag ownersTag = new CompoundTag();
        for (Map.Entry<BlockPos, Map<ChunkPos, Boolean>> ownerEntry : owners.entrySet()) {
            CompoundTag ownerTag = new CompoundTag();
            ListTag chunks = new ListTag();
            ListTag ticking = new ListTag();
            for (Map.Entry<ChunkPos, Boolean> ticketEntry : ownerEntry.getValue().entrySet()) {
                long packed = ticketEntry.getKey().toLong();
                chunks.add(LongTag.valueOf(packed));
                if (Boolean.TRUE.equals(ticketEntry.getValue())) {
                    ticking.add(LongTag.valueOf(packed));
                }
            }
            ownerTag.put("chunks", chunks);
            ownerTag.put("ticking", ticking);
            ownersTag.put(Long.toString(ownerEntry.getKey().asLong()), ownerTag);
        }
        tag.put("owners", ownersTag);
        return tag;
    }

    static TicketSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        TicketSavedData data = new TicketSavedData();
        CompoundTag ownersTag = tag.getCompound("owners");
        for (String ownerKey : ownersTag.getAllKeys()) {
            BlockPos owner;
            try {
                owner = BlockPos.of(Long.parseLong(ownerKey));
            } catch (NumberFormatException e) {
                continue;
            }
            CompoundTag ownerTag = ownersTag.getCompound(ownerKey);
            ListTag chunks = ownerTag.getList("chunks", Tag.TAG_LONG);
            ListTag ticking = ownerTag.getList("ticking", Tag.TAG_LONG);
            Set<Long> tickingChunks = new HashSet<>();
            for (int i = 0; i < ticking.size(); i++) {
                tickingChunks.add(((LongTag) ticking.get(i)).getAsLong());
            }
            Map<ChunkPos, Boolean> ownerTickets = new LinkedHashMap<>();
            for (int i = 0; i < chunks.size(); i++) {
                long packed = ((LongTag) chunks.get(i)).getAsLong();
                ownerTickets.put(new ChunkPos(packed), tickingChunks.contains(packed));
            }
            if (!ownerTickets.isEmpty()) {
                data.owners.put(owner, ownerTickets);
            }
        }
        return data;
    }
}
