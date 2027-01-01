package com.skd.warhost.automation;

import com.skd.warhost.automation.gamedata.MailboxData;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = "warhost")
public final class AutomationEvents {
    private static int tickCounter;

    @SubscribeEvent
    public static void serverTick(ServerTickEvent.Post event) {
        if (++tickCounter % 10 != 0) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            MailboxData.get(level).tick(10);
        }
    }

    private AutomationEvents() {
    }
}
