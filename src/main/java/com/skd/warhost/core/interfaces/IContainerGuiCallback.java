package com.skd.warhost.core.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface IContainerGuiCallback {
    void handlePacketData(CompoundTag tag);

    void refreshGui();
}
