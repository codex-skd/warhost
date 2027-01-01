package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class StructureValidatorUnderwater extends StructureValidator {

    public StructureValidatorUnderwater() {
        super(StructureValidationType.UNDERWATER);
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        int startY = y;
        int targetY = ValidationHelper.getTargetY(level, x, z, true);
        if (targetY == ValidationHelper.UNLOADED_Y) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        y = targetY + 1;
        int water = startY - y;
        return !(water < getMinWaterDepth() || water > getMaxWaterDepth());
    }

    @Override
    public int getAdjustedSpawnY(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        int targetY = ValidationHelper.getTargetY(level, x, z, true);
        return targetY == ValidationHelper.UNLOADED_Y ? y : targetY + 1;
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, getBorderSize(), template.name)) {
            return false;
        }
        int minY = getMinY(template, bb);
        int maxY = getMaxY(template, bb);
        return validateBorderBlocks(level, bb, minY, maxY, true);
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        prePlacementBorder(level, template, bb);
        prePlacementUnderfill(level, bb);
    }

    @Override
    public void handleClearAction(Level level, BlockPos pos, StructureTemplate template, StructureBB bb) {
        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
    }
}
