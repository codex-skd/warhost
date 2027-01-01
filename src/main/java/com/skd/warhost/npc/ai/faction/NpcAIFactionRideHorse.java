package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.ai.NpcAIRideHorse;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.IHorseMountedNpc;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public class NpcAIFactionRideHorse<T extends NpcBase & IHorseMountedNpc> extends NpcAIRideHorse<T> {
    public NpcAIFactionRideHorse(T npc) {
        super(npc, 1.5);
    }

    @Override
    protected boolean shouldRideHorse() {
        return npc.isHorseAlive() && (npc.getVehicle() == null || horse != npc.getVehicle());
    }

    @Override
    public void start() {
        if (horse == null && npc.isHorseAlive()) {
            if (npc.getVehicle() instanceof Mob mounted) {
                horse = mounted;
            } else {
                spawnHorse();
            }
        } else if (horse != null && horse.isRemoved()) {
            npc.setHorseKilled();
            horse = null;
        }
    }

    private void spawnHorse() {
        LivingEntity mountedEntity = npc.instantiateMountedEntity();
        if (!(mountedEntity instanceof Mob spawnedHorse)) {
            return;
        }
        spawnedHorse.moveTo(npc.getX(), npc.getY(), npc.getZ(), npc.getYRot(), npc.getXRot());
        if (npc.level() instanceof ServerLevel serverLevel) {
            spawnedHorse.finalizeSpawn(serverLevel, npc.level().getCurrentDifficultyAt(spawnedHorse.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
        }
        if (spawnedHorse instanceof AbstractHorse abstractHorse) {
            abstractHorse.setAge(0);
            abstractHorse.setTamed(true);
        }

        this.horse = spawnedHorse;
        npc.level().addFreshEntity(spawnedHorse);
        npc.startRiding(spawnedHorse);
        onMountHorse();
    }
}
