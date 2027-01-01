package com.skd.warhost.structure.validation.border;

import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.validation.ValidationHelper;
import com.skd.warhost.structure.validation.border.points.BorderPoint;
import com.skd.warhost.structure.validation.border.points.PointType;
import com.skd.warhost.structure.validation.border.points.SmoothingPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;

public class SmoothingMatrixBuilder {
    private final Level world;
    private final int borderSize;
    private final int groundY;
    private final SmoothingMatrix smoothingMatrix;
    private final Function<BlockPos, BlockState> getStructureBorderState;

    public SmoothingMatrixBuilder(Level world, StructureBB bb, int borderSize, int groundY, Function<BlockPos, BlockState> getStructureBorderState) {
        this.world = world;
        this.borderSize = borderSize;
        this.groundY = groundY;
        this.getStructureBorderState = getStructureBorderState;

        BorderMatrix borderMatrix = BorderMatrixCache.getBorderMatrix(bb.getXSize(), bb.getZSize(), borderSize);
        smoothingMatrix = new SmoothingMatrix(borderMatrix, bb.min, borderSize);

        convertPointsToSmoothingMatrix(this.groundY, borderMatrix, PointType.STRUCTURE_BORDER);
        convertPointsToSmoothingMatrix(0, borderMatrix, PointType.REFERENCE_POINT);
        convertPointsToSmoothingMatrix(0, borderMatrix, PointType.OUTER_BORDER);
        convertPointsToSmoothingMatrix(0, borderMatrix, PointType.SMOOTHED_BORDER);
    }

    private void convertPointsToSmoothingMatrix(int groundY, BorderMatrix borderMatrix, PointType type) {
        for (BorderPoint point : borderMatrix.getPointsOfType(type)) {
            SmoothingPoint smoothingPoint;
            if (type == PointType.SMOOTHED_BORDER) {
                smoothingPoint = addPoint(point.getX(), point.getZ(), PointType.SMOOTHED_BORDER,
                        (x, z) -> getYBelowFloatingIsland(getMinPos().getX() + x,
                                ValidationHelper.getTopFilledHeight(world, getMinPos().getX() + x, getMinPos().getZ() + z, false, world.getMaxBuildHeight()),
                                getMinPos().getZ() + z, false));
                BorderPoint outerBorder = point.getOuterBorderPoint();
                BorderPoint ref = point.getReferencePoint();
                Optional<SmoothingPoint> outerBorderPoint = smoothingMatrix.getPoint(outerBorder.getX(), outerBorder.getZ());
                Optional<SmoothingPoint> refPoint = smoothingMatrix.getPoint(ref.getX(), ref.getZ());
                if (outerBorderPoint.isPresent() && refPoint.isPresent()) {
                    smoothingPoint.setOuterBorderAndReferencePoint(outerBorderPoint.get(), refPoint.get());
                }
            } else {
                smoothingPoint = addPoint(point.getX(), point.getZ(), point.getType(), groundY);
            }
            if (type == PointType.OUTER_BORDER || type == PointType.SMOOTHED_BORDER) {
                BorderPoint borderPoint = point.getClosestBorderPoint();
                smoothingMatrix.getPoint(borderPoint.getX(), borderPoint.getZ()).ifPresent(p -> {
                    smoothingPoint.setStructureBorder(p, point.getStructureBorderDistance());
                    if (type == PointType.OUTER_BORDER) {
                        smoothingPoint.setWaterLevel(getWaterLevel(smoothingPoint.getWorldPos()));
                    }
                });
            }
        }
    }

    private int getWaterLevel(BlockPos worldPos) {
        BlockPos tempPos = worldPos.above();
        while (tempPos.getY() <= groundY && ValidationHelper.isChunkLoaded(world, tempPos.getX(), tempPos.getZ())
                && ValidationHelper.isWaterMaterial(world.getBlockState(tempPos))) {
            tempPos = tempPos.above();
        }
        tempPos = tempPos.below();

        return tempPos.getY() > worldPos.getY() ? tempPos.getY() : 0;
    }

