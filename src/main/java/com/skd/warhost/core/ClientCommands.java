package com.skd.warhost.core;

import com.skd.warhost.core.gui.GuiToolkitTest;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;

public final class ClientCommands {
    public static void registerEvents() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("warhost_guitest").executes(ctx -> {
                // tell(): the chat screen closes right after the command, which would drop the screen opened here
                Minecraft mc = Minecraft.getInstance();
                mc.tell(() -> mc.setScreen(new GuiToolkitTest(mc.player.getInventory())));
                return 1;
            }));
        });
    }

    private ClientCommands() {
    }
}
