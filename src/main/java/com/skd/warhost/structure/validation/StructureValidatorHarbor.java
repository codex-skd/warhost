package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public class StructureValidatorHarbor extends StructureValidator {
    // The original assigns these through seemingly unrelated calls; keep that behaviour.
    private BlockPos testMin = BlockPos.ZERO;
    private BlockPos testMax = BlockPos.ZERO;

    private final Set<Block> validTargetBlocks = Set.of(
            Blocks.DIRT,
            Blocks.GRASS_BLOCK,
            Blocks.STONE,
            Blocks.SAND,
            Blocks.GRAVEL,
            Blocks.SANDSTONE,
            Blocks.CLAY,
            Blocks.IRON_ORE,
            Blocks.COAL_ORE
    );

    public StructureValidatorHarbor() {
        super(StructureValidationType.HARBOR);
    }

    @Override
    protected void setDefaultSettings(StructureTemplate template) {
        // noop
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        /*
         * Test that the front target position is a valid block, then test the back target position
         * to ensure that it has water at the same level or at an acceptable level difference.
         */
        if (!ValidationHelper.isChunkLoaded(level, x, z)) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        BlockState state = level.getBlockState(new BlockPos(x, y - 1, z));
        if (validTargetBlocks.contains(state.getBlock())) {
            testMin = new BlockPos(x, y, z).relative(face, template.getOffset().getZ());
            int by = ValidationHelper.getTargetY(level, testMin.getX(), testMin.getZ(), false);
            if (by == ValidationHelper.UNLOADED_Y) {
                WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
                return false;
            }
            if (y - by > getMaxFill()) {
                return false;
            }
            state = level.getBlockState(new BlockPos(testMin.getX(), by, testMin.getZ()));
            return ValidationHelper.isWater(state);
        }
        return false;
    }

    @Override
    public int getAdjustedSpawnY(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        testMin = new BlockPos(x, y, z).relative(face, template.getOffset().getZ());
        int targetY = ValidationHelper.getTargetY(level, testMin.getX(), testMin.getZ(), false);
        return targetY == ValidationHelper.UNLOADED_Y ? y : targetY + 1;
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, 0, template.name)) {
            return false;
        }
        int minY = getMinY(template, bb);
        int maxY = getMaxY(template, bb);
        StructureBB temp = bb.getFrontCorners(face, testMin, testMax);
        testMin = temp.min;
        testMax = temp.max;
        for (int bx = testMin.getX(); bx <= testMax.getX(); bx++) {
            for (int bz = testMin.getZ(); bz <= testMax.getZ(); bz++) {
                if (!validateBlockHeightTypeAndBiome(level, bx, bz, minY, maxY, false)) {
                    return false;
                }
            }
        }

        temp = bb.getRearCorners(face, testMin, testMax);
        testMin = temp.min;
        testMax = temp.max;
        for (int bx = testMin.getX(); bx <= testMax.getX(); bx++) {
            for (int bz = testMin.getZ(); bz <= testMax.getZ(); bz++) {
                if (!validateBlockHeightAndType(level, bx, bz, minY, maxY, false, ValidationHelper::isWater)) {
                    return false;
                }
            }
        }

        temp = bb.getRightCorners(face, testMin, testMax);
        testMin = temp.min;
        testMax = temp.max;
        for (int bx = testMin.getX(); bx <= testMax.getX(); bx++) {
            for (int bz = testMin.getZ(); bz <= testMax.getZ(); bz++) {
                if (!validateBlockHeightAndType(level, bx, bz, minY, maxY, false,
                        state -> AWStructureStatics.isValidTargetBlock(state) || ValidationHelper.isWater(state))) {
                    return false;
                }
            }
        }

        temp = bb.getLeftCorners(face, testMin, testMax);
        testMin = temp.min;
        testMax = temp.max;
        for (int bx = testMin.getX(); bx <= testMax.getX(); bx++) {
            for (int bz = testMin.getZ(); bz <= testMax.getZ(); bz++) {
                if (!validateBlockHeightAndType(level, bx, bz, minY, maxY, false,
                        state -> AWStructureStatics.isValidTargetBlock(state) || ValidationHelper.isWater(state))) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        prePlacementBorder(level, template, bb);
    }

    @Override
    public void handleClearAction(Level level, BlockPos pos, StructureTemplate template, StructureBB bb) {
        if (pos.getY() >= bb.min.getY() + template.getOffset().getY()) {
            super.handleClearAction(level, pos, template, bb);
        } else {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
        }
    }
}
