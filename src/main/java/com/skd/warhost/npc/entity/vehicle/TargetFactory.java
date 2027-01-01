package com.skd.warhost.npc.entity.vehicle;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Optional;

public class TargetFactory {
    private TargetFactory() {
    }

    public static Optional<CompoundTag> serializeNBT(ITarget target, CompoundTag tag) {
        if (target instanceof BlockPosTarget blockPosTarget) {
            blockPosTarget.serializeToNBT(tag);
            return Optional.of(tag);
        }
        return Optional.empty();
    }

    public static ITarget deserializeFromNBT(CompoundTag tag) {
        if (tag.contains("targetPos")) {
            return new BlockPosTarget(BlockPos.of(tag.getLong("targetPos")));
        }
        return NONE;
    }

    public static final ITarget NONE = new ITarget() {
        private final AABB noBounds = new AABB(0, 0, 0, 0, 0, 0);

        @Override
        public double getX() {
            return 0;
        }

        @Override
        public double getY() {
            return 0;
        }

        @Override
        public double getZ() {
            return 0;
        }

        @Override
        public AABB getBoundigBox() {
            return noBounds;
        }

        @Override
        public boolean exists(Level level) {
            return false;
        }
    };
}
