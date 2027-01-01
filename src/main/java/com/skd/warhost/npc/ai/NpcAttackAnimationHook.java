package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.LivingEntity;

/**
 * Bridge so an optional compat mod can take over the NPC melee attack with an animation.
 * When a handler returns true its animation is responsible for dealing the damage,
 * so the caller must skip the direct hit.
 */
public final class NpcAttackAnimationHook {
    public interface Handler {
        /**
         * Attempts to play a melee attack animation. Returns true if an animation took
         * over the attack and its hit phase will deal the damage.
         */
        boolean tryPlayMeleeAttack(NpcBase npc, LivingEntity target);

        /** Called right before a ranged NPC fires; lets the compat play its shooting animation. */
        default void onRangedShot(NpcBase npc) {
        }
    }

    private static volatile Handler handler;

    private NpcAttackAnimationHook() {
    }

    public static void setHandler(Handler h) {
        handler = h;
    }

    public static boolean tryPlayMeleeAttack(NpcBase npc, LivingEntity target) {
        Handler h = handler;
        return h != null && h.tryPlayMeleeAttack(npc, target);
    }

    public static void onRangedShot(NpcBase npc) {
        Handler h = handler;
        if (h != null) {
            h.onRangedShot(npc);
        }
    }
}
