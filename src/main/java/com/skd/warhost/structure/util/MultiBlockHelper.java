package com.skd.warhost.structure.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shared multi-block placement checks (1.12 MultiBlockHelper). */
public final class MultiBlockHelper {
    private MultiBlockHelper() {
    }

    public static boolean mayPlaceAt(Level world, BlockPos pos, Direction sidePlacedOn, boolean checkSide) {
        BlockState state = world.getBlockState(pos);
        return state.canBeReplaced();
    }

    public static boolean canPlaceVertical(Level world, BlockPos pos, Direction sidePlacedOn, int height) {
        for (int offset = 0; offset < height; offset++) {
            if (!mayPlaceAt(world, pos.above(offset), sidePlacedOn, offset == 0)) {
                return false;
            }
        }
        return true;
    }

    public static boolean canPlaceHorizontal(Level world, BlockPos pos, Direction sidePlacedOn, Direction facing, int length) {
        for (int offset = 1; offset < length; offset++) {
            if (!mayPlaceAt(world, pos.relative(facing, offset), sidePlacedOn, false)) {
                return false;
            }
        }
        return true;
    }
}
