package com.skd.warhost.automation.worksite;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** 1.12 WorkSiteAnimalFarm: picks configured drops inside the work bounds. */
public class WorksiteAnimalFarm extends WorksiteBounded {
    private int rescanTicks = AWAutomationStatics.animalFarmRescanTicks;

    public int maxPigCount;
    public int maxSheepCount;
    public int maxCowCount;
    public int maxChickenCount;

    public final net.neoforged.neoforge.items.ItemStackHandler foodInventory = new net.neoforged.neoforge.items.ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final net.neoforged.neoforge.items.ItemStackHandler toolInventory = new net.neoforged.neoforge.items.ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public WorksiteAnimalFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteAnimalFarm(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.ANIMAL_FARM_BE.get(), pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.FARMING;
    }

    @Override
    protected void updateWorksite() {
        ensureDefaultBounds();
        if (--rescanTicks > 0 || level == null || level.isClientSide()) {
            return;
        }
        rescanTicks = AWAutomationStatics.animalFarmRescanTicks;
        AABB area = new AABB(bbMin.getX(), bbMin.getY() - 1, bbMin.getZ(),
                bbMax.getX() + 1, bbMax.getY() + 2, bbMax.getZ() + 1);
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (isPickup(entity.getItem())) {
                stacks.add(entity.getItem().copy());
                entity.discard();
            }
        }
        if (!stacks.isEmpty()) {
            insertDrops(stacks);
        }
    }

    private boolean isPickup(ItemStack stack) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        for (String pickup : AWAutomationStatics.animal_farm_pickups) {
            if (pickup.equals(id)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean processWork() {
        return false;
    }

    @Override
    public void openAltGui(net.minecraft.world.entity.player.Player player) {
        com.skd.warhost.automation.init.AWAutomationMenus.openAnimalControl(player, worldPosition);
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("maxPigs", maxPigCount);
        tag.putInt("maxSheep", maxSheepCount);
        tag.putInt("maxCows", maxCowCount);
        tag.putInt("maxChickens", maxChickenCount);
        tag.put("foodInventory", foodInventory.serializeNBT(registries));
        tag.put("toolInventory", toolInventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        maxPigCount = tag.getInt("maxPigs");
        maxSheepCount = tag.getInt("maxSheep");
        maxCowCount = tag.getInt("maxCows");
        maxChickenCount = tag.getInt("maxChickens");
        foodInventory.deserializeNBT(registries, tag.getCompound("foodInventory"));
        toolInventory.deserializeNBT(registries, tag.getCompound("toolInventory"));
    }
}
