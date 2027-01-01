package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerStirlingGenerator;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.ProgressBar;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiStirlingGenerator. */
public class GuiStirlingGenerator extends GuiContainerBase<ContainerStirlingGenerator> {
    private Label energyLabel;
    private ProgressBar energyBar;
    private ProgressBar burnBar;

    public GuiStirlingGenerator(ContainerStirlingGenerator menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 178;
        this.imageHeight = menu.guiHeight;
    }

    @Override
    public void initElements() {
        energyBar = new ProgressBar(8, 8, 178 - 16, 10);
        addGuiElement(energyBar);

        energyLabel = new Label(8, 8, energyText());
        addGuiElement(energyLabel);

        burnBar = new ProgressBar(8, 8 + 10 + 18 + 4, 178 - 16, 16);
        addGuiElement(burnBar);
    }

    private String energyText() {
        return Component.translatable("guistrings.automation.current_energy",
                String.format("%.2f", getContainer().energy)).getString();
    }

    @Override
    public void setupElements() {
        energyLabel.setText(energyText());
        float progress = 0;
        if (getContainer().burnTimeBase > 0) {
            progress = (float) getContainer().burnTime / (float) getContainer().burnTimeBase;
        }
        burnBar.setProgress(progress);
        progress = (float) getContainer().energy / (float) getContainer().tileEntity.getMaxTorque(null);
        energyBar.setProgress(progress);
    }
}
