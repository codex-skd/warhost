package com.skd.warhost.structure.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockGibbet extends BlockFourPartVertical {
    private static final VoxelShape BASE = box(2, 0, 0, 14, 2, 16);
    private static final VoxelShape MIDDLE = box(5.5, 0, 5.5, 10.5, 16, 10.5);
    private static final VoxelShape TOP = Shapes.or(box(7, 0, 7, 9, 10, 9), box(6, 10, 0, 10, 14, 16));

    public BlockGibbet(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getPartShape(BlockState state) {
        boolean bottom = state.getValue(PART) == Part.BOTTOM;
        if (bottom) {
            return state.getValue(VISIBLE) ? BASE : MIDDLE;
        }
        return state.getValue(VISIBLE) ? MIDDLE : TOP;
    }
}
