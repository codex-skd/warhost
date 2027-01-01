package com.skd.warhost.structure.block;

import net.minecraft.util.StringRepresentable;

/**
 * Wood variants of the Ancient Warfare chair. Only oak can currently be placed from the item;
 * the other variants are produced by template conversion.
 */
public enum ChairVariant implements StringRepresentable {
    OAK("oak"),
    SPRUCE("spruce"),
    BIRCH("birch"),
    JUNGLE("jungle"),
    ACACIA("acacia"),
    DARK_OAK("dark_oak");

    private final String name;

    ChairVariant(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /** Returns the matching variant, or null when the legacy value is not a chair wood type. */
    public static ChairVariant byName(String name) {
        for (ChairVariant variant : values()) {
            if (variant.name.equals(name)) return variant;
        }
        return null;
    }
}
