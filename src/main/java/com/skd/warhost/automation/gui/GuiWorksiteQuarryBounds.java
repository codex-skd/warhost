package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteQuarryBounds;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteQuarryBounds. */
public class GuiWorksiteQuarryBounds extends GuiContainerBase<ContainerWorksiteQuarryBounds> {
    private NumberInput heightValue;
    private boolean boundsAdjusted;

    public GuiWorksiteQuarryBounds(ContainerWorksiteQuarryBounds menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 48;
        this.imageHeight = 28;
        this.shouldCloseOnVanillaKeys = true;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(6, 4, "guistrings.automation.height"));
        heightValue = new NumberInput(6, 12, 30, getContainer().maxHeight, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxHeight = (int) value;
                boundsAdjusted = true;
                refreshGui();
            }
        };
        heightValue.setIntegerValue();
        addGuiElement(heightValue);
    }

    @Override
    public void setupElements() {
        heightValue.setValue(getContainer().maxHeight);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendSettingsToServer();
        getContainer().onClose(boundsAdjusted);
        PacketAutomationGui.send("worksite", getContainer().tileEntity.getBlockPos());
        return true;
    }
}
