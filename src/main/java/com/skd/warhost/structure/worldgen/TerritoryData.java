package com.skd.warhost.structure.worldgen;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TerritoryData extends SavedData implements ITerritoryData {
    private static final String DATA_NAME = "AWTerritoryData";

    private Map<String, Territory> territories = new HashMap<>();
    private Map<Long, Territory> chunkOwnership = new HashMap<>();
    private Map<String, Integer> territoryIds = new HashMap<>();

    public TerritoryData() {
    }

    private TerritoryData(CompoundTag tag) {
        deserializeNBT(tag);
    }

    public static TerritoryData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(() -> new TerritoryData(), (tag, provider) -> new TerritoryData(tag), null), DATA_NAME);
    }

    @Override
    public int getNextTerritoryId(String territoryName) {
        int id = territoryIds.getOrDefault(territoryName, 0);
        territoryIds.put(territoryName, ++id);
        setDirty();
        return id;
    }

    @Override
    public Optional<Territory> getTerritory(long chunkPosValue) {
        return Optional.ofNullable(chunkOwnership.get(chunkPosValue));
    }

    @Override
    public boolean isOwned(long chunkPos) {
        return chunkOwnership.containsKey(chunkPos);
    }

    @Override
    public void setOwned(long chunkPos, String territoryId, String territoryName) {
        Territory territory = territories.getOrDefault(territoryId, new Territory(territoryId, territoryName));
        territory.addChunk(chunkPos);
        territories.put(territoryId, territory);
        chunkOwnership.put(chunkPos, territory);
        setDirty();
    }

    @Override
    public boolean isDifferentTerritory(String territoryId, int x, int z) {
        long chunkPosValue = ChunkPos.asLong(x, z);
        return !chunkOwnership.containsKey(chunkPosValue) || !chunkOwnership.get(chunkPosValue).getTerritoryId().equals(territoryId);
    }

    public CompoundTag serializeNBT() {
        CompoundTag ret = new CompoundTag();
        ListTag territoryList = new ListTag();
        territories.values().forEach(territory -> territoryList.add(territory.serializeNBT()));
        ret.put("territories", territoryList);

        ListTag idList = new ListTag();
        for (Map.Entry<String, Integer> entry : territoryIds.entrySet()) {
            CompoundTag idTag = new CompoundTag();
            idTag.putString("territoryName", entry.getKey());
            idTag.putInt("id", entry.getValue());
            idList.add(idTag);
        }
        ret.put("territoryIds", idList);
        return ret;
    }

    public void deserializeNBT(CompoundTag nbt) {
        territories.clear();
        territoryIds.clear();
        chunkOwnership.clear();

        ListTag territoryList = nbt.getList("territories", Tag.TAG_COMPOUND);
        for (int i = 0; i < territoryList.size(); i++) {
            Territory territory = new Territory();
            territory.deserializeNBT(territoryList.getCompound(i));
            territories.put(territory.getTerritoryId(), territory);
            for (long chunkPos : territory.getChunkPositions()) {
                chunkOwnership.put(chunkPos, territory);
            }
        }

        ListTag idList = nbt.getList("territoryIds", Tag.TAG_COMPOUND);
        for (int i = 0; i < idList.size(); i++) {
            CompoundTag idTag = idList.getCompound(i);
            territoryIds.put(idTag.getString("territoryName"), idTag.getInt("id"));
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return serializeNBT();
    }
}
