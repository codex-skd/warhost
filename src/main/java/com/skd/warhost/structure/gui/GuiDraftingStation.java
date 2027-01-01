package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.structure.container.ContainerDraftingStation;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Drafting station: structure selection, resources and output (1.12 GuiDraftingStation). */
public class GuiDraftingStation extends GuiContainerBase<ContainerDraftingStation> {
    private CompositeScrolled resourceListArea;
    private Button stopButton;
    private Button startButton;
    private Label selectionLabel;

    public GuiDraftingStation(ContainerDraftingStation menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 400;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        resourceListArea = new CompositeScrolled(this, 176, 96 + 8, 400 - 176, 240 - 96 - 8);
        addGuiElement(resourceListArea);

        addGuiElement(new Button(8, 8, 95, 12, "guistrings.structure.select_structure") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiStructureSelectionDraftingStation(
                        getContainer(), Minecraft.getInstance().player.getInventory(), Component.empty(), GuiDraftingStation.this));
            }
        });

        selectionLabel = new Label(8, 20, getContainer().structureName == null
                ? "guistrings.structure.no_selection" : getContainer().structureName);
        addGuiElement(selectionLabel);

        stopButton = new Button(8, 32, 55, 12, "guistrings.stop") {
            @Override
            protected void onPressed() {
                getContainer().handleStopInput();
            }
        };
        startButton = new Button(8, 32, 55, 12, "guistrings.start") {
            @Override
            protected void onPressed() {
                getContainer().handleStartInput();
            }
        };

        addGuiElement(new Label(8, 94 - 16 - 18 - 12, "guistrings.output"));
        addGuiElement(new Label(8, 94 - 16, "guistrings.input"));
    }

    @Override
    public void setupElements() {
        removeGuiElement(startButton);
        removeGuiElement(stopButton);
        resourceListArea.clearElements();
        int totalHeight = 8;
        for (ItemStack stack : getContainer().neededResources) {
            ItemSlot slot = new ItemSlot(8, totalHeight, stack, this);
            slot.setRenderLabel(true);
            resourceListArea.addGuiElement(slot);
            totalHeight += 18;
        }
        resourceListArea.setAreaSize(totalHeight + 8);

        String name = getContainer().structureName;
        selectionLabel.setText(name == null ? "guistrings.structure.no_selection" : name);
        if (getContainer().isStarted) {
            addGuiElement(stopButton);
        } else if (getContainer().structureName != null) {
            addGuiElement(startButton);
        }
    }
}
