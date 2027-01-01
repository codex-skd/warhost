package com.skd.warhost.structure.render.statue;

import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** Minimal model metadata for a statue entity (1.12 IStatueModel). */
public interface IStatueModel {
    Set<String> getModelPartNames();

    ResourceLocation getTexture();
}
