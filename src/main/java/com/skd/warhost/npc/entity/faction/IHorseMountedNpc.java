package com.skd.warhost.npc.entity.faction;

import net.minecraft.world.entity.LivingEntity;

public interface IHorseMountedNpc {
    boolean isHorseAlive();

    void setHorseKilled();

    LivingEntity instantiateMountedEntity();
}
