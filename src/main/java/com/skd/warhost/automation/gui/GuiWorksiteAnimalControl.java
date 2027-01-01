package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteAnimalControl;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiWorksiteAnimalControl. */
public class GuiWorksiteAnimalControl extends GuiContainerBase<ContainerWorksiteAnimalControl> {
    private NumberInput pigCount;
    private NumberInput sheepCount;
    private NumberInput cowCount;
    private NumberInput chickenCount;

    public GuiWorksiteAnimalControl(ContainerWorksiteAnimalControl menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 168;
        this.imageHeight = 64;
    }

    @Override
    public void initElements() {
        addGuiElement(new Label(8, 8, "guistrings.automation.max_pigs"));
        pigCount = new NumberInput(130, 8, 30, getContainer().maxPigs, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxPigs = (int) value;
            }
        };
        pigCount.setIntegerValue();
        addGuiElement(pigCount);

        addGuiElement(new Label(8, 20, "guistrings.automation.max_sheep"));
        sheepCount = new NumberInput(130, 20, 30, getContainer().maxSheep, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxSheep = (int) value;
            }
        };
        sheepCount.setIntegerValue();
        addGuiElement(sheepCount);

        addGuiElement(new Label(8, 32, "guistrings.automation.max_cows"));
        cowCount = new NumberInput(130, 32, 30, getContainer().maxCows, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxCows = (int) value;
            }
        };
        cowCount.setIntegerValue();
        addGuiElement(cowCount);

        addGuiElement(new Label(8, 44, "guistrings.automation.max_chickens"));
        chickenCount = new NumberInput(130, 44, 30, getContainer().maxChickens, this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().maxChickens = (int) value;
            }
        };
        chickenCount.setIntegerValue();
        addGuiElement(chickenCount);
    }

    @Override
    public void setupElements() {
        pigCount.setValue(getContainer().maxPigs);
        sheepCount.setValue(getContainer().maxSheep);
        cowCount.setValue(getContainer().maxCows);
        chickenCount.setValue(getContainer().maxChickens);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().sendSettingsToServer();
        PacketAutomationGui.send("worksite", getContainer().tileEntity.getBlockPos());
        return false;
    }
}
