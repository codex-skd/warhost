package com.skd.warhost.structure.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class ItemBlockChair extends WoodItemBlock {
    public ItemBlockChair(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        return super.canPlace(context, state) && context.getLevel().getBlockState(context.getClickedPos().above()).canBeReplaced();
    }
}
