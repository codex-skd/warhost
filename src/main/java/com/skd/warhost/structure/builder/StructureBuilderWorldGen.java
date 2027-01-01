package com.skd.warhost.structure.builder;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * World-gen variant of the regular builder. It only adds the original pre/post generation hooks
 * and uses the face-aware placement of {@link StructureBuildTask}; block conversion and tile data
 * application stay in the shared builder code.
 */
public final class StructureBuilderWorldGen {
    private final Level world;
    private final StructureTemplate template;
    private final Direction face;
    private final BlockPos buildPos;
    private final BlockPos buildOrigin;
    private final StructureBB bb;

    public StructureBuilderWorldGen(Level world, StructureTemplate template, Direction face, BlockPos pos) {
        this(world, template, face, pos, new StructureBB(pos, face, template.getSize(), template.getOffset()));
    }

    public StructureBuilderWorldGen(Level world, StructureTemplate template, Direction face, BlockPos pos, StructureBB bb) {
        this.world = world;
        this.template = template;
        this.face = face;
        this.buildPos = pos;
        this.bb = bb;
        // The original builder passes the adjusted build key (not the BB min corner) to pre/post generation.
        this.buildOrigin = pos;
    }

    public void instantConstruction() {
        template.getValidationSettings().preGeneration(world, buildOrigin, face, template, bb);
        new StructureBuilder(world, template, face, buildOrigin, bb).instantConstruction();
        template.getValidationSettings().postGeneration(world, buildOrigin, bb, template);
    }

    public StructureTemplate getTemplate() {
        return template;
    }

    public StructureBB getBoundingBox() {
        return bb;
    }

    public Direction getBuildFace() {
        return face;
    }
}
