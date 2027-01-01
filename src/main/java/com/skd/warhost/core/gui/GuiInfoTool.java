package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerInfoTool;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

public class GuiInfoTool extends GuiContainerBase<ContainerInfoTool> {
    public GuiInfoTool(ContainerInfoTool menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 90;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(2, -10, "guistrings.info_tool.click_to_print_stack_info"));
    }

    @Override
    public void setupElements() {
        // no-op
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        getContainer().printItemInfo(slotId);
    }
}
