package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class NpcAIRideHorse<T extends NpcBase> extends NpcAI<T> {
    private static final ResourceLocation FOLLOW_RANGE_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath("warhost", "modifier.npc_horse_path_extension");
    private static final ResourceLocation MOVE_SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath("warhost", "modifier.npc_ride_speed");
    private static final AttributeModifier FOLLOW_RANGE_MODIFIER =
            new AttributeModifier(FOLLOW_RANGE_MODIFIER_ID, 24.d, AttributeModifier.Operation.ADD_VALUE);
    private final AttributeModifier moveSpeedModifier;

    protected Mob horse;
    private final List<HorseGoal> horseAI = new ArrayList<>();

    public NpcAIRideHorse(T npc, double speedFactor) {
        super(npc);
        moveSpeedModifier = new AttributeModifier(MOVE_SPEED_MODIFIER_ID, speedFactor, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public boolean canUse() {
        return super.canUse() && shouldRideHorse();
    }

    protected boolean shouldRideHorse() {
        return horse == null && npc.getVehicle() instanceof AbstractHorse;
    }

    @Override
    public void start() {
        horse = (Mob) npc.getVehicle();
        onMountHorse();
    }

    protected void onMountHorse() {
        removeHorseAI();
        if (horse instanceof AbstractHorse h) {
            if (!h.isSaddled()) {
                h.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
            }
            h.setEating(false);
        }
        applyModifiers();
    }

    public void onKilled() {
        if (horse != null) {
            onDismountHorse();
            horse = null;
        }
    }

    protected void onDismountHorse() {
        addHorseAI();
        if (horse instanceof AbstractHorse) {
            removeModifiers();
        }
    }

    private void applyModifiers() {
        if (horse instanceof AbstractHorse) {
            removeModifiers();
            AttributeInstance movementSpeed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movementSpeed != null) {
                movementSpeed.addTransientModifier(moveSpeedModifier);
            }
            AttributeInstance followRange = horse.getAttribute(Attributes.FOLLOW_RANGE);
            if (followRange != null) {
                followRange.addTransientModifier(FOLLOW_RANGE_MODIFIER);
            }
        }
    }

    private void removeModifiers() {
        AttributeInstance movementSpeed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            movementSpeed.removeModifier(MOVE_SPEED_MODIFIER_ID);
        }
        AttributeInstance followRange = horse.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.removeModifier(FOLLOW_RANGE_MODIFIER_ID);
        }
    }

    private void removeHorseAI() {
        horseAI.clear();
        for (WrappedGoal wrappedGoal : new ArrayList<>(horse.goalSelector.getAvailableGoals())) {
            horseAI.add(new HorseGoal(wrappedGoal.getPriority(), wrappedGoal.getGoal()));
            horse.goalSelector.removeGoal(wrappedGoal.getGoal());
        }
    }

    private void addHorseAI() {
        if (horse.goalSelector.getAvailableGoals().isEmpty()) {
            for (HorseGoal entry : horseAI) {
                horse.goalSelector.addGoal(entry.priority, entry.goal);
            }
        }
        horseAI.clear();
    }

    private static final class HorseGoal {
        private final int priority;
        private final Goal goal;

        private HorseGoal(int priority, Goal goal) {
            this.priority = priority;
            this.goal = goal;
        }
    }
}
