package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteCropFarm;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteCropFarm. */
public class GuiWorksiteCropFarm extends GuiWorksiteBase<ContainerWorksiteCropFarm> {
    public GuiWorksiteCropFarm(ContainerWorksiteCropFarm menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void initElements() {
        addLabels();
        addSideSelectButton();
        addBoundsAdjustButton();
    }
}
