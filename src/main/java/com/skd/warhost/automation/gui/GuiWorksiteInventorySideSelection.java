package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerWorksiteInventorySideSelection;
import com.skd.warhost.core.block.BlockRotationHandler.RelativeSide;
import com.skd.warhost.core.block.BlockRotationHandler.RotationType;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Set;

/** 1.12 GuiWorksiteInventorySideSelection. */
public class GuiWorksiteInventorySideSelection extends GuiContainerBase<ContainerWorksiteInventorySideSelection> {
    public GuiWorksiteInventorySideSelection(ContainerWorksiteInventorySideSelection menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 128 + 55 + 8;
        this.imageHeight = 106;
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().close();
        return false;
    }

    @Override
    public void setupElements() {
        clearElements();
        addGuiElement(new Label(8, 6, "guistrings.automation.block_side"));
        addGuiElement(new Label(74, 6, "guistrings.automation.direction"));
        addGuiElement(new Label(128, 6, "guistrings.automation.inventory_accessed"));

        int height = 18;
        for (RelativeSide side : getContainer().sideMap.keySet()) {
            addGuiElement(new Label(8, height, side.getTranslationKey()));
            Direction dir = RelativeSide.getMCSideToAccess(RotationType.FOUR_WAY,
                    getContainer().tileEntity.getPrimaryFacing(), side);
            addGuiElement(new Label(74, height, dir == null ? "guistrings.inventory.side.none"
                    : com.skd.warhost.core.block.Direction.getDirectionFor(dir).getTranslationKey()));
            addGuiElement(new SideButton(128, height, side, getContainer().sideMap.get(side)));
            height += 14;
        }
    }

    private class SideButton extends Button {
        private final RelativeSide side;
        private RelativeSide selection;

        private SideButton(int topLeftX, int topLeftY, RelativeSide side, RelativeSide selection) {
            super(topLeftX, topLeftY, 55, 12, selection.getTranslationKey());
            this.side = side;
            this.selection = selection;
        }

        @Override
        protected void onPressed() {
            int ordinal = selection.ordinal();
            Set<RelativeSide> validSides = getContainer().tileEntity.getSideInventories().keySet();
            for (int i = 0; i < RelativeSide.values().length; i++) {
                ordinal++;
                if (ordinal >= RelativeSide.values().length) {
                    ordinal = 0;
                }
                RelativeSide next = RelativeSide.values()[ordinal];
                if (validSides.contains(next) || next == RelativeSide.NONE) {
                    selection = next;
                    break;
                }
            }
            getContainer().sideMap.put(side, selection);
            setText(selection.getTranslationKey());
            getContainer().sendSlotChange(side, selection);
        }
    }
}
