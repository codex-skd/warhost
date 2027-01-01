package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.Text;
import com.skd.warhost.structure.container.ContainerStructureSelectionBase;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

/** Shared structure template picker (1.12 GuiStructureSelectionBase). */
public class GuiStructureSelectionBase<T extends ContainerStructureSelectionBase> extends GuiContainerBase<T>
        implements StructureTemplateManager.ITemplateObserver {
    private Text filterInput;
    private StructureTemplate currentSelection;
    private CompositeScrolled selectionArea;
    private Label selection;
    private CompositeScrolled resourceArea;

    public GuiStructureSelectionBase(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 400;
        this.imageHeight = 240;
        StructureTemplateManager.registerObserver(this);
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(imageWidth - 55 - 8, 8, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                if (currentSelection != null) {
                    getContainer().handleNameSelection(currentSelection.name);
                    closeGui();
                }
            }
        });
        addGuiElement(new Label(8, 8, "guistrings.current_selection"));
        selection = new Label(8, 20, "");
        addGuiElement(selection);

        filterInput = new Text(8, 18 + 12, 240 - 16, "", this) {
            @Override
            protected void handleKeyInput(int keyCode, char ch) {
                super.handleKeyInput(keyCode, ch);
                refreshGui();
            }
        };
        addGuiElement(filterInput);

        selectionArea = new CompositeScrolled(this, 0, 50, 256, 240 - 50);
        addGuiElement(selectionArea);
        resourceArea = new CompositeScrolled(this, 256, 40, 144, 200);
        addGuiElement(resourceArea);
        setSelection(getContainer().structureName);
    }

    @Override
    public void setupElements() {
        selectionArea.clearElements();
        int totalHeight = 8;
        for (String templateName : getTemplatesForDisplay().stream()
                .filter(name -> name.toLowerCase().contains(filterInput.getText().toLowerCase()))
                .sorted(Comparator.comparing(String::toLowerCase)).collect(Collectors.toList())) {
            selectionArea.addGuiElement(new TemplateButton(8, totalHeight, templateName));
            totalHeight += 12;
        }
        selectionArea.setAreaSize(totalHeight + 8);
    }

    protected Set<String> getTemplatesForDisplay() {
        return StructureTemplateManager.getTemplates();
    }

    @Override
    public void notifyTemplateChange(StructureTemplate template) {
        if (selection != null && template.name.equals(selection.getText())) {
            currentSelection = template;
            updateSurvivalResources();
        }
    }

    private class TemplateButton extends Button {
        private final String templateName;

        private TemplateButton(int topLeftX, int topLeftY, String templateName) {
            super(topLeftX, topLeftY, 232, 12, templateName);
            this.templateName = templateName;
        }

        @Override
        protected void onPressed() {
            setSelection(templateName);
        }
    }

    private void setSelection(String templateName) {
        if (templateName != null) {
            selection.setText(templateName);
        }
        currentSelection = StructureTemplateManager.get(templateName);
        updateSurvivalResources();
    }

    private void updateSurvivalResources() {
        resourceArea.clearElements();
        int totalHeight = 8;
        if (currentSelection != null && currentSelection.getValidationSettings().isSurvival()) {
            for (StructureTemplate.BuildResource res : currentSelection.getResourceList()) {
                resourceArea.addGuiElement(new ItemSlot(8, totalHeight, res.getStackRequired(), this));
                totalHeight += 18;
            }
        }
        resourceArea.setAreaSize(totalHeight + 8);
    }

    @Override
    protected boolean onGuiCloseRequested() {
        StructureTemplateManager.unregisterObserver(this);
        return true;
    }
}
