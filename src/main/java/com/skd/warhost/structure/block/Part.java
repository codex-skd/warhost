package com.skd.warhost.structure.block;

import net.minecraft.util.StringRepresentable;

/** Two-part blocks use TOP/BOTTOM values matching the 1.12 blockstate json names. */
public enum Part implements StringRepresentable {
    TOP("top", 0),
    BOTTOM("bottom", 1);

    private final String name;
    private final int meta;

    Part(String name, int meta) {
        this.name = name;
        this.meta = meta;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public String getName() {
        return name;
    }

    public int getMeta() {
        return meta;
    }

    public static Part byMeta(int meta) {
        return meta == 0 ? TOP : BOTTOM;
    }
}
