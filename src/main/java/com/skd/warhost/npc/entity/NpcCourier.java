package com.skd.warhost.npc.entity;

import com.skd.warhost.core.inventory.ItemHandlerBackpack;
import com.skd.warhost.core.item.ItemBackpack;
import com.skd.warhost.npc.ai.NpcAIDoor;
import com.skd.warhost.npc.ai.NpcAIFleeHostiles;
import com.skd.warhost.npc.ai.NpcAIFollowPlayer;
import com.skd.warhost.npc.ai.NpcAIMoveHome;
import com.skd.warhost.npc.ai.NpcAIWander;
import com.skd.warhost.npc.ai.NpcAIWatchClosest;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedAlarmResponse;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedCourier;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedFollowCommand;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedGetFood;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedIdleWhenHungry;
import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedRideHorse;
import com.skd.warhost.npc.item.ItemRoutingOrder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.skd.warhost.core.inventory.compat.IItemHandler;

public class NpcCourier extends NpcPlayerOwned {
    private static final String COURIER_AI_TAG = "courierAI";
    public IItemHandler backpackInventory;
    private NpcAIPlayerOwnedCourier courierAI;

    public NpcCourier(EntityType<? extends NpcCourier> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAI() {
        super.addAI();
        courierAI = new NpcAIPlayerOwnedCourier(this);

        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(0, new NpcAIDoor(this, true));
        goalSelector.addGoal(0, new NpcAIPlayerOwnedRideHorse(this));
        goalSelector.addGoal(2, new NpcAIFollowPlayer(this));
        goalSelector.addGoal(2, new NpcAIPlayerOwnedFollowCommand(this));
        goalSelector.addGoal(3, new NpcAIFleeHostiles(this));
        goalSelector.addGoal(3, new NpcAIPlayerOwnedAlarmResponse(this));
        goalSelector.addGoal(4, new NpcAIPlayerOwnedGetFood(this));
        goalSelector.addGoal(5, new NpcAIPlayerOwnedIdleWhenHungry(this));
        goalSelector.addGoal(6, courierAI);
        goalSelector.addGoal(7, new NpcAIMoveHome(this, 50F, 3F, 30F, 3F));

        goalSelector.addGoal(101, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(102, new NpcAIWander(this));
        goalSelector.addGoal(103, new NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
    }

    @Override
    public boolean isValidOrdersStack(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemRoutingOrder;
    }

    @Override
    public void onOrdersInventoryChanged() {
        if (courierAI != null) {
            courierAI.onOrdersChanged();
        }
    }

    @Override
    public void onWeaponInventoryChanged() {
        super.onWeaponInventoryChanged();
        ItemStack stack = getMainHandItem();
        if (!stack.isEmpty() && stack.getItem() instanceof ItemBackpack) {
            backpackInventory = new ItemHandlerBackpack(stack, ItemBackpack.getSlots(stack));
        } else {
            backpackInventory = null;
        }
    }

    @Override
    public String getNpcSubType() {
        return "";
    }

    @Override
    public String getNpcType() {
        return "courier";
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(COURIER_AI_TAG) && courierAI != null) {
            courierAI.readFromNBT(tag.getCompound(COURIER_AI_TAG));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (courierAI != null) {
            tag.put(COURIER_AI_TAG, courierAI.writeToNBT(new CompoundTag()));
        }
    }
}
