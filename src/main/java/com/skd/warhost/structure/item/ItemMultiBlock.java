package com.skd.warhost.structure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class ItemMultiBlock extends BlockItem {
    private final Vec3i minOffset;
    private final Vec3i maxOffset;

    public ItemMultiBlock(net.minecraft.world.level.block.Block block, Properties properties, Vec3i minOffset, Vec3i maxOffset) {
        super(block, properties);
        this.minOffset = minOffset;
        this.maxOffset = maxOffset;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (!super.canPlace(context, state)) {
            return false;
        }
        BlockPos pos = context.getClickedPos();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(minOffset), pos.offset(maxOffset).above())) {
            if (p.equals(pos)) {
                continue;
            }
            if (!context.getLevel().getBlockState(p).canBeReplaced()) {
                return false;
            }
        }
        return true;
    }
}
