package com.skd.warhost.structure.template.build;

import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * Compatibility wrapper kept for the original package layout. The actual world-gen placement
 * implementation lives in {@link com.skd.warhost.structure.builder.StructureBuilderWorldGen}.
 */
public class StructureBuilderWorldGen {
    private final com.skd.warhost.structure.builder.StructureBuilderWorldGen delegate;

    public StructureBuilderWorldGen(ServerLevel level, StructureTemplate template, Direction face, BlockPos origin) {
        this.delegate = new com.skd.warhost.structure.builder.StructureBuilderWorldGen(level, template, face, origin);
    }

    public StructureBuilderWorldGen(ServerLevel level, StructureTemplate template, Direction face, BlockPos origin, StructureBB bb) {
        this.delegate = new com.skd.warhost.structure.builder.StructureBuilderWorldGen(level, template, face, origin, bb);
    }

    public StructureTemplate getTemplate() {
        return delegate.getTemplate();
    }

    public StructureBB getBoundingBox() {
        return delegate.getBoundingBox();
    }

    public void build() {
        delegate.instantConstruction();
    }
}
