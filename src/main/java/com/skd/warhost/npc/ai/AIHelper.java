package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public final class AIHelper {
    private AIHelper() {
    }

    private static final Set<Integer> additionalHostileEntitiesToTarget = new HashSet<>();

    public static boolean isTarget(NpcBase npc, @Nullable LivingEntity target, boolean checkSight) {
        return target != null && !(target == npc || !target.isAlive() || !npc.canTarget(target)
                || target instanceof Player player && player.getAbilities().invulnerable
                || checkSight && !npc.getSensing().hasLineOfSight(target));
    }

    public static boolean isWithinFollowRange(LivingEntity entity, LivingEntity target) {
        return entity.distanceTo(target) <= entity.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    public static void addHostileEntityToTarget(Entity e) {
        additionalHostileEntitiesToTarget.add(e.getId());
    }

    public static void removeHostileEntityToTarget(Entity e) {
        additionalHostileEntitiesToTarget.remove(e.getId());
    }

    public static boolean isAdditionalEntityToTarget(Entity e) {
        return additionalHostileEntitiesToTarget.contains(e.getId());
    }
}
