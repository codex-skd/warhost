package com.skd.warhost.structure.builder;

import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StructureBuildManager {
    private static final List<StructureBuildTask> TASKS = new ArrayList<>();

    public static void enqueue(StructureBuildTask task) {
        TASKS.add(task);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
