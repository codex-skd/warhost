package com.skd.warhost.automation.worksite;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** 1.12 WorkSiteFishFarm: periodically produces fish from adjacent water. */
public class WorksiteFishFarm extends WorksiteBounded {
    private int rescanTicks = AWAutomationStatics.fishFarmRescanTicks;
    private boolean harvestFish = true;
    private boolean harvestInk = true;

    public WorksiteFishFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteFishFarm(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.FISH_FARM_BE.get(), pos, state);
    }

    public boolean harvestFish() {
        return harvestFish;
    }

    public boolean harvestInk() {
        return harvestInk;
    }

    public void setHarvest(boolean fish, boolean ink) {
        this.harvestFish = fish;
        this.harvestInk = ink;
        setChanged();
    }

    @Override
    public void openAltGui(net.minecraft.world.entity.player.Player player) {
        com.skd.warhost.automation.init.AWAutomationMenus.openFishControl(player, worldPosition);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.FARMING;
    }

    @Override
    protected boolean processWork() {
        ensureDefaultBounds();
        if (--rescanTicks > 0) {
            return false;
        }
        rescanTicks = AWAutomationStatics.fishFarmRescanTicks;
        if (level == null || level.isClientSide()) {
            return false;
        }
        int water = 0;
        for (BlockPos pos : BlockPos.betweenClosed(bbMin, bbMax)) {
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                water++;
            }
        }
        if (water < 4) {
            return false;
        }
        insertDrops(List.of(new ItemStack(Items.COD, 1)));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("harvestFish", harvestFish);
        tag.putBoolean("harvestInk", harvestInk);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        harvestFish = tag.contains("harvestFish") ? tag.getBoolean("harvestFish") : true;
        harvestInk = tag.contains("harvestInk") ? tag.getBoolean("harvestInk") : true;
    }
}
