package com.skd.warhost.automation.worksite;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = "warhost")
public final class WorksiteManager {
    private static final List<WorksiteBase> WORKSITES = new ArrayList<>();

    public static void register(WorksiteBase worksite) {
        WORKSITES.add(worksite);
    }

    public static void unregister(WorksiteBase worksite) {
        WORKSITES.remove(worksite);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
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
