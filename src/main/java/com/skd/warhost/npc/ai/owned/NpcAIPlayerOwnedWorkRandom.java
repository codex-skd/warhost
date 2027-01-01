package com.skd.warhost.npc.ai.owned;

import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.util.WorldTools;
import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcWorker;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;

import java.util.Optional;

public class NpcAIPlayerOwnedWorkRandom extends NpcAI<NpcWorker> {
    private int ticksAtSite = 0;

    public NpcAIPlayerOwnedWorkRandom(NpcWorker npc) {
        super(npc);
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }
        if (npc.getFoodRemaining() <= 0 || npc.shouldBeAtHome()) {
            return false;
        }
        return npc.ordersStack.isEmpty() && npc.autoWorkTarget != null;
    }

    @Override
    public void start() {
        npc.addAITask(TASK_WORK);
        ticksAtSite = 0;
    }

    @Override
    public void tick() {
        BlockPos pos = npc.autoWorkTarget;
        if (pos == null) {
            return;
        }
        double dist = npc.getDistanceSq(pos);
        if (dist > npc.getWorkRangeSq()) {
            npc.addAITask(TASK_MOVE);
            ticksAtSite = 0;
            moveToPosition(pos, dist);
        } else {
            npc.getNavigation().stop();
            npc.removeAITask(TASK_MOVE);
            workAtSite();
        }
    }

    @Override
    public void stop() {
        npc.removeAITask(TASK_WORK + TASK_MOVE);
    }

    private void workAtSite() {
        ticksAtSite++;
        if (npc.tickCount % 10 == 0) {
            npc.swing(InteractionHand.MAIN_HAND);
        }
        if (ticksAtSite >= AWNPCStatics.npcWorkTicks) {
            ticksAtSite = 0;
            Optional<IWorkSite> te = WorldTools.getTile(npc.level(), npc.autoWorkTarget, IWorkSite.class);
            if (te.isPresent()) {
                IWorkSite site = te.get();
                if (npc.canWorkAt(site.getWorkType()) && site.hasWork()) {
                    npc.addExperience(AWNPCStatics.npcXpFromWork);
                    site.addEnergyFromWorker(npc);
                    return;
                }
            }
            npc.autoWorkTarget = null;
        }
    }

    public void readFromNBT(CompoundTag tag) {
        ticksAtSite = tag.getInt("ticksAtSite");
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("ticksAtSite", ticksAtSite);
        return tag;
    }
}
