package com.skd.warhost.automation.worksite.fruitfarm;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

/** 1.12 WorkSiteFruitFarm: melons, pumpkins, cocoa and aged fruit blocks. */
public class WorksiteFruitFarm extends WorksiteBounded {
    private int cursor;

    public WorksiteFruitFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteFruitFarm(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.FRUIT_FARM_BE.get(), pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.FARMING;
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
            if (!isFruit(state)) {
                continue;
            }
            List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, (ServerLevel) level, target, level.getBlockEntity(target));
            level.removeBlock(target, false);
            insertDrops(drops);
            worked = true;
        }
        return worked;
    }

    private boolean isFruit(BlockState state) {
        if (state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN) || state.is(Blocks.COCOA)) {
            return true;
        }
        if (state.hasProperty(BlockStateProperties.AGE_3)) {
            return state.getValue(BlockStateProperties.AGE_3) >= 2;
        }
        return state.getBlock() instanceof HorizontalDirectionalBlock
                && state.hasProperty(BlockStateProperties.AGE_2)
                && state.getValue(BlockStateProperties.AGE_2) >= 2;
    }
}
