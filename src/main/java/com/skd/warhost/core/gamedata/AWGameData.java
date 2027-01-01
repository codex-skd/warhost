package com.skd.warhost.core.gamedata;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Helps building specific world data. In 1.21 every dimension has its own data storage,
 * so both helpers resolve against the level they are given.
 */
public final class AWGameData {
    public static final AWGameData INSTANCE = new AWGameData();

    public <T extends SavedData> T getData(ServerLevel world, SavedData.Factory<T> factory, Class<T> clz) {
        return initData(world, factory, "AW" + clz.getSimpleName());
    }

    public <T extends SavedData> T getPerWorldData(ServerLevel world, SavedData.Factory<T> factory, Class<T> clz) {
        return initData(world, factory, "AW" + clz.getSimpleName());
    }

    private <T extends SavedData> T initData(ServerLevel world, SavedData.Factory<T> factory, String name) {
        return world.getDataStorage().computeIfAbsent(factory, name);
    }

    private AWGameData() {
    }
}
