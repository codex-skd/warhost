package com.skd.warhost.structure.town;

public enum Direction {
    // Ordering matches the original 1.12 town implementation (EnumFacing horizontal indices).
    SOUTH(0, 1), WEST(-1, 0), NORTH(0, -1), EAST(1, 0);

    public final int xDirection;
    public final int zDirection;

    Direction(int x, int z) {
        this.xDirection = x;
        this.zDirection = z;
    }

    public Direction getLeft() {
        int o = ordinal() - 1;
        if (o < 0) {
            o = values().length - 1;
        }
        return values()[o];
    }

    public Direction getRight() {
        int o = ordinal() + 1;
        if (o >= values().length) {
            o = 0;
        }
        return values()[o];
    }

    public Direction getOpposite() {
        int o = (ordinal() + 2) % 4;
        return values()[o];
    }

    public static Direction fromFacing(int face) {
        return values()[face];
    }
}
