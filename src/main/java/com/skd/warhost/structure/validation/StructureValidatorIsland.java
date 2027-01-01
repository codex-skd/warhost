package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class StructureValidatorIsland extends StructureValidator {
    public StructureValidatorIsland() {
        super(StructureValidationType.ISLAND);
    }

    @Override
    protected void setDefaultSettings(StructureTemplate template) {
        setMaxWaterDepth(template.getOffset().getY());
        setMinWaterDepth(getMaxWaterDepth() / 2);
    }

    private void setMinWaterDepth(int depth) {
        setMinWaterDepthProperty(depth);
    }

    private void setMaxWaterDepth(int depth) {
        setMaxWaterDepthProperty(depth);
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        int startY = y - 1;
        int targetY = ValidationHelper.getTargetY(level, x, z, true);
        if (targetY == ValidationHelper.UNLOADED_Y) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        y = targetY + 1;
        int water = startY - y + 1;
        return !(water < getMinWaterDepth() || water > getMaxWaterDepth());
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, getBorderSize(), template.name)) {
            return false;
        }
        int minY = y - getMaxWaterDepth();
        int maxY = y - getMinWaterDepth();
        return validateBorderBlocks(level, bb, minY, maxY, true);
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        prePlacementUnderfill(level, bb);
    }

    @Override
    public void handleClearAction(Level level, BlockPos pos, StructureTemplate template, StructureBB bb) {
        int maxWaterY = bb.min.getY() + template.getOffset().getY() - 1;
        if (pos.getY() <= maxWaterY) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
        } else {
            super.handleClearAction(level, pos, template, bb);
        }
    }
}
