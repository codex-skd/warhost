package com.skd.warhost.structure.util;

import net.minecraft.core.Direction;

/** Port of the 1.12 seat rotation limits. */
public abstract class RotationLimit {
    public static final RotationLimit NO_LIMIT = new RotationLimit() {
        @Override
        public boolean isRotationAllowed(float yaw) {
            return true;
        }
    };

    public abstract boolean isRotationAllowed(float yaw);

    public static class FacingQuarter extends RotationLimit {
        private final Direction facing;

        public FacingQuarter(Direction facing) {
            this.facing = facing;
        }

        @Override
        public boolean isRotationAllowed(float yaw) {
            return Math.abs(180.0f - Math.abs(yaw - facing.toYRot())) < 45.0f;
        }
    }
}
