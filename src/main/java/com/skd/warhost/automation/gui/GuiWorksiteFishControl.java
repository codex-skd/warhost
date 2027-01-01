package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteFishControl;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Checkbox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteFishControl. */
public class GuiWorksiteFishControl extends GuiContainerBase<ContainerWorksiteFishControl> {
    private Checkbox fishBox;
    private Checkbox inkBox;

    public GuiWorksiteFishControl(ContainerWorksiteFishControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 168;
        this.imageHeight = 48;
    }

    @Override
    public void initElements() {
        fishBox = new Checkbox(8, 8, 16, 16, "guistrings.automation.harvest_fish") {
            @Override
            public void onToggled() {
                getContainer().harvestFish = checked();
                getContainer().sendSettingsToServer();
            }
        };
        addGuiElement(fishBox);

        inkBox = new Checkbox(8, 8 + 16, 16, 16, "guistrings.automation.harvest_ink") {
            @Override
            public void onToggled() {
                getContainer().harvestInk = checked();
                getContainer().sendSettingsToServer();
            }
        };
        addGuiElement(inkBox);
    }

    @Override
    public void setupElements() {
        fishBox.setChecked(getContainer().harvestFish);
        inkBox.setChecked(getContainer().harvestInk);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendSettingsToServer();
        PacketAutomationGui.send("worksite", getContainer().tileEntity.getBlockPos());
        return false;
    }
}
