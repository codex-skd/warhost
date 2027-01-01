package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteFruitFarm;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteFruitFarm. */
public class GuiWorksiteFruitFarm extends GuiWorksiteBase<ContainerWorksiteFruitFarm> {
    public GuiWorksiteFruitFarm(ContainerWorksiteFruitFarm menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void initElements() {
        addLabels();
        addSideSelectButton();
        addBoundsAdjustButton();
    }
}
