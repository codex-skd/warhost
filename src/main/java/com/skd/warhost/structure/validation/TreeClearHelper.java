package com.skd.warhost.structure.validation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Minimal port of the 1.12 DefaultTreeScanner (ALL_AROUND, max leaf distance 6) used by
 * StructureValidator.handleClearAction when a world-gen template removes a tree.
 */
public final class TreeClearHelper {
    private static final int MAX_TRUNK_DISTANCE = 1;
    private static final int MAX_LEAF_DISTANCE = 6;

    private TreeClearHelper() {
    }

    public static void clearTree(Level level, BlockPos pos, BlockPos minPos, BlockPos maxPos) {
        HorizontalBounds trunkBounds = new HorizontalBounds(pos);
        List<BlockPos> openList = new ArrayList<>();
        Set<BlockPos> alreadyScanned = new HashSet<>();
        List<BlockPos> trunkPositions = new ArrayList<>();
        List<BlockPos> leafPositions = new ArrayList<>();
        openList.add(pos);
        alreadyScanned.add(pos);
        trunkPositions.add(pos);

        while (!openList.isEmpty()) {
            BlockPos current = openList.remove(0);
            Set<BlockPos> toScan = new LinkedHashSet<>();
            for (BlockPos candidate : positionsAround(current)) {
                if (!alreadyScanned.contains(candidate)) {
                    toScan.add(candidate);
                }
            }
            Set<BlockPos> treeBlocks = new HashSet<>();
            for (BlockPos scanPos : toScan) {
                if (!isWithinHorizontalBounds(scanPos, minPos, maxPos)) {
                    continue;
                }
                BlockState state = ValidationHelper.getBlockState(level, scanPos);
                if (state == null) {
                    continue;
                }
                if (ValidationHelper.isLog(state)) {
                    trunkPositions.add(0, scanPos);
                    treeBlocks.add(scanPos);
                    if (trunkBounds.distanceTo(scanPos) <= MAX_TRUNK_DISTANCE) {
                        trunkBounds.include(scanPos);
                    }
                } else if (ValidationHelper.isLeaves(state) && trunkBounds.distanceTo(scanPos) <= MAX_LEAF_DISTANCE) {
                    leafPositions.add(0, scanPos);
                    treeBlocks.add(scanPos);
                }
            }
            openList.addAll(treeBlocks);
            alreadyScanned.addAll(toScan);
        }

        for (BlockPos leafPos : leafPositions) {
            level.setBlock(leafPos, Blocks.AIR.defaultBlockState(), 2);
        }
        for (BlockPos trunkPos : trunkPositions) {
            level.setBlock(trunkPos, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static Iterable<BlockPos> positionsAround(BlockPos current) {
        List<BlockPos> positions = new ArrayList<>(27);
        int minX = current.getX() - 1;
        int minY = current.getY() - 1;
        int minZ = current.getZ() - 1;
        int maxX = current.getX() + 1;
        int maxY = current.getY() + 1;
        int maxZ = current.getZ() + 1;
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    positions.add(new BlockPos(x, y, z));
                }
            }
        }
        return positions;
    }

    private static boolean isWithinHorizontalBounds(BlockPos test, BlockPos minPos, BlockPos maxPos) {
        return test.getX() >= minPos.getX() && test.getX() <= maxPos.getX()
                && test.getZ() >= minPos.getZ() && test.getZ() <= maxPos.getZ();
    }

    private static final class HorizontalBounds {
        private int minX;
        private int minZ;
        private int maxX;
        private int maxZ;

        private HorizontalBounds(BlockPos pos) {
            minX = pos.getX();
            maxX = pos.getX();
            minZ = pos.getZ();
            maxZ = pos.getZ();
        }

        private void include(BlockPos pos) {
            this.minX = Math.min(this.minX, pos.getX());
            this.minZ = Math.min(this.minZ, pos.getZ());
            this.maxX = Math.max(this.maxX, pos.getX());
            this.maxZ = Math.max(this.maxZ, pos.getZ());
        }

        private int distanceTo(BlockPos pos) {
            int xDistance = pos.getX() > minX && pos.getX() < maxX ? 0 : Math.min(Math.abs(pos.getX() - minX), Math.abs(pos.getX() - maxX));
            int zDistance = pos.getZ() > minZ && pos.getZ() < maxZ ? 0 : Math.min(Math.abs(pos.getZ() - minZ), Math.abs(pos.getZ() - maxZ));

            return Math.max(xDistance, zDistance);
        }
    }
}
