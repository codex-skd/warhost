package com.skd.warhost.npc.gamedata;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;

public class FactionData extends SavedData {
    public static final String DATA_NAME = "AWFactionData";
    private static final String FACTION_INIT_TAG = "factionInit";
    private static final String FACTION_UPDATE_TAG = "factionUpdate";
    private static FactionData clientData;
    private static Level clientLevel;

    private HashMap<String, com.skd.warhost.npc.faction.PlayerFactionEntry> playerFactionEntries = new HashMap<>();

    public FactionData() {
    }

    public FactionData(CompoundTag tag) {
        read(tag);
    }

    public static FactionData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            if (clientData == null || clientLevel != level) {
                clientLevel = level;
                clientData = new FactionData();
            }
            return clientData;
        }
        return serverLevel.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(FactionData::new, (tag, provider) -> new FactionData(tag), null), DATA_NAME);
    }

    public void onPlayerLogin(Player player) {
        String name = player.getName().getString();
        if (!playerFactionEntries.containsKey(name)) {
            playerFactionEntries.put(name, new com.skd.warhost.npc.faction.PlayerFactionEntry(name));
            setDirty();
        }
        sendFactionEntry(player);
    }

    public com.skd.warhost.npc.faction.PlayerFactionEntry getEntryFor(String playerName) {
        return playerFactionEntries.computeIfAbsent(playerName,
                name -> new com.skd.warhost.npc.faction.PlayerFactionEntry(name));
    }

    public int getStandingFor(String playerName, String faction) {
        com.skd.warhost.npc.faction.PlayerFactionEntry entry = playerFactionEntries.get(playerName);
        return entry == null ? 0 : entry.getStandingFor(faction);
    }

    public void adjustStandingFor(Level level, String playerName, String faction, int adjustment) {
        com.skd.warhost.npc.faction.PlayerFactionEntry entry = playerFactionEntries.get(playerName);
        if (entry != null) {
            entry.adjustStandingFor(faction, adjustment);
            setDirty();
        }
        sendFactionUpdate(level, playerName, faction);
    }

    public void setStandingFor(String playerName, String faction, int setting) {
        com.skd.warhost.npc.faction.PlayerFactionEntry entry = playerFactionEntries.get(playerName);
        if (entry != null) {
            entry.setStandingFor(faction, setting);
            setDirty();
        }
    }

    public void handlePacketData(Player player, CompoundTag tag) {
        if (tag.contains(FACTION_UPDATE_TAG)) {
            CompoundTag updateTag = tag.getCompound(FACTION_UPDATE_TAG);
            setStandingFor(player.getName().getString(), updateTag.getString("faction"), updateTag.getInt("standing"));
        }
        if (tag.contains(FACTION_INIT_TAG)) {
            CompoundTag initTag = tag.getCompound(FACTION_INIT_TAG);
            com.skd.warhost.npc.faction.PlayerFactionEntry entry =
                    new com.skd.warhost.npc.faction.PlayerFactionEntry(initTag);
            playerFactionEntries.put(entry.playerName, entry);
        }
    }

    private void sendFactionEntry(Player player) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            return;
        }
        com.skd.warhost.npc.faction.PlayerFactionEntry entry = getEntryFor(player.getName().getString());
        CompoundTag tag = new CompoundTag();
        tag.put(FACTION_INIT_TAG, entry.writeToNBT(new CompoundTag()));
        com.skd.warhost.core.network.NetworkHandler.sendToPlayer(serverPlayer,
                new com.skd.warhost.npc.network.PacketFactionUpdate(tag));
    }

    private void sendFactionUpdate(Level level, String playerName, String factionName) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        for (Player player : serverLevel.players()) {
            if (player.getName().getString().equals(playerName)) {
                CompoundTag tag = new CompoundTag();
                CompoundTag updateTag = new CompoundTag();
                updateTag.putString("faction", factionName);
                updateTag.putInt("standing", getStandingFor(playerName, factionName));
                tag.put(FACTION_UPDATE_TAG, updateTag);
                com.skd.warhost.core.network.NetworkHandler.sendToPlayer(player,
                        new com.skd.warhost.npc.network.PacketFactionUpdate(tag));
            }
        }
    }

    private void read(CompoundTag tag) {
        ListTag entryList = tag.getList("entryList", Tag.TAG_COMPOUND);
        for (int i = 0; i < entryList.size(); i++) {
            CompoundTag entryTag = entryList.getCompound(i);
            com.skd.warhost.npc.faction.PlayerFactionEntry entry =
                    new com.skd.warhost.npc.faction.PlayerFactionEntry(entryTag);
            playerFactionEntries.put(entry.playerName, entry);
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entryList = new ListTag();
        for (com.skd.warhost.npc.faction.PlayerFactionEntry entry : playerFactionEntries.values()) {
            entryList.add(entry.writeToNBT(new CompoundTag()));
        }
        tag.put("entryList", entryList);
        return tag;
    }
}
