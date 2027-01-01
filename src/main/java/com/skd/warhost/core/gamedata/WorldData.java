package com.skd.warhost.core.gamedata;

import com.skd.warhost.core.util.NBTHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WorldData extends SavedData {
    public static final String DATA_NAME = "AWWorldData";

    private CompoundTag dataTag = new CompoundTag();
    private Set<UUID> playersGivenManual = new HashSet<>();

    public WorldData() {
    }

    public WorldData(CompoundTag tag) {
        read(tag);
    }

    public static WorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(WorldData::new, (tag, provider) -> new WorldData(tag), null), DATA_NAME);
    }

    public boolean get(String key) {
        return dataTag.getBoolean(key);
    }

    public void set(String name, boolean val) {
        dataTag.putBoolean(name, val);
        setDirty();
    }

    public void addPlayerThatWasGivenManual(Player player) {
        playersGivenManual.add(player.getUUID());
        setDirty();
    }

    public boolean wasPlayerGivenManual(Player player) {
        return playersGivenManual.contains(player.getUUID());
    }

    private void read(CompoundTag tag) {
        this.dataTag = tag.getCompound(DATA_NAME);
        this.playersGivenManual = NBTHelper.getUniqueIdSet(dataTag.get("playersGivenManual"));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        dataTag.put("playersGivenManual", NBTHelper.getNBTUniqueIdList(playersGivenManual));
        tag.put(DATA_NAME, this.dataTag);
        return tag;
    }
}
