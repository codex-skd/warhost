package com.skd.warhost.automation;

import com.skd.warhost.automation.gamedata.MailboxData;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class AutomationEvents {
    private static int tickCounter;

    public static void registerEvents() {
        ServerTickEvents.END_SERVER_TICK.register(AutomationEvents::serverTick);
    }

    public static void serverTick(MinecraftServer server) {
        if (++tickCounter % 10 != 0) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            MailboxData.get(level).tick(10);
        }
    }

    private AutomationEvents() {
    }
}
