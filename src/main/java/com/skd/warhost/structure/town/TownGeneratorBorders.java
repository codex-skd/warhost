package com.skd.warhost.structure.town;

import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.validation.TreeClearHelper;
import com.skd.warhost.structure.validation.ValidationHelper;
import com.skd.warhost.structure.validation.border.SmoothingMatrixBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TownGeneratorBorders {
    private static final int CLEAR_TREE_MAX_BORDER_DISTANCE = 10;
    public static final int MAX_BORDER_WIDTH = 20;

    private TownGeneratorBorders() {
    }

    public static void generateBorders(ServerLevel world, StructureBB exterior) {
        BlockPos max = new BlockPos(exterior.max.getX(), Math.min(exterior.max.getY() + 50, world.getMaxBuildHeight() - 1), exterior.max.getZ());
        ValidationHelper.getAllInBoxTopDown(exterior.min, max).forEach(pos -> handleClearing(world, pos));

        new SmoothingMatrixBuilder(world, exterior, Math.min(Math.max(exterior.getXSize(), exterior.getZSize()) / 8, MAX_BORDER_WIDTH),
                exterior.min.getY() - 1, pos -> ValidationHelper.getTopBlockState(world, pos.getX(), pos.getZ())).build()
                .apply(world, pos -> handleClearing(world, pos));
    }

    public static void levelTownArea(ServerLevel world, StructureBB bb) {
        int minX = bb.min.getX();
        int minZ = bb.min.getZ();
        int maxX = bb.max.getX();
        int maxZ = bb.max.getZ();
        int desiredTopBlockHeight = bb.min.getY() - 1;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                handleBorderBlock(world, x, z, desiredTopBlockHeight, desiredTopBlockHeight, getFillBlock(world, x, z, false), getFillBlock(world, x, z, true));
                if (desiredTopBlockHeight - 5 >= world.getMinBuildHeight()) {
                    world.setBlock(new BlockPos(x, desiredTopBlockHeight - 5, z), Blocks.COBBLESTONE.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void handleBorderBlock(ServerLevel world, int x, int z, int fillLevel, int cutLevel, BlockState fillBlock, BlockState topBlock) {
        int maxY = world.getMaxBuildHeight();
        int y = ValidationHelper.getTopFilledHeight(world, x, z, false, maxY);
        int topSolidY = ValidationHelper.getTopFilledHeight(world, x, z, true, maxY);
        if (y == ValidationHelper.UNLOADED_Y || topSolidY == ValidationHelper.UNLOADED_Y) {
            return;
        }
        if (y >= cutLevel) {
            for (int py = y; py > Math.min(topSolidY, cutLevel); py--) {
                handleClearing(world, new BlockPos(x, py, z));
            }
            if (topSolidY > cutLevel) {
                world.setBlock(new BlockPos(x, cutLevel, z), topBlock, 3);
            }
        }
        if (topSolidY <= fillLevel) {
            for (int py = Math.max(topSolidY + 1, world.getMinBuildHeight()); py < fillLevel; py++) {
                world.setBlock(new BlockPos(x, py, z), fillBlock, 3);
            }
            if (fillLevel >= world.getMinBuildHeight() && fillLevel < world.getMaxBuildHeight()) {
                world.setBlock(new BlockPos(x, fillLevel, z), topBlock, 3);
            }
        }
    }

    private static void handleClearing(ServerLevel world, BlockPos clearPos) {
        BlockState state = world.getBlockState(clearPos);
        if (state.isAir()) {
            return;
        }
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) {
            TreeClearHelper.clearTree(world, clearPos,
                    clearPos.offset(-CLEAR_TREE_MAX_BORDER_DISTANCE, 0, -CLEAR_TREE_MAX_BORDER_DISTANCE),
                    clearPos.offset(CLEAR_TREE_MAX_BORDER_DISTANCE, 0, CLEAR_TREE_MAX_BORDER_DISTANCE));
            return;
        }
        world.setBlock(clearPos, Blocks.AIR.defaultBlockState(), 3);
    }

    private static BlockState getFillBlock(ServerLevel world, int x, int z, boolean surface) {
        return surface ? ValidationHelper.getTopBlockState(world, x, z) : ValidationHelper.getFillerBlockState(world, x, z);
    }
}
