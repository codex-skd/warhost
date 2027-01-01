package com.skd.warhost.structure.builder;

import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * Queue entry used by {@link StructureBuildManager}. It is the ticked builder with the constructors
 * the port used before this step, so existing callers keep working unchanged.
 */
public final class StructureBuildTask extends StructureBuilderTicked {
    private final int blocksPerTick;

    public StructureBuildTask(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick) {
        this(level, origin, template, blocksPerTick, 0);
    }

    public StructureBuildTask(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick, int turns) {
        super(level, template, turns, legacyBoundingBox(origin, template));
        this.blocksPerTick = Math.max(1, blocksPerTick);
    }

    public StructureBuildTask(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick, Direction face) {
        this(level, origin, template, blocksPerTick, face, true);
    }

    public StructureBuildTask(Level level, BlockPos origin, StructureTemplate template, int blocksPerTick, Direction face, boolean worldGen) {
        super(level, template, face, origin);
        this.blocksPerTick = Math.max(1, blocksPerTick);
    }

    public StructureBuildTask(Level level, StructureTemplate template, int blocksPerTick, Direction face, boolean worldGen, StructureBB bb) {
        super(level, template, face, bb.min, bb);
        this.blocksPerTick = Math.max(1, blocksPerTick);
    }

    public StructureBuildTask(Level level, StructureTemplate template, int blocksPerTick, int turns, StructureBB bb) {
        super(level, template, turns, bb);
        this.blocksPerTick = Math.max(1, blocksPerTick);
    }

    private static StructureBB legacyBoundingBox(BlockPos origin, StructureTemplate template) {
        BlockPos min = origin.offset(-template.offsetX, -template.offsetY, -template.offsetZ);
        BlockPos max = min.offset(template.sizeX - 1, template.sizeY - 1, template.sizeZ - 1);
        return new StructureBB(min, max);
    }

    @Override
    public void tick() {
        super.tick();
        if (isFinished()) {
            BlockStateConverter.logAirFallbackSummary();
        }
    }

    public void buildAll() {
        while (!isFinished()) {
            tick();
        }
    }

    public int getBlocksPerTick() {
        return blocksPerTick;
    }
}
