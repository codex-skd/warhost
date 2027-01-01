package com.skd.warhost.core.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface IEntityPacketHandler {
    void handlePacketData(CompoundTag tag);
}
