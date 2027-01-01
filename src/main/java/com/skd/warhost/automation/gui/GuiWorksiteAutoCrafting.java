package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteAutoCrafting;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteAutoCrafting. */
public class GuiWorksiteAutoCrafting extends GuiContainerBase<ContainerWorksiteAutoCrafting> {
    public GuiWorksiteAutoCrafting(ContainerWorksiteAutoCrafting menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 216;
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(143 - 18, 44, 36, 12, "guistrings.automation.craft") {
            @Override
            protected void onPressed() {
                getContainer().craft();
            }
        });
    }
}
