package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteFishFarm;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteFishFarm. */
public class GuiWorksiteFishFarm extends GuiWorksiteBase<ContainerWorksiteFishFarm> {
    public GuiWorksiteFishFarm(ContainerWorksiteFishFarm menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void initElements() {
        addLabels();
        addSideSelectButton();
        addBoundsAdjustButton();
        addAltControlsButton();
    }
}
