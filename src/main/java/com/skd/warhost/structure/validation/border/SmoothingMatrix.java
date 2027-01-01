package com.skd.warhost.structure.validation.border;

import com.skd.warhost.structure.validation.ValidationHelper;
import com.skd.warhost.structure.validation.border.points.PointType;
import com.skd.warhost.structure.validation.border.points.SmoothingPoint;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public class SmoothingMatrix {
    private final SmoothingPoint[][] smoothingPoints;
    private final int fullXSize;
    private final int fullZSize;
    private final Map<PointType, Set<SmoothingPoint>> typePoints = new HashMap<>();
    private final BlockPos minPos;

    public SmoothingMatrix(BorderMatrix borderMatrix, BlockPos structureMinPos, int borderSize) {
        fullXSize = borderMatrix.getFullXSize();
        fullZSize = borderMatrix.getFullZSize();
        smoothingPoints = initMatrix(fullXSize, fullZSize);
        minPos = structureMinPos.offset(-borderSize - 2, 0, -borderSize - 2);
    }

    Optional<SmoothingPoint> getPoint(HorizontalCoords coords) {
        return getPoint(coords.getX(), coords.getZ());
    }

    public Optional<SmoothingPoint> getPoint(int x, int z) {
        if (smoothingPoints.length == 0 || x < 0 || x >= smoothingPoints.length || z < 0 || z >= smoothingPoints[0].length) {
            return Optional.empty();
        }

        return Optional.ofNullable(smoothingPoints[x][z]);
    }

    public boolean isEmpty(HorizontalCoords point) {
        return !getPoint(point).isPresent();
    }

    public SmoothingPoint addPoint(int x, int z, BlockPos pos, PointType type) {
        SmoothingPoint point = new SmoothingPoint(x, z, pos, type);
        addPoint(point);
        return point;
    }

    public SmoothingPoint addPoint(int x, int z, BlockPos pos, PointType type, BlockState state) {
        SmoothingPoint point = addPoint(x, z, pos, type);
        point.setBlockState(state);
        return point;
    }

    void addPoint(SmoothingPoint point) {
        smoothingPoints[point.getX()][point.getZ()] = point;
        addTypePoint(point.getType(), point);
    }

    private SmoothingPoint[][] initMatrix(int fullXSize, int fullZSize) {
        SmoothingPoint[][] ret = new SmoothingPoint[fullXSize][];

        for (int x = 0; x < fullXSize; x++) {
            ret[x] = new SmoothingPoint[fullZSize];
        }

        return ret;
    }

    private void addTypePoint(PointType type, SmoothingPoint point) {
        if (!typePoints.containsKey(type)) {
            typePoints.put(type, new HashSet<>());
        }
        typePoints.get(type).add(point);
    }

    public void apply(Level world, Consumer<BlockPos> handleClearing) {
        Set<SmoothingPoint> smoothedPoints = typePoints.get(PointType.SMOOTHED_BORDER);
        if (smoothedPoints == null) {
            return;
        }
        smoothedPoints.forEach(point -> levelTerrain(world, point, handleClearing));
        // 1.21 removed Biome#decorate; decoration is handled by the world-gen feature system.
        smoothedPoints.forEach(point -> {
            BlockPos posAbove = point.getSmoothedPos().above();
            if (ValidationHelper.canSnowAtBody(world, posAbove, true)) {
                world.setBlock(posAbove, Blocks.SNOW.defaultBlockState(), 2);
            }
        });
    }

    private void levelTerrain(Level world, SmoothingPoint point, Consumer<BlockPos> handleClearing) {
        BlockPos originalPos = point.getWorldPos();
        BlockPos smoothedPos = point.getSmoothedPos();

        int topNonWaterY = ValidationHelper.getTargetY(world, originalPos.getX(), originalPos.getZ(), true, originalPos.getY());
        if (topNonWaterY == ValidationHelper.UNLOADED_Y) {
            return;
        }
        int topOuterBorderWaterY = point.getOuterBorderPoint().getWaterLevel();

        if (originalPos.getY() == smoothedPos.getY() && topNonWaterY == originalPos.getY()) {
            return;
        }

        if (originalPos.getY() > smoothedPos.getY()) {
            if (smoothedPos.getY() < topOuterBorderWaterY) {
                for (int y = topOuterBorderWaterY; y >= smoothedPos.getY(); y--) {
                    world.setBlock(new BlockPos(smoothedPos.getX(), y, smoothedPos.getZ()), Blocks.WATER.defaultBlockState(), 2);
                }
            } else {
                for (int y = originalPos.getY(); y >= smoothedPos.getY(); y--) {
                    handleClearing.accept(new BlockPos(smoothedPos.getX(), y, smoothedPos.getZ()));
                }
            }
        }
        if (smoothedPos.getY() - topNonWaterY > 1) {
            BlockState fillerBlock = ValidationHelper.getFillerBlockState(world, originalPos.getX(), originalPos.getZ());
            for (int y = topNonWaterY + 1; y <= smoothedPos.getY() - 1; y++) {
                world.setBlock(new BlockPos(originalPos.getX(), y, originalPos.getZ()), fillerBlock, 2);
            }
        }
        if (point.getBlockState() != null) {
            world.setBlock(smoothedPos, point.getBlockState(), 2);
        }
    }

    public BlockPos getMinPos() {
        return minPos;
    }

    public Set<SmoothingPoint> getPointsOfType(PointType type) {
        return typePoints.get(type);
    }
}
