package com.skd.warhost.npc.entity;

import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.registry.FactionNpcDefault;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.registry.OwnedNpcDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;

public class NpcLevelingStats {
    private final HashMap<String, ExperienceEntry> experienceMap = new HashMap<>();
    private int xp;
    private int level;
    private final NpcBase npc;

    public NpcLevelingStats(NpcBase npc) {
        this.npc = npc;
    }

    public int getExperience() {
        ExperienceEntry entry = experienceMap.get(npc.getNpcFullType());
        return entry == null ? 0 : entry.xp;
    }

    public int getLevel() {
        ExperienceEntry entry = experienceMap.get(npc.getNpcFullType());
        return entry == null ? 0 : entry.level;
    }

    public int getBaseExperience() {
        return xp;
    }

    public int getBaseLevel() {
        return level;
    }

    public void addExperience(int xpGained) {
        if (npc.level().isClientSide()) {
            return;
        }
        String type = npc.getNpcFullType();
        ExperienceEntry entry = experienceMap.computeIfAbsent(type, key -> new ExperienceEntry());
        entry.xp += xpGained;
        int maxLevel = npc instanceof NpcCombat ? AWNPCStatics.maxNpcCombatLevel : AWNPCStatics.maxNpcWorkerLevel;
        while (entry.level < maxLevel && entry.xp >= getXPToLevel(entry.level + 1)) {
            entry.xp -= getXPToLevel(entry.level + 1);
            entry.level++;
            onSubLevelGained();
        }
        this.xp += xpGained;
        while (level < maxLevel && this.xp >= getXPToLevel(level)) {
            this.xp -= getXPToLevel(level);
            onBaseLevelGained(level + 1);
        }
    }

    private void onBaseLevelGained(int newLevel) {
        level = newLevel;
        int maxLevel = npc instanceof NpcCombat ? AWNPCStatics.maxNpcCombatLevel : AWNPCStatics.maxNpcWorkerLevel;
        if (newLevel <= maxLevel) {
            if (npc.getMaxHealthOverride() <= 0) {
                double health;
                if (npc instanceof NpcFaction faction) {
                    FactionNpcDefault def = NpcDefaultsRegistry.getFactionNpcDefault(faction);
                    health = (def == null ? 0 : def.getBaseHealth()) + newLevel;
                } else if (npc instanceof NpcPlayerOwned owned) {
                    OwnedNpcDefault def = NpcDefaultsRegistry.getOwnedNpcDefault(owned);
                    health = (def == null ? 0 : def.getBaseHealth()) + newLevel;
                } else {
                    health = npc.getMaxHealth();
                }
                if (npc.getAttribute(Attributes.MAX_HEALTH) != null) {
                    npc.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
                }
            }
            npc.updateDamageFromLevel();
        }
    }

    private void onSubLevelGained() {
        npc.updateDamageFromLevel();
    }

    private int getXPToLevel(int level) {
        return (level + 3) * (level + 3);
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("xp", xp);
        tag.putInt("level", level);
        ListTag entryList = new ListTag();
        for (String key : this.experienceMap.keySet()) {
            CompoundTag xpTag = new CompoundTag();
            xpTag.putString("type", key);
            xpTag.putInt("xp", experienceMap.get(key).xp);
            xpTag.putInt("level", experienceMap.get(key).level);
            entryList.add(xpTag);
        }
        tag.put("entryList", entryList);
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        experienceMap.clear();
        xp = tag.getInt("xp");
        level = tag.getInt("level");
        ListTag entryList = tag.getList("entryList", Tag.TAG_COMPOUND);
        for (int i = 0; i < entryList.size(); i++) {
            CompoundTag xpTag = entryList.getCompound(i);
            ExperienceEntry entry = new ExperienceEntry();
            entry.xp = xpTag.getInt("xp");
            entry.level = xpTag.getInt("level");
            experienceMap.put(xpTag.getString("type"), entry);
        }
    }

    private static class ExperienceEntry {
        int xp;
        int level;
    }
}
