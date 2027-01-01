package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.entity.NpcBase;

public class NpcAIFactionArcherStayAtHome extends NpcAI<NpcBase> {
    public NpcAIFactionArcherStayAtHome(NpcBase npc) {
        super(npc);
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    @Override
    public boolean canUse() {
        return super.canUse() && (npc.getTarget() == null || !npc.getTarget().isAlive() && npc.hasRestriction()) && !isAtHome();
    }

    private boolean isAtHome() {
        return npc.getDistanceSqFromHome() <= MIN_RANGE;
    }

    @Override
    public void start() {
        npc.addAITask(TASK_MOVE);
    }

    @Override
    public void tick() {
        if (npc.hasRestriction()) {
            moveToPosition(npc.getRestrictCenter(), npc.getDistanceSqFromHome());
        }
    }

    @Override
    public void stop() {
        npc.removeAITask(TASK_MOVE);
    }
}
