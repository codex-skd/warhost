package com.skd.warhost.structure.gates.types;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.init.AWStructureBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/** Drawbridge that rotates around its base (1.12 GateRotatingBridge). */
public class GateRotatingBridge extends Gate {
    public GateRotatingBridge(int id, String textureLocation, SoundEvent moveSound, SoundEvent hurtSound, SoundEvent breakSound, int maxHealth) {
        super(id, textureLocation, moveSound, hurtSound, breakSound, maxHealth);
        setName("gateDrawbridge");
        this.moveSpeed = 1.f;
        this.canSoldierInteract = false;
        setVariant(Variant.WOOD_ROTATING);
    }

    @Override
    public void setCollisionBoundingBox(EntityGate gate) {
        if (gate.pos1 == null || gate.pos2 == null) {
            return;
        }
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        updateRenderBoundingBox(gate);
        if (gate.edgePosition == 0) {
            gate.setBoundingBox(new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1));
        } else {
            int heightAdj = max.getY() - min.getY();
            BlockPos pos3 = max.above(-heightAdj).relative(gate.gateOrientation, heightAdj);
            BlockPos newMin = BlockTools.getMin(min, pos3);
            BlockPos newMax = BlockTools.getMax(min, pos3);
            gate.setBoundingBox(new AABB(newMin.getX(), newMin.getY(), newMin.getZ(), newMax.getX() + 1, newMax.getY() + 1, newMax.getZ() + 1));
        }
    }

    @Override
    public boolean canActivate(EntityGate gate, boolean open) {
        if (gate.pos1 == null || gate.pos2 == null) {
            return false;
        }
        if (!open) {
            return true;
        }
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        int heightAdj = max.getY() - min.getY();
        BlockPos pos3 = max.above(-heightAdj).relative(gate.gateOrientation, heightAdj);
        BlockPos checkMin = BlockTools.getMin(min, pos3);
        BlockPos checkMax = BlockTools.getMax(min, pos3);
        for (BlockPos pos : BlockPos.betweenClosed(checkMin, checkMax)) {
            if (!gate.level().isEmptyBlock(pos) && !gate.level().getBlockState(pos).is(AWStructureBlocks.GATE_PROXY.get())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setInitialBounds(EntityGate gate, BlockPos pos1, BlockPos pos2) {
        BlockPos min = BlockTools.getMin(pos1, pos2);
        BlockPos max = BlockTools.getMax(pos1, pos2);
        boolean wideOnXAxis = min.getX() != max.getX();
        float width = wideOnXAxis ? max.getX() - min.getX() + 1 : max.getZ() - min.getZ() + 1;
        float xOffset = wideOnXAxis ? width * 0.5f : 0.5f;
        float zOffset = wideOnXAxis ? 0.5f : width * 0.5f;
        gate.setPositions(min, max);
        gate.setRenderBoundingBox(getRenderBoundingBox(gate, min, max));
        gate.edgeMax = 90.f;
        gate.setPos(min.getX() + xOffset, min.getY(), min.getZ() + zOffset);
    }

    @Override
    protected AABB getRenderBoundingBox(EntityGate gate, BlockPos min, BlockPos max) {
        int height = max.getY() - min.getY() + 1;
        double minX = min.getX();
        double minY = min.getY() - 0.5d;
        double minZ = min.getZ();
        double maxX = max.getX() + 1;
        double maxY = max.getY() + 1.5d;
        double maxZ = max.getZ() + 1;
        double forward = height;
        double backward = 1d;
        Direction orientation = gate.gateOrientation == null ? Direction.SOUTH : gate.gateOrientation;
        switch (orientation) {
            case NORTH -> {
                minZ -= forward;
                maxZ += backward;
            }
            case SOUTH -> {
                minZ -= backward;
                maxZ += forward;
            }
            case EAST -> {
                minX -= backward;
                maxX += forward;
            }
            case WEST -> {
                minX -= forward;
                maxX += backward;
            }
            default -> {
                minZ -= forward;
                maxZ += forward;
            }
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public void onGateFinishOpen(EntityGate gate) {
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        int heightAdj = max.getY() - min.getY();
        BlockPos pos3 = max.above(-heightAdj).relative(gate.gateOrientation, heightAdj);
        closeBetween(gate, BlockTools.getMin(min, pos3), BlockTools.getMax(min, pos3));
    }

    @Override
    public void onGateStartClose(EntityGate gate) {
        BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
        BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
        boolean widestOnXAxis = gate.pos1.getX() != gate.pos2.getX();
        int heightAdj = max.getY() - min.getY();
        BlockPos pos3 = max.above(-heightAdj).relative(gate.gateOrientation, heightAdj);
        BlockPos checkMin = BlockTools.getMin(min, pos3);
        BlockPos checkMax = BlockTools.getMax(min, pos3);
        for (BlockPos pos : BlockPos.betweenClosed(checkMin, checkMax)) {
            if ((widestOnXAxis && pos.getZ() == gate.pos1.getZ()) || (!widestOnXAxis && pos.getX() == gate.pos1.getX())) {
                continue;
            }
            Block block = gate.level().getBlockState(pos).getBlock();
            if (block == AWStructureBlocks.GATE_PROXY.get()) {
                gate.level().removeBlock(pos, false);
            }
        }
    }
}
