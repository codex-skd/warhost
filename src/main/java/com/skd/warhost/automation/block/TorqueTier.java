package com.skd.warhost.automation.block;

import net.minecraft.util.StringRepresentable;

public enum TorqueTier implements StringRepresentable {
    LIGHT(0), MEDIUM(1), HEAVY(2);

    private final int meta;

    TorqueTier(int meta) {
        this.meta = meta;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase();
    }

    public int getMeta() {
        return meta;
    }

    public static TorqueTier byMetadata(int meta) {
        return values()[Math.max(0, Math.min(meta, values().length - 1))];
    }
}
