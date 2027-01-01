package com.skd.warhost.npc.faction.entity;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class NpcFaction extends NpcBase {
    public NpcFaction(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }
}
