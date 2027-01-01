package com.skd.warhost.automation.tile.worksite.treefarm;

import net.minecraft.core.BlockPos;

public class HorizontalAABB {
    public final int minX;
    public final int minZ;
    public final int maxX;
    public final int maxZ;

    public HorizontalAABB(int minX, int minZ, int maxX, int maxZ) {
        this.minX = Math.min(minX, maxX);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxZ = Math.max(minZ, maxZ);
    }

    public boolean contains(BlockPos pos) {
        return pos.getX() >= minX && pos.getX() <= maxX && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }
}
