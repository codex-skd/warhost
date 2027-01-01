package com.skd.warhost.core.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class BlockFinder {
    private final Level world;
    private final Predicate<BlockState> matcher;
    private final List<BlockPos> positions;

    public BlockFinder(Level worldIn, Block type, int meta, int size) {
        // 1.21 has no metadata; the block type is the only discriminator.
        this(worldIn, state -> state.getBlock() == type, size);
    }

    public BlockFinder(Level worldIn, Predicate<BlockState> matcher, int size) {
        this.world = worldIn;
        this.matcher = matcher;
        this.positions = new ArrayList<>(size);
    }

    public Pair<BlockPos, BlockPos> cross(BlockPos initial) {
        List<BlockPos> allConnected = getAllConnectedBlocks(initial);

        int minX = initial.getX();
        int maxX = initial.getX();
        int minY = initial.getY();
        int maxY = initial.getY();
        int minZ = initial.getZ();
        int maxZ = initial.getZ();

        for (BlockPos pos : allConnected) {
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        return Pair.of(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
    }

    public boolean box(Pair<BlockPos, BlockPos> corners) {
        for (int x = corners.getFirst().getX(); x <= corners.getSecond().getX(); x++) {
            for (int y = corners.getFirst().getY(); y <= corners.getSecond().getY(); y++) {
                for (int z = corners.getFirst().getZ(); z <= corners.getSecond().getZ(); z++) {
                    BlockPos temp = new BlockPos(x, y, z);
                    if (!positions.contains(temp)) {
                        if (isTypeAt(temp)) {
                            positions.add(temp);
                        } else {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    public void connect(BlockPos corner, BlockPos limit) {
        for (int i = 0; i < limit.getX(); i++) {
            for (int j = 0; j < limit.getY(); j++) {
                for (int k = 0; k < limit.getZ(); k++) {
                    BlockPos temp = corner.offset(i, j, k);
                    if (!positions.contains(temp) && isTypeAt(temp)) {
                        positions.add(temp);
                    }
                }
            }
        }
    }

    private boolean isTypeAt(BlockPos pos) {
        return matcher.test(world.getBlockState(pos));
    }

    public List<BlockPos> getPositions() {
        return positions;
    }

    public List<BlockPos> getAllConnectedBlocks(BlockPos initialPos) {
        int maxRadius = 20;
        List<BlockPos> connectedBlocks = new ArrayList<>();
        Set<BlockPos> searchedPositions = new LinkedHashSet<>();

        connectedBlocks.add(initialPos);
        searchedPositions.add(initialPos);

        getConnectedBlocks(maxRadius, connectedBlocks, searchedPositions, initialPos, initialPos);

        return connectedBlocks;
    }

    private void getConnectedBlocks(int maxRadius, List<BlockPos> connectedBlocks, Set<BlockPos> searchedPositions, BlockPos currentPos, BlockPos initialPos) {
        if (currentPos.distSqr(initialPos) < (double) maxRadius * maxRadius) {
            for (Direction facing : Direction.values()) {
                BlockPos offsetPos = currentPos.relative(facing);
                if (!searchedPositions.contains(offsetPos) && isTypeAt(offsetPos)) {
                    connectedBlocks.add(offsetPos);
                    searchedPositions.add(offsetPos);
                    getConnectedBlocks(maxRadius, connectedBlocks, searchedPositions, offsetPos, initialPos);
                }
            }
        }
    }
}
