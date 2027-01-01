package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteAnimalFarm;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteAnimalFarm. */
public class GuiWorksiteAnimalFarm extends GuiWorksiteBase<ContainerWorksiteAnimalFarm> {
    public GuiWorksiteAnimalFarm(ContainerWorksiteAnimalFarm menu, Inventory inventory, Component title) {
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
