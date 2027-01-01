package com.skd.warhost.npc.entity.vehicle;

import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.npc_command.NpcCommand;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class NpcSiegeEngineer extends NpcPlayerOwned implements IVehicleUser {
    @Nullable
    private VehicleBase vehicle = null;
    private ITarget target = TargetFactory.NONE;

    public NpcSiegeEngineer(EntityType<? extends NpcSiegeEngineer> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        goalSelector.addGoal(0, new com.skd.warhost.npc.ai.NpcAIDoor(this, true));
        goalSelector.addGoal(2, new com.skd.warhost.npc.ai.NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(3, new com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(4, new com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(5, new com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(6, new com.skd.warhost.npc.ai.vehicle.NpcAIDismountVehicle<>(this));
        goalSelector.addGoal(6, new com.skd.warhost.npc.ai.vehicle.NpcAIFindVehicle<>(this));
        goalSelector.addGoal(7, new com.skd.warhost.npc.ai.vehicle.NpcAIMountVehicle<>(this));
        goalSelector.addGoal(8, new com.skd.warhost.npc.ai.vehicle.NpcAIAimVehicle<>(this));
        goalSelector.addGoal(9, new com.skd.warhost.npc.ai.vehicle.NpcAIFireVehicle<>(this));

        goalSelector.addGoal(101, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new com.skd.warhost.npc.ai.NpcAIWander(this));
        goalSelector.addGoal(103, new com.skd.warhost.npc.ai.NpcAIWatchClosest(this, net.minecraft.world.entity.LivingEntity.class, 8.0F));

        targetSelector.addGoal(0, new com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedCommander(this));
        targetSelector.addGoal(1, new com.skd.warhost.npc.ai.owned.NpcAIOwnerHurtByTarget(this));
        targetSelector.addGoal(2, new com.skd.warhost.npc.ai.owned.NpcAIOwnerHurtTarget(this));
        targetSelector.addGoal(3, new com.skd.warhost.npc.ai.NpcAIHurt(this));
        targetSelector.addGoal(4, new com.skd.warhost.npc.ai.NpcAIAttackNearest(this, this::isHostileTowards));
    }

    @Override
    public Optional<ITarget> getVehicleTarget() {
        return target == TargetFactory.NONE ? Optional.empty() : Optional.of(target);
    }

    private void setTarget(BlockPos pos) {
        target = new BlockPosTarget(pos);
    }

    @Override
    public void resetTarget() {
        target = TargetFactory.NONE;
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
    public String getNpcSubType() {
        return "";
    }

    @Override
    public String getNpcType() {
        return "siege_engineer";
    }

    @Override
    public boolean canBeAttackedBy(Entity entity) {
        return true;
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
        return getFoodRemaining() > 0;
    }

    @Override
    public void handlePlayerCommand(NpcCommand.Command cmd) {
        if (cmd.type == NpcCommand.CommandType.ATTACK_AREA) {
            setTarget(cmd.pos);
        } else if (cmd.type == NpcCommand.CommandType.CLEAR_COMMAND) {
            resetTarget();
        } else {
            super.handlePlayerCommand(cmd);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount % 20 == 0 && target != TargetFactory.NONE && !target.exists(level())) {
            target = TargetFactory.NONE;
        }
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
