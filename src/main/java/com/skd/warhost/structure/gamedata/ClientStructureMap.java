package com.skd.warhost.structure.gamedata;

import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Client-side mirror of the structure map entries received through PacketStructureEntry. */
public final class ClientStructureMap {
    public static final ClientStructureMap INSTANCE = new ClientStructureMap();

    private final Map<Integer, Map<Long, StructureEntry>> entries = new HashMap<>();

    private ClientStructureMap() {
    }

    public static int getDimensionId(Level level) {
        if (level.dimension().equals(Level.OVERWORLD)) {
            return 0;
        }
        if (level.dimension().equals(Level.NETHER)) {
            return -1;
        }
        if (level.dimension().equals(Level.END)) {
            return 1;
        }
        return level.dimension().location().toString().hashCode();
    }

    public void setGeneratedAt(int dimension, int cx, int cz, StructureEntry entry) {
        entries.computeIfAbsent(dimension, d -> new HashMap<>()).put(chunkKey(cx, cz), entry);
    }

    public Collection<StructureEntry> getEntriesNear(Level level, int worldX, int worldZ, int chunkRadius) {
        Map<Long, StructureEntry> byChunk = entries.get(getDimensionId(level));
        if (byChunk == null) {
            return java.util.Collections.emptyList();
        }
        int cx = worldX >> 4;
        int cz = worldZ >> 4;
        Collection<StructureEntry> result = new ArrayList<>();
        for (int x = cx - chunkRadius; x <= cx + chunkRadius; x++) {
            for (int z = cz - chunkRadius; z <= cz + chunkRadius; z++) {
                StructureEntry entry = byChunk.get(chunkKey(x, z));
                if (entry != null) {
                    result.add(entry);
                }
            }
        }
        return result;
    }

    public void clear() {
        entries.clear();
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
