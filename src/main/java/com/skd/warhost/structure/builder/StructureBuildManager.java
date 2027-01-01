package com.skd.warhost.structure.builder;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class StructureBuildManager {
    private static final List<StructureBuildTask> TASKS = new ArrayList<>();

    public static void enqueue(StructureBuildTask task) {
        TASKS.add(task);
    }

    public static void registerEvents() {
        ServerTickEvents.END_SERVER_TICK.register(StructureBuildManager::onTick);
    }

    public static void onTick(MinecraftServer server) {
        Iterator<StructureBuildTask> it = TASKS.iterator();
        while (it.hasNext()) {
            StructureBuildTask task = it.next();
            task.tick();
            if (task.isFinished()) {
                it.remove();
            }
        }
    }

    private StructureBuildManager() {
    }
}
