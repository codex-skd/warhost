package com.skd.warhost.structure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FloodFillPathfinder {
    private final int maxDist = 40;
    private final Level world;
    private final BlockPos startingPos;
    private final Block block;
    private final BlockState targetState;
    private final boolean searchUpwards;
    private final boolean searchDownwards;

    private final List<BlockPos> openList = new ArrayList<>();
    private final Set<BlockPos> closedList = new HashSet<>();
    private final Set<BlockPos> neighborCache = new HashSet<>();
    private final Set<BlockPos> returnSet = new HashSet<>();

    public FloodFillPathfinder(Level world, BlockPos startingPos, Block block, BlockState targetState, boolean up, boolean down) {
        this.world = world;
        this.startingPos = startingPos;
        this.block = block;
        this.targetState = targetState;
        this.searchUpwards = up;
        this.searchDownwards = down;
    }

    public Set<BlockPos> doFloodFill() {
        openList.add(startingPos);
        while (!openList.isEmpty()) {
            BlockPos pos = openList.remove(0);
            returnSet.add(pos);
            addNeighbors(pos);
            for (BlockPos p1 : neighborCache) {
                if (returnSet.contains(p1) || closedList.contains(p1) || openList.contains(p1)) {
                    continue;
                }
                if (isValidPosition(p1)) {
                    openList.add(p1);
                }
            }
            neighborCache.clear();
        }
        return returnSet;
    }

    private boolean isValidPosition(BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return isWithinDist(pos) && state.getBlock() == block && state.equals(targetState);
    }

    private boolean isWithinDist(BlockPos pos) {
        return pos.getX() >= startingPos.getX() - maxDist && pos.getX() <= startingPos.getX() + maxDist
                && pos.getY() >= startingPos.getY() - maxDist && pos.getY() <= startingPos.getY() + maxDist
                && pos.getZ() >= startingPos.getZ() - maxDist && pos.getZ() <= startingPos.getZ() + maxDist;
    }

    private void addNeighbors(BlockPos pos) {
        neighborCache.add(pos.offset(-1, 0, 0));
        neighborCache.add(pos.offset(1, 0, 0));
        neighborCache.add(pos.offset(0, 0, -1));
        neighborCache.add(pos.offset(0, 0, 1));
        if (searchUpwards) {
            neighborCache.add(pos.offset(-1, 1, 0));
            neighborCache.add(pos.offset(1, 1, 0));
            neighborCache.add(pos.offset(0, 1, -1));
            neighborCache.add(pos.offset(0, 1, 1));
        }
        if (searchDownwards) {
            neighborCache.add(pos.offset(-1, -1, 0));
            neighborCache.add(pos.offset(1, -1, 0));
            neighborCache.add(pos.offset(0, -1, -1));
            neighborCache.add(pos.offset(0, -1, 1));
        }
    }
}
