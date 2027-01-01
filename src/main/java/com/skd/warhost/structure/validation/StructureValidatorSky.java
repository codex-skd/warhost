package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class StructureValidatorSky extends StructureValidator {

    public StructureValidatorSky() {
        super(StructureValidationType.SKY);
    }

    @Override
    protected void setDefaultSettings(StructureTemplate template) {
        // noop
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        int remainingHeight = level.getMaxBuildHeight() - getMinFlyingHeight() - (template.getSize().getY() - template.getOffset().getY());
        return y < remainingHeight;
    }

    @Override
    public int getAdjustedSpawnY(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        int range = getMaxGenerationHeight() - getMinGenerationHeight() + 1;
        // 1.21: guard a non-positive template range instead of throwing from nextInt.
        return y + getMinFlyingHeight() + level.getRandom().nextInt(Math.max(1, range));
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, getBorderSize(), template.name)) {
            return false;
        }
        int maxY = getMinGenerationHeight() - getMinFlyingHeight();
        return validateBorderBlocks(level, bb, level.getMinBuildHeight(), maxY, false);
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        // noop
    }
}
