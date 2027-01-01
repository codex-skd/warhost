package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.structure.container.ContainerStructureScanner;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.io.File;

/** Structure scanner settings (1.12 GuiStructureScanner). */
public class GuiStructureScanner extends GuiContainerBase<ContainerStructureScanner> {
    private Text nameInput;
    private Label validationTypeLabel;
    private Button exportButton;
    private Checkbox includeImmediately;
    private Button setupValidationButton;
    private Button selectBiomesButton;
    private Button selectDimensionsButton;
    private Button selectModsButton;
    private Label statusMessage;
    private int statusTicks;
    private Button boundsButton;
    private Button restoreButton;

    public GuiStructureScanner(ContainerStructureScanner menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        int totalHeight = 8;
        statusMessage = new Label(80, 10, "");
        addGuiElement(statusMessage);
        if (getContainer().getScannerTile().isPresent()) {
            totalHeight += 20;
        }
        addGuiElement(new Label(8, totalHeight, "guistrings.input_name"));
        totalHeight += 12;

        nameInput = new Text(8, totalHeight, 160, getContainer().getName(), this) {
            @Override
            public void onTextUpdated(String oldText, String newText) {
                if (!oldText.equals(newText)) {
                    getContainer().updateName(newText);
                }
            }
        };
        nameInput.removeAllowedChars('/', '\\', '$', '!', '@', '#', '%', '^', '&', '*', '(', ')', ':', ';', '"', '\'', '+', '=', '<', '>', '?', '.', ',', '[', ']', '{', '}', '|');
        addGuiElement(nameInput);
        totalHeight += 12;

        includeImmediately = new Checkbox(8, totalHeight, 16, 16, "guistrings.include_immediately") {
            @Override
            public void onToggled() {
                getContainer().setIncludeImmediately(checked());
            }
        };
        addGuiElement(includeImmediately);
        totalHeight += 24;

        validationTypeLabel = new Label(8, totalHeight, "guistrings.validation_type " + getContainer().getValidationTypeName());
        addGuiElement(validationTypeLabel);
        totalHeight += 10;

        setupValidationButton = new Button(8, totalHeight, 120, 16, "guistrings.setup_validation") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiStructureValidationSettings(GuiStructureScanner.this));
            }
        };
        addGuiElement(setupValidationButton);
        totalHeight += 16;

        selectBiomesButton = new Button(8, totalHeight, 120, 16, "guistrings.select_biomes") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiStructureBiomeSelection(GuiStructureScanner.this));
            }
        };
        addGuiElement(selectBiomesButton);
        totalHeight += 16;

        selectDimensionsButton = new Button(8, totalHeight, 120, 16, "guistrings.select_dimensions") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiDimensionSelection(GuiStructureScanner.this));
            }
        };
        addGuiElement(selectDimensionsButton);
        totalHeight += 16;

        selectModsButton = new Button(8, totalHeight, 120, 16, "guistrings.select_mods") {
            @Override
            protected void onPressed() {
                Minecraft.getInstance().setScreen(new GuiModSelection(GuiStructureScanner.this));
            }
        };
        addGuiElement(selectModsButton);
        addButtons();
        updateElements();
    }

    private void addButtons() {
        int totalHeight = 8;
        exportButton = new Button(imageWidth - 55 - 8, totalHeight, 55, 16, "guistrings.export") {
            @Override
            protected void onPressed() {
                export();
            }
        };
        addGuiElement(exportButton);
        totalHeight += 20;

        boundsButton = new Button(imageWidth - 65 - 8, -20, 65, 16,
                getContainer().getBoundsActive() ? "guistrings.bounds_off" : "guistrings.bounds_on") {
            @Override
            protected void onPressed() {
                getContainer().toggleBounds();
                setText(getContainer().getBoundsActive() ? "guistrings.bounds_off" : "guistrings.bounds_on");
            }
        };
        addGuiElement(boundsButton);

        restoreButton = new Button(imageWidth - 55 - 8, totalHeight, 55, 16, "guistrings.restore") {
            @Override
            protected void onPressed() {
                restore();
            }
        };
        addGuiElement(restoreButton);
    }

    private void updateElements() {
        if (exportButton == null) {
            return;
        }
        boolean hasScanner = getContainer().hasScanner();
        boolean readyToExport = getContainer().getReadyToExport();
        exportButton.setEnabled(readyToExport);
        boundsButton.setEnabled(readyToExport);
        restoreButton.setEnabled(hasScanner);
        nameInput.setText(getContainer().getName());
        nameInput.setEnabled(hasScanner);
        includeImmediately.setChecked(getContainer().getIncludeImmediately());
        includeImmediately.setEnabled(readyToExport);
        setupValidationButton.setEnabled(readyToExport);
        selectBiomesButton.setEnabled(readyToExport);
        selectDimensionsButton.setEnabled(readyToExport);
        selectModsButton.setEnabled(readyToExport);
    }

    @Override
    public void setupElements() {
        if (!getContainer().hasScanner()) {
            return;
        }
        validationTypeLabel.setText("guistrings.validation_type " + getContainer().getValidationTypeName());
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (statusTicks > 0) {
            statusTicks--;
        }
        statusMessage.setVisible(statusTicks > 0);
    }

    private void export() {
        String name = nameInput.getText();
        if (!validateName(name)) {
            Minecraft.getInstance().setScreen(new GuiStructureIncorrectName(this));
        } else {
            getContainer().export();
            if (getContainer().getScannerTile().isEmpty()) {
                this.closeGui();
            } else {
                statusMessage.setText("Exported");
                statusTicks = 60;
            }
        }
    }

    private void restore() {
        String name = nameInput.getText();
        if (StructureTemplateManager.get(name) != null) {
            getContainer().restoreTemplate(name);
        } else {
            statusMessage.setText("Template Name doesn't exist");
            statusTicks = 60;
        }
    }

    private boolean validateName(String name) {
        if (name.isEmpty()) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            if (name.charAt(i) == File.separatorChar) {
                return false;
            }
        }
        return true;
    }

    public ContainerStructureScanner getScannerContainer() {
        return getContainer();
    }
}
