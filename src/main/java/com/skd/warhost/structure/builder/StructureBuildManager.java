package com.skd.warhost.structure.builder;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = "warhost")
public final class StructureBuildManager {
    private static final List<StructureBuildTask> TASKS = new ArrayList<>();

    public static void enqueue(StructureBuildTask task) {
        TASKS.add(task);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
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
