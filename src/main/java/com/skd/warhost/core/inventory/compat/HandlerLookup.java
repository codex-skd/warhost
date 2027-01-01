package com.skd.warhost.core.inventory.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class HandlerLookup {
    @FunctionalInterface
    public interface Lookup {
        @Nullable IItemHandler get(Level level, BlockPos pos, @Nullable Direction side);
    }

    private static Lookup lookup = (level, pos, side) -> null;

    private HandlerLookup() {
    }

    public static void setLookup(Lookup handlerLookup) {
        lookup = handlerLookup == null ? (level, pos, side) -> null : handlerLookup;
    }

    @Nullable
    public static IItemHandler get(Level level, BlockPos pos, @Nullable Direction side) {
        return lookup.get(level, pos, side);
    }
}
