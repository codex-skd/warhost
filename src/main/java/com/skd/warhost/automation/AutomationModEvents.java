package com.skd.warhost.automation;

import com.skd.warhost.automation.chunkloader.AWChunkLoader;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;

@EventBusSubscriber(modid = "warhost")
public final class AutomationModEvents {
    @SubscribeEvent
    public static void registerTicketControllers(RegisterTicketControllersEvent event) {
        event.register(AWChunkLoader.CONTROLLER);
    }

    private AutomationModEvents() {
    }
}
