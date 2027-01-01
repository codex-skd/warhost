package com.skd.warhost.npc.entity.faction;

import com.skd.warhost.npc.entity.vehicle.BlockPosTarget;
import com.skd.warhost.npc.entity.vehicle.EntityTarget;
import com.skd.warhost.npc.entity.vehicle.ITarget;
import com.skd.warhost.npc.entity.vehicle.IVehicleUser;
import com.skd.warhost.npc.entity.vehicle.TargetFactory;
import com.skd.warhost.npc.ai.NpcAIAttackNearest;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.faction.NpcAIFactionHurt;
import com.skd.warhost.npc.ai.vehicle.NpcAIAimVehicle;
import com.skd.warhost.npc.ai.vehicle.NpcAIFindVehicle;
import com.skd.warhost.npc.ai.vehicle.NpcAIFireVehicle;
import com.skd.warhost.npc.ai.vehicle.NpcAIMountVehicle;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class NpcFactionSiegeEngineer extends NpcFaction implements IVehicleUser {
    @Nullable
    private VehicleBase vehicle = null;
    private ITarget target = TargetFactory.NONE;

    public NpcFactionSiegeEngineer(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFactionSiegeEngineer(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level, factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(1, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIMoveHome(this, 50F, 5F, 30F, 5F));
        goalSelector.addGoal(3, new NpcAIFindVehicle<>(this));
        goalSelector.addGoal(4, new NpcAIMountVehicle<>(this));
        goalSelector.addGoal(5, new NpcAIAimVehicle<>(this));
        goalSelector.addGoal(6, new NpcAIFireVehicle<>(this));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(1, new NpcAIFactionHurt(this, this::isHostileTowards));
        targetSelector.addGoal(2, new NpcAIAttackNearest(this, this::isHostileTowards));
    }

    @Override
    public String getNpcType() {
        return "siege_engineer";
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
    public void setTarget(@Nullable LivingEntity entity) {
        super.setTarget(entity);
        if (entity != null) {
            target = new EntityTarget(entity);
        } else {
            resetTarget();
        }
    }

    @Override
    public void resetTarget() {
        target = TargetFactory.NONE;
    }

    @Override
    public Optional<VehicleBase> getVehicleEntity() {
        if (vehicle == null || vehicle.isRemoved()) {
            return Optional.empty();
        }
        return Optional.of(vehicle);
    }

    @Override
    public void setVehicle(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    @Override
    public void resetVehicle() {
        vehicle = null;
    }

    @Override
    public boolean isRidingVehicle() {
        return getVehicleEntity().isPresent() && isPassenger();
    }

    @Override
    public boolean canContinueRidingVehicle() {
        return true;
    }

    @Override
    public Optional<ITarget> getVehicleTarget() {
        return target == TargetFactory.NONE ? Optional.empty() : Optional.of(target);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        TargetFactory.serializeNBT(target, tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        target = TargetFactory.deserializeFromNBT(tag);
    }
}
