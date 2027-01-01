package com.skd.warhost.structure.gamedata;

import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public class TownMap extends SavedData {
    private static final String DATA_NAME = "AWTownMap";

    private Set<TownEntry> townEntries = new HashSet<>();

    public TownMap() {
    }

    private TownMap(CompoundTag tag) {
        readFromNBT(tag);
    }

    public static TownMap get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TownMap::new, (tag, provider) -> new TownMap(tag), null), DATA_NAME);
    }

    public void setGenerated(TownEntry townEntry) {
        townEntry.setTownMap(this);
        townEntries.add(townEntry);
        setDirty();
    }

    public boolean shouldPreventSpawnAtPos(ServerLevel world, BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        int minX = chunkPos.x * 16;
        int maxX = minX + 15;
        int minZ = chunkPos.z * 16;
        int maxZ = minZ + 15;
        StructureBB chunkZone = new StructureBB(new BlockPos(minX, world.getMinBuildHeight(), minZ),
                new BlockPos(maxX, world.getMaxBuildHeight() - 1, maxZ));
        for (TownEntry entry : townEntries) {
            if (entry.getBB().intersects(chunkZone) && entry.getBB().contains(pos)
                    && entry.shouldPreventNaturalHostileSpawns() && !entry.getConquered()) {
                return true;
            }
        }
        return false;
    }

    public float getClosestTown(int bx, int bz, float defaultVal) {
        float distance = defaultVal;
        for (TownEntry townEntry : townEntries) {
            StructureBB bb = townEntry.getBB();
            float d = (float) Math.sqrt(Math.pow(bx - bb.getCenterX(), 2) + Math.pow(bz - bb.getCenterZ(), 2));
            if (d < distance) {
                distance = d;
            }
        }
        return distance;
    }

    public boolean intersectsWithTown(StructureBB bb) {
        for (TownEntry townEntry : townEntries) {
            if (townEntry.getBB().intersects(bb)) {
                return true;
            }
        }
        return false;
    }

    private void readFromNBT(CompoundTag tag) {
        townEntries.clear();
        legacyDeserialization(tag);

        ListTag list = tag.getList("townEntries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            townEntries.add(TownEntry.deserializeNBT(list.getCompound(i)).setTownMap(this));
        }
    }

    private void legacyDeserialization(CompoundTag tag) {
        ListTag list = tag.getList("boundingBoxes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag bbTag = list.getCompound(i);
            BlockPos min = BlockPos.of(bbTag.getLong("min"));
            BlockPos max = BlockPos.of(bbTag.getLong("max"));
            townEntries.add(new TownEntry(new StructureBB(min, max), false).setTownMap(this));
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (TownEntry townEntry : townEntries) {
            list.add(townEntry.serializeNBT());
        }
        tag.put("townEntries", list);
        return tag;
    }
}
