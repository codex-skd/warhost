package com.skd.warhost.structure.tile;

import net.minecraft.core.Direction;

public interface IDirectional {
    Direction getFacing();

    void setFacing(Direction facing);
}
