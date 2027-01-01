package com.skd.warhost.automation.worksite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockWorksite extends Block {
    private final java.util.function.BiFunction<Level, BlockPos, WorksiteBase> factory;

    public BlockWorksite(Properties properties, java.util.function.BiFunction<Level, BlockPos, WorksiteBase> factory) {
        super(properties);
        this.factory = factory;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            WorksiteBase ws = factory.apply(level, pos);
            if (ws != null) WorksiteManager.register(ws);
        }
    }
}
