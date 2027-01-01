package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteTreeFarm;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteTreeFarm. */
public class GuiWorksiteTreeFarm extends GuiWorksiteBase<ContainerWorksiteTreeFarm> {
    public GuiWorksiteTreeFarm(ContainerWorksiteTreeFarm menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void initElements() {
        addLabels();
        addSideSelectButton();
        addBoundsAdjustButton();
    }
}
