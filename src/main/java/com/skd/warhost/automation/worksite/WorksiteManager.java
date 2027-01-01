package com.skd.warhost.automation.worksite;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorksiteManager {
    private static final List<WorksiteBase> WORKSITES = new ArrayList<>();

    public static void register(WorksiteBase worksite) {
        WORKSITES.add(worksite);
    }

    public static void unregister(WorksiteBase worksite) {
        WORKSITES.remove(worksite);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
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
