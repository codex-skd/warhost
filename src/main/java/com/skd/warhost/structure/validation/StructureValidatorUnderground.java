package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class StructureValidatorUnderground extends StructureValidator {

    public StructureValidatorUnderground() {
        super(StructureValidationType.UNDERGROUND);
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        int tHeight = template.getSize().getY() - template.getOffset().getY();
        int low = getMinGenerationDepth() + tHeight + getMinOverfill();
        int targetY = ValidationHelper.getTargetY(level, x, z, true);
        if (targetY == ValidationHelper.UNLOADED_Y) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        return targetY > low;
    }

    @Override
    public int getAdjustedSpawnY(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        int range = getMaxGenerationDepth() - getMinGenerationDepth() + 1;
        int tHeight = template.getSize().getY() - template.getOffset().getY();
        int targetY = ValidationHelper.getTargetY(level, x, z, true);
        if (targetY == ValidationHelper.UNLOADED_Y) {
            return y;
        }
        // 1.21: guard a non-positive template range instead of throwing from nextInt.
        return targetY - getMinOverfill() - level.getRandom().nextInt(Math.max(1, range)) - tHeight;
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, 0, template.name)) {
            return false;
        }
        int minY = bb.min.getY() + template.getOffset().getY() + getMinOverfill();
        int topBlockY;
        for (int bx = bb.min.getX(); bx <= bb.max.getX(); bx++) {
            for (int bz = bb.min.getZ(); bz <= bb.max.getZ(); bz++) {
                topBlockY = ValidationHelper.getTargetY(level, bx, bz, true);
                if (topBlockY == ValidationHelper.UNLOADED_Y || topBlockY <= minY) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        // noop
    }
}
