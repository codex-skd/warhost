package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteBase;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteBase. */
public abstract class GuiWorksiteBase<T extends ContainerWorksiteBase<?>> extends GuiContainerBase<T> {
    protected GuiWorksiteBase(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = menu.guiHeight + 12;
    }

    protected void addLabels() {
        if (getContainer().topLabel > 0) {
            addGuiElement(new Label(8, getContainer().topLabel, "guistrings.inventory.side.top"));
        }
        if (getContainer().frontLabel > 0) {
            addGuiElement(new Label(8, getContainer().frontLabel, "guistrings.inventory.front"));
        }
        if (getContainer().bottomLabel > 0) {
            addGuiElement(new Label(8, getContainer().bottomLabel, "guistrings.inventory.bottom"));
        }
        if (getContainer().rearLabel > 0) {
            addGuiElement(new Label(8, getContainer().rearLabel, "guistrings.inventory.rear"));
        }
        if (getContainer().leftLabel > 0) {
            addGuiElement(new Label(8, getContainer().leftLabel, "guistrings.inventory.left"));
        }
        if (getContainer().rightLabel > 0) {
            addGuiElement(new Label(8, getContainer().rightLabel, "guistrings.inventory.right"));
        }
        if (getContainer().playerLabel > 0) {
            addGuiElement(new Label(8, getContainer().playerLabel, "guistrings.inventory.player"));
        }
    }

    protected void addSideSelectButton() {
        addGuiElement(new Button(8, imageHeight - 8 - 12, 50, 12, "guistrings.inventory.setsides") {
            @Override
            protected void onPressed() {
                PacketAutomationGui.send("worksite_sides", getContainer().tileEntity.getBlockPos());
            }
        });
    }

    protected void addBoundsAdjustButton() {
        addGuiElement(new Button(58, imageHeight - 8 - 12, 50, 12, "guistrings.automation.adjust_bounds") {
            @Override
            protected void onPressed() {
                PacketAutomationGui.send("worksite_bounds", getContainer().tileEntity.getBlockPos());
            }
        });
    }

    protected void addAltControlsButton() {
        addGuiElement(new Button(108, imageHeight - 8 - 12, 50, 12, "guistrings.automation.alt_controls") {
            @Override
            protected void onPressed() {
                WorksiteBounded worksite = getContainer().tileEntity;
                String action = worksite instanceof com.skd.warhost.automation.worksite.WorksiteAnimalFarm
                        ? "animal_control" : "fish_control";
                PacketAutomationGui.send(action, worksite.getBlockPos());
            }
        });
    }
}
