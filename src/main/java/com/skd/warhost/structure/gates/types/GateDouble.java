package com.skd.warhost.structure.gates.types;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.entity.EntityGate;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.AABB;

/** Double gate: two halves opening from the centre (1.12 GateDouble). */
public class GateDouble extends Gate {
    public GateDouble(int id, String textureLocation, SoundEvent moveSound, SoundEvent hurtSound, SoundEvent breakSound, int maxHealth) {
        super(id, textureLocation, moveSound, hurtSound, breakSound, maxHealth);
    }

    @Override
    public void setInitialBounds(EntityGate gate, BlockPos pos1, BlockPos pos2) {
        BlockPos min = BlockTools.getMin(pos1, pos2);
        BlockPos max = BlockTools.getMax(pos1, pos2);
        boolean wideOnXAxis = min.getX() != max.getX();
        float width = wideOnXAxis ? max.getX() - min.getX() + 1 : max.getZ() - min.getZ() + 1;
        float xOffset = wideOnXAxis ? width * 0.5f : 0.5f;
        float zOffset = wideOnXAxis ? 0.5f : width * 0.5f;
        gate.setPositions(pos1, pos2);
        gate.setRenderBoundingBox(getRenderBoundingBox(gate, min, max));
        gate.edgeMax = width * 0.5f;
        gate.setPos(min.getX() + xOffset, min.getY(), min.getZ() + zOffset);
    }

    @Override
    protected AABB getRenderBoundingBox(EntityGate gate, BlockPos min, BlockPos max) {
        return getSlidRenderBoundingBox(gate, min, max, 1d);
    }
}
