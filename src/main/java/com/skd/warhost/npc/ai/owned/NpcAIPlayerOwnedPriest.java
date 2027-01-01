package com.skd.warhost.npc.ai.owned;

import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.item.ItemNpcSpawner;
import com.skd.warhost.npc.tile.TileTownHall;
import com.skd.warhost.npc.tile.TileTownHall.NpcDeathEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** 1.12 NpcAIPlayerOwnedPriest: resurrect a dead town NPC from the town hall death list. */
public class NpcAIPlayerOwnedPriest extends NpcAI<NpcPlayerOwned> {
    private static final int UPDATE_FREQ = 200;
    private static final int RESURRECTION_TIME = 100;

    private int lastCheckTicks = -1;
    private NpcDeathEntry entryToRes;
    private int resurrectionDelay = 0;

    public NpcAIPlayerOwnedPriest(NpcPlayerOwned npc) {
        super(npc);
        setMutexBits(ATTACK + MOVE);
        flagMove();
    }

    @Override
    public boolean canUse() {
        if (!super.canUse()) {
            return false;
        }
        if (entryToRes == null) {
            return (lastCheckTicks == -1 || npc.tickCount - lastCheckTicks > UPDATE_FREQ)
                    && npc.getTownHall().map(townHall -> !townHall.getDeathList().isEmpty()).orElse(false);
        }
        return npc.getTownHall().isPresent() && !entryToRes.resurrected && entryToRes.beingResurrected;
    }

    @Override
    public void start() {
        lastCheckTicks = npc.tickCount;
        List<NpcDeathEntry> list = npc.getTownHall().map(TileTownHall::getDeathList).orElse(Collections.emptyList());
        for (NpcDeathEntry entry : list) {
            if (entry.canRes && !entry.resurrected && !entry.beingResurrected) {
                entryToRes = entry;
                entry.beingResurrected = true;
                break;
            }
        }
    }

    @Override
    public void tick() {
        if (entryToRes == null || entryToRes.resurrected) {
            return;
        }
        Optional<BlockPos> townHallPos = npc.getTownHallPosition();
        if (townHallPos.isEmpty()) {
            return;
        }
        BlockPos pos = townHallPos.get();
        double dist = npc.getDistanceSq(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        if (dist > AWNPCStatics.npcActionRange * AWNPCStatics.npcActionRange) {
            moveToPosition(pos, dist);
            resurrectionDelay = 0;
        } else {
            resurrectionDelay++;
            npc.swing(InteractionHand.MAIN_HAND);
            if (resurrectionDelay > RESURRECTION_TIME) {
                resurrectionDelay = 0;
                resurrectTarget();
            }
        }
    }

    private void resurrectTarget() {
        NpcBase resurrected = ItemNpcSpawner.createNpcFromItem(npc.level(), entryToRes.stackToSpawn);
        entryToRes.beingResurrected = false;
        if (resurrected != null) {
            if (!AWNPCStatics.persistOrdersOnDeath) {
                resurrected.ordersStack = ItemStack.EMPTY;
                resurrected.upkeepStack = ItemStack.EMPTY;
            }
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                resurrected.setItemSlot(slot, ItemStack.EMPTY);
            }
            resurrected.setShieldStack(ItemStack.EMPTY);
            resurrected.setOwner(npc.getOwner());
            resurrected.setHealth(resurrected.getMaxHealth() / 2.0F);
            resurrected.moveTo(npc.getX(), npc.getY(), npc.getZ(), npc.getYRot(), npc.getXRot());
            resurrected.knockback(0.0D, 2.0D * npc.getRandom().nextDouble() - 1.0D,
                    2.0D * npc.getRandom().nextDouble() - 1.0D);
            resurrected.setDeltaMovement(resurrected.getDeltaMovement().x, 0.0D, resurrected.getDeltaMovement().z);
            entryToRes.resurrected = npc.level().addFreshEntity(resurrected);
        }
        npc.getTownHall().ifPresent(TileTownHall::informViewers);
        entryToRes = null;
    }

    @Override
    public void stop() {
        if (entryToRes != null && !entryToRes.resurrected) {
            entryToRes.beingResurrected = false;
        }
        entryToRes = null;
    }
}
