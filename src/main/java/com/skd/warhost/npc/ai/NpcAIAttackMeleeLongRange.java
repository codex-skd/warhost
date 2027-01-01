package com.skd.warhost.npc.ai;

import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.item.IExtendedReachWeapon;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

public class NpcAIAttackMeleeLongRange extends NpcAIAttack<NpcBase> {
    private float attackReach = 2.5F;

    public NpcAIAttackMeleeLongRange(NpcBase npc) {
        super(npc);
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    public void setAttackReachFromWeapon(ItemStack weapon) {
        float reach = 2.5F;
        if (weapon.getItem() instanceof IExtendedReachWeapon extendedReachWeapon) {
            reach = extendedReachWeapon.getReach() - 1F;
        }
        attackReach = reach;
    }

    @Override
    protected boolean shouldCloseOnTarget(double distanceToEntity) {
        double attackDistance = (npc.getBbWidth() / 2D) + (getTarget().getBbWidth() / 2D) + attackReach;
        return (distanceToEntity > (attackDistance * attackDistance)) || !npc.getSensing().hasLineOfSight(getTarget());
    }

    @Override
    protected void doAttack(double distanceToEntity) {
        npc.removeAITask(TASK_MOVE);
        if (getAttackDelay() <= 0) {
            // If the hook plays an Epic Fight animation, its hit phase deals the damage.
            if (!NpcAttackAnimationHook.tryPlayMeleeAttack(npc, getTarget())) {
                npc.swing(InteractionHand.MAIN_HAND);
                npc.doHurtTarget(getTarget());
            }
            setAttackDelay(getCoolDown());
            npc.addExperience(AWNPCStatics.npcXpFromAttack);
        }
    }

    @Override
    protected int getCoolDown() {
        int entityAttackCooldown = (int) (1.0D / npc.getAttributeValue(Attributes.ATTACK_SPEED) * 20.0D);

        return entityAttackCooldown > 0 ? entityAttackCooldown : 20;
    }
}
