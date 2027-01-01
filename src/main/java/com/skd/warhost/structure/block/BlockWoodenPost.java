package com.skd.warhost.structure.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockWoodenPost extends BlockFourPartVertical {
    private static final VoxelShape POST = box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape BASE = Shapes.or(box(0, 0, 0, 16, 2, 16), POST);
    private static final VoxelShape ARM_NORTH = box(6, 4, 0, 10, 14, 6);
    private static final VoxelShape ARM_SOUTH = box(6, 4, 10, 10, 14, 16);
    private static final VoxelShape ARM_WEST = box(0, 4, 6, 6, 14, 10);
    private static final VoxelShape ARM_EAST = box(10, 4, 6, 16, 14, 10);

    public BlockWoodenPost(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getPartShape(BlockState state) {
        boolean bottom = state.getValue(PART) == Part.BOTTOM;
        if (bottom && state.getValue(VISIBLE)) {
            return BASE;
        }
        if (bottom) {
            return POST;
        }
        if (state.getValue(VISIBLE)) {
            return POST;
        }
        return Shapes.or(POST, arm(state.getValue(FACING)));
    }

    private static VoxelShape arm(Direction facing) {
        return switch (facing) {
            case SOUTH -> ARM_SOUTH;
            case WEST -> ARM_WEST;
            case EAST -> ARM_EAST;
            default -> ARM_NORTH;
        };
    }
}
