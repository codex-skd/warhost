package com.skd.warhost.npc.ai.owned;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcPlayerOwned;

public class NpcAIPlayerOwnedAlarmResponse extends NpcAI<NpcPlayerOwned> {

    public NpcAIPlayerOwnedAlarmResponse(NpcPlayerOwned npc) {
        super(npc);
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    @Override
    public boolean canUse() {
        return super.canUse() && npc.getUpkeepPoint().isPresent()
                && npc.getUpkeepDimensionId() == npc.level().dimension().location().hashCode() && npc.isAlarmed;
    }

    @Override
    public void start() {
        npc.addAITask(TASK_ALARM);
    }

    @Override
    public void tick() {
        npc.getUpkeepPoint().ifPresent(pos -> {
            double dist = npc.getDistanceSq(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d);
            if (dist > AWNPCStatics.npcActionRange * AWNPCStatics.npcActionRange) {
                npc.addAITask(TASK_MOVE);
                moveToPosition(pos, dist);
            } else {
                npc.removeAITask(TASK_MOVE);
            }
        });
    }

    @Override
    public void stop() {
        moveRetryDelay = 0;
        npc.removeAITask(TASK_ALARM + TASK_MOVE);
    }
}
