package com.skd.warhost.core;

import com.skd.warhost.core.gui.GuiToolkitTest;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = "warhost", value = Dist.CLIENT)
public final class ClientCommands {
    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("warhost_guitest").executes(ctx -> {
            // tell(): the chat screen closes right after the command, which would drop the screen opened here
            Minecraft mc = Minecraft.getInstance();
            mc.tell(() -> mc.setScreen(new GuiToolkitTest(mc.player.getInventory())));
            return 1;
        }));
    }

    private ClientCommands() {
    }
}
