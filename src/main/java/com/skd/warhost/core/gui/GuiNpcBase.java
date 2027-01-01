package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerBase;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiNpcBase extends GuiContainerBase<ContainerBase> {
    public GuiNpcBase(ContainerBase menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }
}
