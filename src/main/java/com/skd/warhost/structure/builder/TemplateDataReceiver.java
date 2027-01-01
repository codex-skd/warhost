package com.skd.warhost.structure.builder;

import net.minecraft.nbt.CompoundTag;

/**
 * Implemented by block entities that can consume the raw 1.12 tile entity payload stored in an
 * .aws rule. The tag is handed over untouched so that a ported block entity can migrate it itself.
 */
public interface TemplateDataReceiver {
    void applyTemplateData(CompoundTag teData);
}