    public SmoothingMatrix build() {
        calculateNewYLevelsAndBlocks();
        processSmoothing();

        return smoothingMatrix;
    }

    private void processSmoothing() {
        for (SmoothingPoint point : smoothingMatrix.getPointsOfType(PointType.SMOOTHED_BORDER)) {
            int totalY = point.getSmoothedPos().getY();
            BlockPos currentPos = point.getSmoothedPos();
            HorizontalCoords current = new HorizontalCoords(point.getX(), point.getZ());
            for (HorizontalCoords adjacent : HorizontalCoords.ADJACENT_OFFSETS) {
                Optional<SmoothingPoint> adjacentPoint = smoothingMatrix.getPoint(current.add(adjacent));
                if (adjacentPoint.isPresent()) {
                    totalY += adjacentPoint.get().getSmoothedPos().getY();
                }
            }
            int averageY = Math.round(totalY / 5f);
            if (currentPos.getY() != averageY) {
                point.setSmoothedPos(new BlockPos(currentPos.getX(), averageY, currentPos.getZ()));
            }
        }
    }

    private void calculateNewYLevelsAndBlocks() {
        for (SmoothingPoint pointToSmooth : smoothingMatrix.getPointsOfType(PointType.SMOOTHED_BORDER)) {
            SmoothingPoint referencePoint = pointToSmooth.getReferencePoint();
            SmoothingPoint outerBorderPoint = pointToSmooth.getOuterBorderPoint();
            double outerDistToStructure = outerBorderPoint.getStructureBorderDistance();
            int structureBorderY = outerBorderPoint.getClosestBorderPoint().getWorldPos().getY();
            int yDiff = outerBorderPoint.getWorldPos().getY() - structureBorderY;
            boolean steepFormula = yDiff >= 0 ? referencePoint.getWorldPos().getY() - outerBorderPoint.getWorldPos().getY() > 2 : referencePoint.getWorldPos().getY() - outerBorderPoint.getWorldPos().getY() < -2;
            double pointDist = pointToSmooth.getStructureBorderDistance();
            if (steepFormula) {
                double ratio = pointDist / outerDistToStructure;
                setNewSmoothedY(pointToSmooth, structureBorderY + (int) Math.round(yDiff * ratio * ratio));
            } else {
                double halfDist = outerDistToStructure / 2;
                int halfYDiff = yDiff / 2;
                if (pointDist <= halfDist) {
                    double ratio = pointDist / halfDist;
                    setNewSmoothedY(pointToSmooth, structureBorderY + (int) Math.round(halfYDiff * ratio * ratio));
                } else {
                    double ratio = (outerDistToStructure - pointDist) / halfDist;
                    setNewSmoothedY(pointToSmooth, outerBorderPoint.getWorldPos().getY() - (int) Math.round(halfYDiff * ratio * ratio));
                }
            }
            setBlockStateForPoint(outerBorderPoint, outerDistToStructure, yDiff, pointToSmooth, pointDist);
        }
    }

    private void setBlockStateForPoint(SmoothingPoint outerBorderPoint, double outerDistToStructure, int yDiff, SmoothingPoint pointToSmooth, double pointDist) {
        if (!pointToSmooth.getClosestBorderPoint().useStateForBlending()) {
            pointToSmooth.setBlockState(outerBorderPoint.getBlockState());
            return;
        }

        if (Math.round(yDiff / outerDistToStructure) < 2) {
            pointToSmooth.setBlockState(
                    world.getRandom().nextDouble() > pointDist / outerDistToStructure ? pointToSmooth.getClosestBorderPoint().getBlockState() : outerBorderPoint.getBlockState());
        } else {
            pointToSmooth.setBlockState(ValidationHelper.getTopBlockState(world, pointToSmooth.getWorldPos().getX(), pointToSmooth.getWorldPos().getZ()));
        }
    }

