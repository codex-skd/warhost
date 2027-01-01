package com.skd.warhost.structure.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockIronCage extends BlockFourPartVertical {
    private static final VoxelShape BASE = box(2, 0, 0, 14, 2, 16);
    private static final VoxelShape MIDDLE = box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape TOP = Shapes.or(box(0, 0, 0, 16, 8, 16), box(6, 10, 0, 10, 14, 16));

    public BlockIronCage(Properties properties) {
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
