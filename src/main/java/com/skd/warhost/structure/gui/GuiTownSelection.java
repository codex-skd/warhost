package com.skd.warhost.structure.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.structure.container.ContainerTownSelection;
import com.skd.warhost.structure.town.TownTemplate;
import com.skd.warhost.structure.town.TownTemplateManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Town template picker (1.12 GuiTownSelection). */
public class GuiTownSelection extends GuiContainerBase<ContainerTownSelection> {
    private TownTemplate currentSelection;
    private CompositeScrolled selectionArea;
    private Label selection;

    public GuiTownSelection(ContainerTownSelection menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 257;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        addGuiElement(new Button(imageWidth - 55 - 8, 8, 55, 12, "guistrings.done") {
            @Override
            protected void onPressed() {
                if (currentSelection != null) {
                    getContainer().handleNameSelection(currentSelection.getTownTypeName());
                    closeGui();
                }
            }
        });
        addGuiElement(new Label(8, 8, "guistrings.current_selection"));
        selection = new Label(8, 20, "");
        addGuiElement(selection);

        addGuiElement(new Label(8, 34, "Width"));
        NumberInput chunkWidth = new NumberInput(40, 33, 10, getContainer().getWidth(), this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().handleWidthUpdate((int) value);
            }
        };
        chunkWidth.setIntegerValue();
        addGuiElement(chunkWidth);

        addGuiElement(new Label(56, 34, "Length"));
        NumberInput chunkLength = new NumberInput(94, 33, 10, getContainer().getLength(), this) {
            @Override
            public void onValueUpdated(float value) {
                getContainer().handleLengthUpdate((int) value);
            }
        };
        chunkLength.setIntegerValue();
        addGuiElement(chunkLength);

        selectionArea = new CompositeScrolled(this, 0, 50, 256, 240 - 50);
        addGuiElement(selectionArea);
        TownTemplateManager.INSTANCE.getTemplate(getContainer().townName).ifPresent(this::setSelection);
    }

    @Override
    public void setupElements() {
        selectionArea.clearElements();
        selection.setText(currentSelection == null ? "guistrings.none" : currentSelection.getTownTypeName());
        int totalHeight = 8;
        for (TownTemplate template : getTownTemplatesSorted()) {
            selectionArea.addGuiElement(new TemplateButton(8, totalHeight, template));
            totalHeight += 12;
        }
        selectionArea.setAreaSize(totalHeight + 8);
    }

    private List<TownTemplate> getTownTemplatesSorted() {
        return TownTemplateManager.INSTANCE.getTemplates().stream()
                .sorted(Comparator.comparing(t -> t.getTownTypeName().toLowerCase())).collect(Collectors.toList());
    }

    private class TemplateButton extends Button {
        private final TownTemplate template;

        private TemplateButton(int topLeftX, int topLeftY, TownTemplate template) {
            super(topLeftX, topLeftY, 232, 12, template.getTownTypeName());
            this.template = template;
        }

        @Override
        protected void onPressed() {
            setSelection(template);
        }
    }

    private void setSelection(TownTemplate template) {
        currentSelection = template;
        selection.setText(template == null ? "guistrings.none" : template.getTownTypeName());
    }
}
