package com.skd.warhost.automation.worksite.quarry;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** 1.12 WorkSiteQuarry: mines the work bounds from top to bottom. */
public class WorksiteQuarry extends WorksiteBounded {
    private int cursor;
    private boolean finished;
    private boolean initialised;
    public int height = 1;

    public WorksiteQuarry(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteQuarry(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.QUARRY_BE.get(), pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.MINING;
    }

    @Override
    public Set<WorksiteUpgrade> getValidUpgrades() {
        return EnumSet.of(WorksiteUpgrade.ENCHANTED_TOOLS_1, WorksiteUpgrade.ENCHANTED_TOOLS_2,
                WorksiteUpgrade.QUARRY_MEDIUM, WorksiteUpgrade.QUARRY_LARGE, WorksiteUpgrade.TOOL_QUALITY_1,
                WorksiteUpgrade.TOOL_QUALITY_2, WorksiteUpgrade.TOOL_QUALITY_3, WorksiteUpgrade.QUARRY_CHUNK_LOADER);
    }

    @Override
    public int getBoundsMaxWidth() {
        if (getUpgrades().contains(WorksiteUpgrade.QUARRY_LARGE)) {
            return 64;
        }
        return getUpgrades().contains(WorksiteUpgrade.QUARRY_MEDIUM) ? 32 : 16;
    }

    @Override
    protected void updateWorksite() {
        if (!initialised && level != null && !level.isClientSide()) {
            ensureDefaultBounds();
            if (hasWorkBounds() && bbMin.getY() == bbMax.getY()) {
                bbMin = bbMin.offset(0, 1 - worldPosition.getY(), 0);
                bbMax = bbMax.offset(0, worldPosition.getY() - 1 - bbMax.getY(), 0);
            }
            initialised = true;
        }
    }

    @Override
    protected boolean processWork() {
        if (level == null || level.isClientSide() || finished) {
            return false;
        }
        ensureDefaultBounds();
        List<BlockPos> blocks = getBlocksInBounds();
        int processed = 0;
        while (cursor < blocks.size() && processed < 8) {
            BlockPos target = blocks.get(cursor++);
            BlockState state = level.getBlockState(target);
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }
            if (state.getDestroySpeed(level, target) < 0) {
                continue;
            }
            List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, (ServerLevel) level, target, level.getBlockEntity(target));
            level.removeBlock(target, false);
            insertDrops(drops);
            processed++;
        }
        if (cursor >= blocks.size()) {
            finished = true;
            cursor = 0;
        }
        return processed > 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("cursor", cursor);
        tag.putBoolean("finished", finished);
        tag.putBoolean("init", initialised);
        tag.putInt("height", height);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cursor = tag.getInt("cursor");
        finished = tag.getBoolean("finished");
        initialised = tag.getBoolean("init");
        height = tag.contains("height") ? tag.getInt("height") : 1;
    }
}
