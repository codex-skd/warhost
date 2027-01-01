package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.ai.NpcAIAttack;
import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class NpcAIFactionRangedAttack extends NpcAIAttack<NpcBase> {
    private final RangedAttackMob rangedAttacker;

    private int attackDistanceSq;
    private final int rangedAttackDelay;

    public <T extends NpcBase & RangedAttackMob> NpcAIFactionRangedAttack(T npc, double moveSpeed, int attackDistanceSq, int attackDelay) {
        super(npc);
        rangedAttacker = npc;
        this.moveSpeed = moveSpeed;
        this.attackDistanceSq = attackDistanceSq;
        this.rangedAttackDelay = attackDelay;
        flagMove();
    }

    public <T extends NpcBase & RangedAttackMob> NpcAIFactionRangedAttack(T npc) {
        this(npc, 1, (int) Math.pow(npc.getAttributeValue(Attributes.FOLLOW_RANGE), 2), 45);
    }

    @Override
    protected boolean shouldCloseOnTarget(double dist) {
        return (dist > getAttackDistanceSq() || !npc.getSensing().hasLineOfSight(getTarget()));
    }

    private double getAttackDistanceSq() {
        if (attackDistanceSq == -1) {
            double distance = npc.getAttributeValue(Attributes.FOLLOW_RANGE);
            attackDistanceSq = (int) (distance * distance);
        }
        return attackDistanceSq;
    }

    @Override
    protected void doAttack(double dist) {
        if (!npc.isUsingItem()) {
            npc.startUsingItem(InteractionHand.MAIN_HAND);
        } else if (getAttackDelay() <= 0) {
            npc.stopUsingItem();
            float pwr = (float) (getAttackDistanceSq() / dist);
            pwr = Math.min(Math.max(pwr, 0.1F), 1F);
            com.skd.warhost.npc.ai.NpcAttackAnimationHook.onRangedShot(npc);
            rangedAttacker.performRangedAttack(getTarget(), pwr);
            setAttackDelay(rangedAttackDelay);
        }
    }
}
