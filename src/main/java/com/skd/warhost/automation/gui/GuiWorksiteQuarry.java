package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteQuarry;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.gui.elements.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteQuarry. */
public class GuiWorksiteQuarry extends GuiWorksiteBase<ContainerWorksiteQuarry> {
    public GuiWorksiteQuarry(ContainerWorksiteQuarry menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void initElements() {
        addLabels();
        addSideSelectButton();
        addBoundsAdjustButton();
        addGuiElement(new Button(108, imageHeight - 8 - 12, 50, 12, "guistrings.automation.height_bounds") {
            @Override
            protected void onPressed() {
                PacketAutomationGui.send("quarry_bounds", getContainer().tileEntity.getBlockPos());
            }
        });
    }
}
