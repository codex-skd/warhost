package com.skd.warhost.structure.validation.border;

import java.util.Set;

/**
 * Immutable horizontal (x/z) coordinate used by the border and smoothing matrices.
 */
public class HorizontalCoords {
    static final Set<HorizontalCoords> ADJACENT_OFFSETS = Set.of(
            new HorizontalCoords(-1, 0), new HorizontalCoords(1, 0),
            new HorizontalCoords(0, -1), new HorizontalCoords(0, 1));

    private final int x;
    private final int z;

    public HorizontalCoords(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getZ() {
        return z;
    }

    public HorizontalCoords add(HorizontalCoords offset) {
        return new HorizontalCoords(this.x + offset.x, this.z + offset.z);
    }

    public HorizontalCoords getOpposite() {
        return new HorizontalCoords(-x, -z);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        HorizontalCoords that = (HorizontalCoords) o;

        return x == that.x && z == that.z;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + z;
        return result;
    }

    public Set<HorizontalCoords> getPerpendicular() {
        // (-z, x) and (z, -x) are the two perpendiculars; (z, x) collided with (z, -x) when x == 0
        return Set.of(new HorizontalCoords(-z, x), new HorizontalCoords(z, -x));
    }
}
