package com.skd.warhost.npc.entity;

import com.skd.warhost.npc.item.ItemCombatOrder;
import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.ai.NpcAIAttackMeleeLongRange;
import com.skd.warhost.npc.ai.NpcAIAttackNearest;
import com.skd.warhost.npc.ai.NpcAIDistressResponse;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIHurt;
import com.skd.warhost.npc.ai.NpcAIMedicBase;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.owned.NpcAIOwnerHurtByTarget;
import com.skd.warhost.npc.ai.owned.NpcAIOwnerHurtTarget;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAlarmResponse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAttackRanged;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedCommander;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFollowCommand;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedGetFood;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedIdleWhenHungry;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedPatrol;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedRideHorse;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

public class NpcCombat extends NpcPlayerOwned implements RangedAttackMob {
    private static final String PATROL_AI_TAG = "patrolAI";
    private static final EntityDataAccessor<String> PATROL_STATE =
            SynchedEntityData.defineId(NpcCombat.class, EntityDataSerializers.STRING);
    private NpcBase distressedTarget;
    private NpcAIPlayerOwnedAttackRanged arrowAI;
    private NpcAIAttackMeleeLongRange meleeAI;
    private NpcAIPlayerOwnedRideHorse horseAI;
    private NpcAIPlayerOwnedPatrol patrolAI;

    public NpcCombat(EntityType<? extends NpcCombat> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        meleeAI = new NpcAIAttackMeleeLongRange(this);
        arrowAI = new NpcAIPlayerOwnedAttackRanged(this);
        horseAI = new NpcAIPlayerOwnedRideHorse(this);
        patrolAI = new NpcAIPlayerOwnedPatrol(this);

        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(0, horseAI);
        goalSelector.addGoal(1, new NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(2, new NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(3, new NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(5, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(6, new NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(8, new NpcAIMedicBase<NpcCombat>(this));
        goalSelector.addGoal(8, new NpcAIDistressResponse(this));
        goalSelector.addGoal(9, patrolAI);
        goalSelector.addGoal(10, new NpcAIMoveHome(this, 50F, 5F, 20F, 5F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));

        targetSelector.addGoal(0, new NpcAIPlayerOwnedCommander(this));
        targetSelector.addGoal(1, new NpcAIOwnerHurtByTarget(this));
        targetSelector.addGoal(2, new NpcAIOwnerHurtTarget(this));
        targetSelector.addGoal(3, new NpcAIHurt(this));
        targetSelector.addGoal(4, new NpcAIAttackNearest(this, this::isHostileTowards));

        setCanPickUpLoot(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PATROL_STATE, "");
    }

    @Override
    public boolean isValidOrdersStack(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemCombatOrder;
    }

    @Override
    public void onOrdersInventoryChanged() {
        if (patrolAI != null) {
            patrolAI.onOrdersInventoryChanged();
        }
    }

    @Override
    public void onWeaponInventoryChanged() {
        super.onWeaponInventoryChanged();
        if (!level().isClientSide() && arrowAI != null && meleeAI != null) {
            goalSelector.removeGoal(arrowAI);
            goalSelector.removeGoal(meleeAI);
            ItemStack stack = getMainHandItem();
            if (isBow(stack.getItem())) {
                goalSelector.addGoal(4, arrowAI);
            } else {
                goalSelector.addGoal(4, meleeAI);
            }
            meleeAI.setAttackReachFromWeapon(getMainHandItem());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(PATROL_AI_TAG) && patrolAI != null) {
            patrolAI.readFromNBT(tag.getCompound(PATROL_AI_TAG));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (patrolAI != null) {
            tag.put(PATROL_AI_TAG, patrolAI.writeToNBT(new CompoundTag()));
        }
    }

    @Override
    public boolean worksInRain() {
        return true;
    }

    @Override
    public boolean isPassive() {
        return false;
    }

    @Override
    public boolean shouldSleep() {
        return false;
    }

    @Override
    public String getNpcSubType() {
        return getSubtypeFromEquipment();
    }

    private String getSubtypeFromEquipment() {
        ItemStack stack = getMainHandItem();
        if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (stack.is(ItemTags.AXES)) {
                return "medic";
            } else if (item instanceof com.skd.warhost.core.item.ItemHammer) {
                return "engineer";
            }
            if (isBow(item)) {
                return "archer";
            } else if (item instanceof ItemCommandBaton) {
                return "commander";
            } else if (stack.isEnchantable()) {
                return "soldier";
            }
        }
        return "";
    }

    @Override
    public String getNpcType() {
        return "combat";
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        float inaccuracy = 3.0f - ((float) Math.sqrt(getLevelingStats().getBaseLevel()) / (float) Math.sqrt(com.skd.warhost.npc.config.AWNPCStatics.maxNpcCombatLevel) * 3.0f);
        RangeAttackHelper.doRangedAttack(this, target, power, inaccuracy);
    }

    public void respondToDistress(NpcBase source) {
        distressedTarget = source;
    }

    public NpcBase getDistressedTarget() {
        return distressedTarget;
    }

    public void clearDistress() {
        distressedTarget = null;
    }
}
