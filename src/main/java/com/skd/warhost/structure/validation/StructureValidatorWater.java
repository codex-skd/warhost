package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StructureValidatorWater extends StructureValidator {

    public StructureValidatorWater() {
        super(StructureValidationType.WATER);
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        if (!ValidationHelper.isChunkLoaded(level, x, z)) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        BlockState state = level.getBlockState(new BlockPos(x, y - 1, z));
        return ValidationHelper.isWater(state);
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, getBorderSize(), template.name)) {
            return false;
        }
        int minY = getMinY(template, bb);
        return validateBorderBlocks(level, bb, level.getMinBuildHeight(), minY, true);
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        // noop
    }

    @Override
    public void handleClearAction(Level level, BlockPos pos, StructureTemplate template, StructureBB bb) {
        if (pos.getY() < bb.min.getY() + template.getOffset().getY()) {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
        } else {
            super.handleClearAction(level, pos, template, bb);
        }
    }
}
