package com.skd.warhost.structure.validation;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.validation.border.SmoothingMatrixBuilder;
import com.skd.warhost.structure.worldgen.WorldGenDetailedLogHelper;
import com.skd.warhost.structure.worldgen.WorldStructureGenerator;
import com.skd.warhost.structure.worldgen.stats.PlacementRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StructureValidatorGround extends StructureValidator {
    StructureValidatorGround() {
        super(StructureValidationType.GROUND);
    }

    @Override
    public boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template) {
        if (!ValidationHelper.isChunkLoaded(level, x, z)) {
            WorldGenStatistics.addStructureValidationRejection(template.name, com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        BlockState state = level.getBlockState(new BlockPos(x, y - 1, z));
        if (!AWStructureStatics.isValidTargetBlock(state)) {
            WorldGenDetailedLogHelper.log("Rejecting due to target block mismatch of: {} at: {},{},{}",
                    () -> BuiltInRegistries.BLOCK.getKey(state.getBlock()), () -> x, () -> y, () -> z);
            return false;
        }
        return true;
    }

    @Override
    public boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isValidationAreaLoaded(level, bb, getBorderSize(), template.name)) {
            return false;
        }

        if (y - template.getOffset().getY() <= level.getMinBuildHeight()) {
            WorldGenStatistics.addStructurePlacementRejection(template.name, PlacementRejectionReason.TOO_SHALLOW_GROUND);
            WorldGenDetailedLogHelper.log("Ground isn't deep enough for the structure \"{}\" required: {}, found: {}",
                    () -> template.name, () -> Math.abs(bb.min.getY()), () -> y);
            return false;
        }

        if (y < getMinGenerationHeight() || y > getMaxGenerationHeight()) {
            WorldGenStatistics.addStructurePlacementRejection(template.name, PlacementRejectionReason.NOT_WITHIN_Y_LIMIT);
            WorldGenDetailedLogHelper.log("Structure \"{}\" isn't within required Y level bounds of min {} and max {}",
                    () -> template.name, this::getMinGenerationHeight, this::getMaxGenerationHeight);
            return false;
        }

        int minY = getMinY(template, bb);
        int maxY = getMaxY(template, bb);
        boolean ret = validateBorderBlocks(level, bb, minY, maxY, false);
        if (!ret) {
            WorldGenStatistics.addStructurePlacementRejection(template.name, PlacementRejectionReason.INVALID_BORDER_HEIGHT_OR_BIOME);
        }
        return ret;
    }

    @Override
    public void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb) {
        if (!isPreserveBlocks()) {
            smoothoutBorder(level, bb, face, template);
            clearAboveBB(level, template, bb);
            prePlacementUnderfill(level, bb);
        }
    }

    private void smoothoutBorder(Level level, StructureBB bb, Direction face, StructureTemplate template) {
        int borderSize = getBorderSize();
        int turns = (face.get2DDataValue() + 2) % 4;

        if (borderSize > 0) {
            new SmoothingMatrixBuilder(level, bb, borderSize, bb.min.getY() + template.getOffset().getY() - 1,
                    p -> getStateFromTemplate(template, bb, turns, p)).build()
                    .apply(level, pos -> handleClearAction(level, pos, template, bb));
        }
    }

    private BlockState getStateFromTemplate(StructureTemplate template, StructureBB bb, int turns, BlockPos pos) {
        int xSize = turns % 2 == 0 ? template.getSize().getX() : template.getSize().getZ();
        int zSize = turns % 2 == 0 ? template.getSize().getZ() : template.getSize().getX();

        BlockPos templatePos = BlockTools.rotateInArea(pos.offset(-bb.min.getX(), -bb.min.getY(), -bb.min.getZ()), xSize, zSize, -turns);
        BlockState state = getTemplateState(template, templatePos);
        return state == null ? Blocks.DIRT.defaultBlockState() : BlockTools.rotateFacing(state, turns);
    }

    private BlockState getTemplateState(StructureTemplate template, BlockPos pos) {
        short[] data = template.getTemplateData();
        if (data == null) {
            return null;
        }
        int index = (pos.getY() * template.getSize().getX() * template.getSize().getZ())
                + (pos.getZ() * template.getSize().getX()) + pos.getX();
        if (index < 0 || index >= data.length) {
            return null;
        }
        int ruleId = data[index];
        String blockName = template.getBlockRules().get(ruleId);
        if (blockName == null) {
            return null;
        }
        String ruleData = template.getBlockRuleData().get(ruleId);
        return ruleData != null ? BlockStateConverter.convertFromRuleData(ruleData) : BlockStateConverter.convert(blockName, 0);
    }

    private void clearAboveBB(Level level, StructureTemplate template, StructureBB bb) {
        ValidationHelper.getAllInBoxTopDown(bb.min.offset(0, bb.max.getY() - bb.min.getY() + 1, 0), bb.max.offset(0, 50 + getMaxLeveling(), 0))
                .forEach(pos -> handleClearAction(level, pos, template, bb));
    }

    @Override
    public void postGeneration(Level level, BlockPos origin, StructureBB bb, StructureTemplate template) {
        if (ValidationHelper.canSnowAtBody(level, origin.above(), false)) {
            WorldStructureGenerator.sprinkleSnow(level, bb, getBorderSize());
        }
    }
}
