package com.skd.warhost.automation.worksite;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class WorksiteManager {
    private static final List<WorksiteBase> WORKSITES = new ArrayList<>();

    public static void register(WorksiteBase worksite) {
        WORKSITES.add(worksite);
    }

    public static void unregister(WorksiteBase worksite) {
        WORKSITES.remove(worksite);
    }

    public static void registerEvents() {
        ServerTickEvents.END_SERVER_TICK.register(WorksiteManager::onTick);
    }

    public static void onTick(MinecraftServer server) {
        Iterator<WorksiteBase> it = WORKSITES.iterator();
        while (it.hasNext()) {
            WorksiteBase w = it.next();
            try {
                w.tick();
            } catch (Exception e) {
                it.remove();
            }
        }
    }

    private WorksiteManager() {
    }
}
