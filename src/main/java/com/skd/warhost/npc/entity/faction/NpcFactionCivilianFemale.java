package com.skd.warhost.npc.entity.faction;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class NpcFactionCivilianFemale extends NpcFactionCivilian {
    public NpcFactionCivilianFemale(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionCivilianFemale(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    public String getNpcType() {
        return "civilian.female";
    }

    @Override
    public boolean isFemale() {
        return true;
    }
}
