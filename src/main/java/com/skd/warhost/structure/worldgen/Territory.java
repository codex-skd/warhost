package com.skd.warhost.structure.worldgen;

import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.registry.TerritorySettingRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Territory {
    private String territoryId;
    private String territoryName;
    private int totalClusterValue = 0;
    private Set<Long> chunkPositions = new HashSet<>();
    private BlockPos territoryCenter = BlockPos.ZERO;
    private Set<BlockPos> chunkCenters = new HashSet<>();

    Territory() {
    }

    Territory(String territoryId, String territoryName) {
        this.territoryId = territoryId;
        this.territoryName = territoryName;
    }

    String getTerritoryId() {
        return territoryId;
    }

    public void addClusterValue(int value) {
        totalClusterValue += value;
    }

    void addChunk(long chunkPos) {
        chunkPositions.add(chunkPos);
        chunkCenters.add(getChunkCenter(chunkPos));
        territoryCenter = TerritoryManager.getTerritoryCenter(chunkCenters);
    }

    private BlockPos getChunkCenter(long chunkPos) {
        return TerritoryManager.getChunkCenterPos((int) (chunkPos & 4294967295L), (int) (chunkPos >> 32 & 4294967295L));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Territory territory = (Territory) o;
        return territoryId.equals(territory.territoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(territoryId);
    }

    public String getTerritoryName() {
        return territoryName;
    }

    public CompoundTag serializeNBT() {
        CompoundTag ret = new CompoundTag();
        ret.putString("territoryId", territoryId);
        ret.putString("territoryName", territoryName);
        ret.putInt("totalClusterValue", totalClusterValue);
        ListTag positions = new ListTag();
        chunkPositions.forEach(pos -> positions.add(LongTag.valueOf(pos)));
        ret.put("chunkPositions", positions);
        return ret;
    }

    public void deserializeNBT(CompoundTag nbt) {
        territoryId = nbt.getString("territoryId");
        territoryName = nbt.getString("territoryName");
        totalClusterValue = nbt.getInt("totalClusterValue");
        chunkPositions = new HashSet<>();
        ListTag positions = nbt.getList("chunkPositions", Tag.TAG_LONG);
        for (int i = 0; i < positions.size(); i++) {
            chunkPositions.add(((LongTag) positions.get(i)).getAsLong());
        }
        chunkCenters.clear();
        chunkPositions.forEach(cp -> chunkCenters.add(getChunkCenter(cp)));
        territoryCenter = TerritoryManager.getTerritoryCenter(chunkCenters);
    }

    Set<Long> getChunkPositions() {
        return chunkPositions;
    }

    public BlockPos getTerritoryCenter() {
        return territoryCenter;
    }

    public int getRemainingClusterValue() {
        return (int) (TerritorySettingRegistry.getTerritorySettings(territoryName).getPerChunkClusterValueMultiplier()
                * AWStructureStatics.chunkClusterValue() * chunkPositions.size()) - totalClusterValue;
    }
}
