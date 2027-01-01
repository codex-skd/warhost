package com.skd.warhost.automation.worksite.treefarm;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** 1.12 WorkSiteTreeFarm: fells logs and clears the matching leaves. */
public class WorksiteTreeFarm extends WorksiteBounded {
    private int cursor;

    public WorksiteTreeFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteTreeFarm(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.TREE_FARM_BE.get(), pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.FORESTRY;
    }

    @Override
    protected boolean processWork() {
        if (level == null || level.isClientSide()) {
            return false;
        }
        ensureDefaultBounds();
        List<BlockPos> blocks = getBlocksInBounds();
        boolean worked = false;
        for (int i = 0; i < blocks.size() && i < 8; i++) {
            BlockPos target = blocks.get(cursor++ % blocks.size());
            BlockState state = level.getBlockState(target);
            if (state.is(BlockTags.LOGS)) {
                List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, (ServerLevel) level, target, level.getBlockEntity(target));
                level.removeBlock(target, false);
                insertDrops(drops);
                clearLeaves(target);
                worked = true;
            } else if (state.is(BlockTags.LEAVES)) {
                level.removeBlock(target, false);
                worked = true;
            }
        }
        return worked;
    }

    private void clearLeaves(BlockPos origin) {
        if (level == null) {
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 6, 3))) {
            if (level.getBlockState(pos).is(BlockTags.LEAVES)) {
                level.removeBlock(pos, false);
            }
        }
    }
}
