package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.entity.faction.attributes.AdditionalAttributes;
import com.skd.warhost.npc.ai.faction.NpcAIFactionRideHorse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.Level;

import java.util.Optional;

public abstract class NpcFactionMounted extends NpcFaction implements IHorseMountedNpc {
    private boolean horseLives = true;
    private NpcAIFactionRideHorse<NpcFactionMounted> horseAI;

    protected NpcFactionMounted(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    protected NpcFactionMounted(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    public boolean isHorseAlive() {
        return horseLives;
    }

    @Override
    public void setHorseKilled() {
        horseLives = false;
    }

    @Override
    protected void addAI() {
        super.addAI();
        horseAI = new NpcAIFactionRideHorse<>(this);
        goalSelector.addGoal(0, horseAI);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        boolean result = super.removeWhenFarAway(distanceToClosestPlayer);
        if (isDeadOrDying() && getVehicle() instanceof Horse) {
            getVehicle().discard();
            stopRiding();
        }
        return result;
    }

    @Override
    protected void onRepack() {
        if (getVehicle() instanceof Horse) {
            getVehicle().discard();
            stopRiding();
        }
    }

    @Override
    public boolean worksInRain() {
        return true;
    }

    @Override
    public boolean isPassive() {
        return false;
    }

    @Override
    public boolean shouldSleep() {
        return false;
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // NBT without the key (e.g. /summon with partial NBT) must keep the default: the horse is alive
        horseLives = !tag.contains("horseLives") || tag.getBoolean("horseLives");
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("horseLives", horseLives);
    }

    @Override
    public LivingEntity instantiateMountedEntity() {
        Optional<Class> configuredClass = getAdditionalAttributeValue(AdditionalAttributes.HORSE_ENTITY);
        if (configuredClass.isPresent()) {
            for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
                if (entityType.getBaseClass().equals(configuredClass.get())) {
                    Entity entity = entityType.create(level());
                    if (entity instanceof LivingEntity living) {
                        return living;
                    }
                }
            }
        }
        Horse horse = EntityType.HORSE.create(level());
        if (horse == null) {
            throw new IllegalStateException("Unable to create horse entity");
        }
        return horse;
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (horseAI != null) {
            horseAI.onKilled();
        }
        setHorseKilled();
        super.die(source);
    }

    public boolean canContinueRidingHorse() {
        return getAttribute(Attributes.MAX_HEALTH) != null;
    }
}
