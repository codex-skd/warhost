package com.skd.warhost.npc.ai.owned;

import com.google.common.primitives.Floats;
import com.skd.warhost.npc.ai.NpcAIAttack;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class NpcAIPlayerOwnedAttackRanged extends NpcAIAttack<NpcBase> {

    private final RangedAttackMob rangedAttacker;
    private static final double ATTACK_DISTANCE = AWNPCStatics.archerRange * AWNPCStatics.archerRange;

    public NpcAIPlayerOwnedAttackRanged(NpcBase npc) {
        super(npc);
        rangedAttacker = (RangedAttackMob) npc;//will classcastexception if improperly used..
        moveSpeed = 1.d;
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    @Override
    protected boolean shouldCloseOnTarget(double dist) {
        if (npc.doNotPursue) {
            return (dist < 0);
        }
        return (dist > ATTACK_DISTANCE || !npc.getSensing().hasLineOfSight(getTarget()));
    }

    @Override
    protected void doAttack(double dist) {
        npc.removeAITask(TASK_MOVE);
        npc.getNavigation().stop();
        if (getAttackDelay() <= 0) {
            float pwr = (float) (ATTACK_DISTANCE / dist);
            pwr = Floats.constrainToRange(pwr, 0.1f, 1f);
            com.skd.warhost.npc.ai.NpcAttackAnimationHook.onRangedShot(npc);
            rangedAttacker.performRangedAttack(getTarget(), pwr);
            setAttackDelay(35);
        }
    }
}
