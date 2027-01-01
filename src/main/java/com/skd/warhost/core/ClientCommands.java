package com.skd.warhost.core;

import com.skd.warhost.core.gui.GuiToolkitTest;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
