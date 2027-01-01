package com.skd.warhost.npc.entity;

import com.skd.warhost.core.interfaces.IWorkSite.WorkType;
import com.skd.warhost.core.interfaces.IWorker;
import com.skd.warhost.core.util.WorldTools;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIFleeHostiles;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAlarmResponse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFindWorksite;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFollowCommand;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedGetFood;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedIdleWhenHungry;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedRideHorse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedWork;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedWorkRandom;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.item.ItemWorkOrder;
import com.skd.warhost.npc.orders.WorkOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;

public class NpcWorker extends NpcPlayerOwned implements IWorker {
    private static final String WORK_AI_TAG = "workAI";
    private static final String WORK_RANDOM_AI_TAG = "workRandomAI";
    public BlockPos autoWorkTarget;
    private NpcAIPlayerOwnedWork workAI;
    private NpcAIPlayerOwnedWorkRandom workRandomAI;
    private NpcAIPlayerOwnedRideHorse horseAI;

    public NpcWorker(EntityType<? extends NpcWorker> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        workAI = new NpcAIPlayerOwnedWork(this);
        workRandomAI = new NpcAIPlayerOwnedWorkRandom(this);
        horseAI = new NpcAIPlayerOwnedRideHorse(this);

        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(0, horseAI);
        goalSelector.addGoal(2, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(3, new NpcAIFleeHostiles(this));
        goalSelector.addGoal(3, new NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(4, new NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(5, new NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(6, workAI);
        goalSelector.addGoal(7, workRandomAI);
        goalSelector.addGoal(8, new NpcAIMoveHome(this, 50F, 3F, 30F, 3F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(0, new NpcAIPlayerOwnedFindWorksite(this));
    }

    @Override
    public String getNpcSubType() {
        WorkType type = getWorkTypeFromEquipment();
        switch (type) {
            case CRAFTING:
                return "craftsman";
            case FARMING:
                return "farmer";
            case FORESTRY:
                return "lumberjack";
            case MINING:
                return "miner";
            case RESEARCH:
                return "researcher";
            case NONE:
            default:
                return "";
        }
    }

    public void handleWorksiteBroadcast(com.skd.warhost.core.interfaces.IWorkSite site, BlockPos pos) {
    }

    @Override
    public String getNpcType() {
        return "worker";
    }

    @Override
    public float getWorkEffectiveness(WorkType type) {
        if (canWorkAt(type)) {
            float effectiveness = 1.f + this.getLevelingStats().getLevel() * 0.05F;
            ItemStack stack = getMainHandItem();
            if (stack.getItem() instanceof TieredItem tiered) {
                effectiveness += tiered.getTier().getSpeed() * 0.05f;
            } else if (stack.getItem() instanceof com.skd.warhost.core.item.ItemHammer hammer) {
                effectiveness += hammer.getMaterial().getSpeed() * 0.05f;
            } else if (stack.getItem() instanceof com.skd.warhost.core.item.ItemQuill quill) {
                effectiveness += quill.getMaterial().getSpeed() * 0.05f;
            }
            return effectiveness;
        }
        return 0.F;
    }

    @Override
    public boolean shouldSleep() {
        WorkOrder order = WorkOrder.getWorkOrder(ordersStack);
        if (order == null || !order.isNightShift()) {
            return super.shouldSleep();
        }
        return WorldTools.isDaytimeInDimension(level());
    }

    @Override
    public double getWorkRangeSq() {
        return AWNPCStatics.npcActionRange * AWNPCStatics.npcActionRange;
    }

    @Override
    public boolean canWorkAt(WorkType type) {
        return type == getWorkTypeFromEquipment();
    }

    @Override
    public boolean isValidOrdersStack(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemWorkOrder;
    }

    protected WorkType getWorkTypeFromEquipment() {
        ItemStack stack = getMainHandItem();
        if (!stack.isEmpty()) {
            if (stack.is(ItemTags.HOES) || stack.getItem() instanceof net.minecraft.world.item.HoeItem) {
                return WorkType.FARMING;
            } else if (stack.is(ItemTags.AXES)) {
                return WorkType.FORESTRY;
            } else if (stack.is(ItemTags.PICKAXES)) {
                return WorkType.MINING;
            } else if (stack.getItem() instanceof com.skd.warhost.core.item.ItemHammer) {
                return WorkType.CRAFTING;
            } else if (stack.getItem() instanceof com.skd.warhost.core.item.ItemQuill) {
                return WorkType.RESEARCH;
            }
        }
        return WorkType.NONE;
    }

    @Override
    public void onOrdersInventoryChanged() {
        if (workAI != null) {
            workAI.onOrdersChanged();
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(WORK_AI_TAG) && workAI != null) {
            workAI.readFromNBT(tag.getCompound(WORK_AI_TAG));
        }
        if (tag.contains(WORK_RANDOM_AI_TAG) && workRandomAI != null) {
            workRandomAI.readFromNBT(tag.getCompound(WORK_RANDOM_AI_TAG));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (workAI != null) {
            tag.put(WORK_AI_TAG, workAI.writeToNBT(new CompoundTag()));
        }
        if (workRandomAI != null) {
            tag.put(WORK_RANDOM_AI_TAG, workRandomAI.writeToNBT(new CompoundTag()));
        }
    }
}