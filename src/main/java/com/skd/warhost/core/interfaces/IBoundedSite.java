package com.skd.warhost.core.interfaces;

import net.minecraft.core.BlockPos;

public interface IBoundedSite {
    BlockPos getWorkBoundsMin();

    BlockPos getWorkBoundsMax();

    boolean userAdjustableBlocks();

    boolean hasWorkBounds();

    int getBoundsMaxWidth();

    int getBoundsMaxHeight();

    void setBounds(BlockPos p1, BlockPos p2);

    void setWorkBoundsMax(BlockPos max);

    void setWorkBoundsMin(BlockPos min);

    void onBoundsAdjusted();

    void onPostBoundsAdjusted();
}