    private void setNewSmoothedY(SmoothingPoint pointToSmooth, int newY) {
        pointToSmooth.setSmoothedPos(new BlockPos(pointToSmooth.getWorldPos().getX(), newY, pointToSmooth.getWorldPos().getZ()));
    }

    private SmoothingPoint addPoint(int x, int z, PointType type, int yLevel) {
        return addPoint(x, z, type, (xCoord, zCoord) -> getY(xCoord, zCoord, yLevel));
    }

    private SmoothingPoint addPoint(int x, int z, PointType type, IntBinaryOperator getY) {
        BlockPos pos = new BlockPos(getMinPos().getX() + x, getY.applyAsInt(x, z), getMinPos().getZ() + z);
        Optional<BlockState> state = getPointBlockState(pos, type);
        return state.map(blockState -> smoothingMatrix.addPoint(x, z, pos, type, blockState))
                .orElseGet(() -> smoothingMatrix.addPoint(x, z, pos, type));
    }

    private int getY(int x, int z, int yLevel) {
        int y = yLevel;
        if (yLevel == 0) {
            y = ValidationHelper.getTargetY(world, getMinPos().getX() + x, getMinPos().getZ() + z, true);
            if (y == ValidationHelper.UNLOADED_Y) {
                y = groundY;
            }
            y = getYBelowFloatingIsland(getMinPos().getX() + x, y, getMinPos().getZ() + z);
        }
        return y;
    }

    private BlockPos getMinPos() {
        return smoothingMatrix.getMinPos();
    }

    private static final Set<net.minecraft.world.level.block.Block> STRUCTURE_BORDER_BLOCK_WHITELIST = Set.of(
            Blocks.STONE,
            Blocks.GRAVEL,
            Blocks.DIRT,
            Blocks.GRASS_BLOCK,
            Blocks.SAND,
            Blocks.SANDSTONE,
            Blocks.COBBLESTONE,
            Blocks.MOSSY_COBBLESTONE,
            Blocks.OBSIDIAN,
            Blocks.SNOW_BLOCK,
            Blocks.NETHERRACK,
            Blocks.SOUL_SAND,
            Blocks.MYCELIUM,
            Blocks.END_STONE,
            Blocks.TERRACOTTA,
            Blocks.CLAY,
            Blocks.DIRT_PATH,
            Blocks.PACKED_ICE,
            Blocks.WATER,
            Blocks.LAVA,
            Blocks.RED_SANDSTONE
    );

    private static boolean isStructureBorderBlock(BlockState state) {
        return STRUCTURE_BORDER_BLOCK_WHITELIST.contains(state.getBlock())
                || state.is(BlockTags.ICE)
                || state.is(BlockTags.TERRACOTTA);
    }

    private Optional<BlockState> getPointBlockState(BlockPos pos, PointType type) {
        BlockState state = type == PointType.STRUCTURE_BORDER ? getStructureBorderState.apply(pos) : ValidationHelper.getBlockState(world, pos);
        if (state == null) {
            return Optional.empty();
        }
        if (type == PointType.STRUCTURE_BORDER && !isStructureBorderBlock(state)) {
            return Optional.empty();
        }
        return Optional.of(state);
    }

    private int getYBelowFloatingIsland(int x, int y, int z) {
        return getYBelowFloatingIsland(x, y, z, true);
    }

    private int getYBelowFloatingIsland(int x, int y, int z, boolean useSkippables) {
        if (y == ValidationHelper.UNLOADED_Y) {
            return groundY;
        }
        if (y - groundY > borderSize) {
            // try restarting search in between groundY and found Y
            int startAtY = groundY + ((y - groundY) / 2);
            int newY = useSkippables ? ValidationHelper.getTargetY(world, x, z, true, startAtY) :
                    ValidationHelper.getTopFilledHeight(world, x, z, false, startAtY);
            if (newY == ValidationHelper.UNLOADED_Y) {
                return groundY;
            }
            if (newY != startAtY) {
                return newY;
            }
        }
        return y;
    }
}
