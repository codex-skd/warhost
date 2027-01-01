package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.container.ContainerGateControl;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Creative gate control screen (1.12 GuiGateControlCreative). */
public class GuiGateControlCreative extends GuiGateControl {
    public GuiGateControlCreative(ContainerGateControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
