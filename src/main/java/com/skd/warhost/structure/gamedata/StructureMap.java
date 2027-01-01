//TODO world capability

package com.skd.warhost.structure.gamedata;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class StructureMap extends SavedData {
    private static final String DATA_NAME = "AWStructureMap";

    private final StructureDimensionMap map;

    public StructureMap() {
        map = new StructureDimensionMap();
    }

    private StructureMap(CompoundTag tag) {
        this();
        readFromNBT(tag);
    }

    public static StructureMap get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(() -> new StructureMap(), (tag, provider) -> new StructureMap(tag), null), DATA_NAME);
    }

    public void readFromNBT(CompoundTag nbttagcompound) {
        CompoundTag mapTag = nbttagcompound.getCompound("map");
        map.readFromNBT(this, mapTag);
    }

    public CompoundTag writeToNBT(CompoundTag nbttagcompound) {
        CompoundTag mapTag = new CompoundTag();
        map.writeToNBT(mapTag);
        nbttagcompound.put("map", mapTag);
        return nbttagcompound;
    }

    public Collection<StructureEntry> getEntriesNear(ServerLevel world, int worldX, int worldZ, int chunkRadius, boolean expandBySize, Collection<StructureEntry> list) {
        int cx = worldX >> 4;
        int cz = worldZ >> 4;
        return map.getEntriesNear(getDimensionId(world), cx, cz, chunkRadius, expandBySize, list);
    }

    public Optional<StructureEntry> getStructureAt(ServerLevel world, BlockPos pos) {
        for (StructureEntry structure : getEntriesNear(world, pos.getX(), pos.getZ(), 1, true, new ArrayList<>())) {
            if (structure.getBB().contains(pos)) {
                return Optional.of(structure);
            }
        }
        return Optional.empty();
    }

    public Optional<StructureEntry> getStructureAt(ServerLevel world, int chunkX, int chunkZ) {
        return map.getEntryAt(getDimensionId(world), chunkX, chunkZ);
    }

    public void setGeneratedAt(ServerLevel world, int worldX, int worldZ, StructureEntry entry, boolean unique) {
        entry.setStructureMap(this);
        int cx = worldX >> 4;
        int cz = worldZ >> 4;
        int dimension = getDimensionId(world);
        setGeneratedAt(dimension, cx, cz, entry, unique);
    }

    public void setGeneratedAt(int dimension, int cx, int cz, StructureEntry entry, boolean unique) {
        entry.setStructureMap(this);
        map.setGeneratedAt(dimension, cx, cz, entry, unique);
        setDirty();
    }

    public boolean isGeneratedUnique(String name) {
        return this.map.generatedUniques.contains(name);
    }

    public static int getDimensionId(ServerLevel level) {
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

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return writeToNBT(tag);
    }

    private static class StructureDimensionMap {
        private final HashMap<Integer, StructureWorldMap> mapsByDimension = new HashMap<>();
        private final Set<String> generatedUniques = new HashSet<>();

        private Collection<StructureEntry> getEntriesNear(int dimension, int chunkX, int chunkZ, int chunkRadius, boolean expandBySize, Collection<StructureEntry> list) {
            if (mapsByDimension.containsKey(dimension)) {
                return mapsByDimension.get(dimension).getEntriesNear(chunkX, chunkZ, chunkRadius, expandBySize, list);
            }
            return Collections.emptyList();
        }

        private Optional<StructureEntry> getEntryAt(int dimension, int chunkX, int chunkZ) {
            if (!mapsByDimension.containsKey(dimension)) {
                return Optional.empty();
            }
            return mapsByDimension.get(dimension).getEntryAt(chunkX, chunkZ);
        }

        private void setGeneratedAt(int dimension, int chunkX, int chunkZ, StructureEntry entry, boolean unique) {
            if (!this.mapsByDimension.containsKey(dimension)) {
                this.mapsByDimension.put(dimension, new StructureWorldMap());
            }
            this.mapsByDimension.get(dimension).setGeneratedAt(chunkX, chunkZ, entry);
            if (unique) {
                generatedUniques.add(entry.name);
            }
        }

        public void readFromNBT(StructureMap structureMap, CompoundTag nbttagcompound) {
            ListTag uniquesList = nbttagcompound.getList("uniques", Tag.TAG_STRING);
            ListTag dimensionList = nbttagcompound.getList("dimensions", Tag.TAG_COMPOUND);

            CompoundTag dimensionTag;
            int dim;
            for (int i = 0; i < dimensionList.size(); i++) {
                dimensionTag = dimensionList.getCompound(i);
                dim = dimensionTag.getInt("dim");
                if (!this.mapsByDimension.containsKey(dim)) {
                    this.mapsByDimension.put(dim, new StructureWorldMap());
                }
                this.mapsByDimension.get(dim).readFromNBT(structureMap, dimensionTag.getCompound("data"));
            }

            for (int i = 0; i < uniquesList.size(); i++) {
                generatedUniques.add(uniquesList.getString(i));
            }
        }

        public void writeToNBT(CompoundTag nbttagcompound) {
            ListTag dimensionsList = new ListTag();
            ListTag uniquesList = new ListTag();
            CompoundTag dimensionTag;
            CompoundTag dimensionData;
            for (Map.Entry<Integer, StructureWorldMap> dim : mapsByDimension.entrySet()) {
                dimensionTag = new CompoundTag();
                dimensionData = new CompoundTag();
                dimensionTag.putInt("dim", dim.getKey());
                dim.getValue().writeToNBT(dimensionData);
                dimensionTag.put("data", dimensionData);
                dimensionsList.add(dimensionTag);
            }

            for (String name : this.generatedUniques) {
                uniquesList.add(StringTag.valueOf(name));
            }
            nbttagcompound.put("dimensions", dimensionsList);
            nbttagcompound.put("uniques", uniquesList);
        }
    }//end structure dimension map

    private static class StructureWorldMap {

        private final HashMap<Integer, HashMap<Integer, StructureEntry>> worldMap = new HashMap<>();
        private int largestGeneratedX;
        private int largestGeneratedZ;

        public Collection<StructureEntry> getEntriesNear(int chunkX, int chunkZ, int chunkRadius, boolean expandBySize, Collection<StructureEntry> list) {
            StructureEntry entry;
            int crx = chunkRadius;
            int crz = chunkRadius;
            if (expandBySize) {
                crx += largestGeneratedX / 16;
                crz += largestGeneratedZ / 16;
            }
            for (int x = chunkX - crx; x <= chunkX + crx; x++) {
                if (worldMap.containsKey(x)) {
                    for (int z = chunkZ - crz; z <= chunkZ + crz; z++) {
                        entry = worldMap.get(x).get(z);
                        if (entry != null) {
                            list.add(entry);
                        }
                    }
                }
            }
            return list;
        }

        public void setGeneratedAt(int chunkX, int chunkZ, StructureEntry entry) {
            if (!this.worldMap.containsKey(chunkX)) {
                this.worldMap.put(chunkX, new HashMap<>());
            }
            this.worldMap.get(chunkX).put(chunkZ, entry);
            int x = entry.bb.getXSize();
            int z = entry.bb.getZSize();
            if (x > largestGeneratedX) {
                largestGeneratedX = x;
            }
            if (z > largestGeneratedZ) {
                largestGeneratedZ = z;
            }
        }

        public Optional<StructureEntry> getEntryAt(int chunkX, int chunkZ) {
            if (!worldMap.containsKey(chunkX)) {
                return Optional.empty();
            }
            return Optional.ofNullable(worldMap.get(chunkX).get(chunkZ));
        }

        public void readFromNBT(StructureMap structureMap, CompoundTag nbttagcompound) {
            ListTag entryList = nbttagcompound.getList("entries", Tag.TAG_COMPOUND);
            StructureEntry entry;
            CompoundTag entryTag;
            int x;
            int z;
            for (int i = 0; i < entryList.size(); i++) {
                entryTag = entryList.getCompound(i);
                x = entryTag.getInt("x");
                z = entryTag.getInt("z");
                entry = new StructureEntry();
                entry.setStructureMap(structureMap);
                entry.readFromNBT(entryTag);
                if (!this.worldMap.containsKey(x)) {
                    this.worldMap.put(x, new HashMap<>());
                }
                this.worldMap.get(x).put(z, entry);
            }
            this.largestGeneratedX = nbttagcompound.getInt("largestX");
            this.largestGeneratedZ = nbttagcompound.getInt("largestZ");
        }

        public void writeToNBT(CompoundTag nbttagcompound) {
            ListTag entryList = new ListTag();
            CompoundTag entryTag;
            for (Map.Entry<Integer, HashMap<Integer, StructureEntry>> x : worldMap.entrySet()) {
                for (Map.Entry<Integer, StructureEntry> z : x.getValue().entrySet()) {
                    entryTag = new CompoundTag();
                    entryTag.putInt("x", x.getKey());
                    entryTag.putInt("z", z.getKey());
                    z.getValue().writeToNBT(entryTag);
                    entryList.add(entryTag);
                }
            }
            nbttagcompound.putInt("largestX", largestGeneratedX);
            nbttagcompound.putInt("largestZ", largestGeneratedZ);
            nbttagcompound.put("entries", entryList);
        }
    }//end structure X Map
}
