package com.skd.warhost.npc.entity.faction;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class NpcFactionSoldierElite extends NpcFactionSoldier {
    public NpcFactionSoldierElite(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionSoldierElite(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    public String getNpcType() {
        return super.getNpcType() + ".elite";
    }
}
