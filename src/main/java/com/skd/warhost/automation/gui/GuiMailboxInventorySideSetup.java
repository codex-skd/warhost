package com.skd.warhost.automation.gui;

import com.skd.warhost.automation.container.ContainerMailbox;
import com.skd.warhost.core.block.BlockRotationHandler.RelativeSide;
import com.skd.warhost.core.block.BlockRotationHandler.RotationType;
import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Label;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiMailboxInventorySideSetup. */
public class GuiMailboxInventorySideSetup extends GuiContainerBase<ContainerMailbox> {
    private final GuiMailboxInventory parent;

    public GuiMailboxInventorySideSetup(GuiMailboxInventory parent) {
        super(parent.getContainer(), Minecraft.getInstance().player.getInventory(), parent.getTitle());
        this.parent = parent;
        this.imageWidth = 240;
        this.imageHeight = 108;
    }

    @Override
    public void setupElements() {
        clearElements();
        addGuiElement(new Label(8, 6, "guistrings.automation.block_side"));
        addGuiElement(new Label(74, 6, "guistrings.automation.direction"));
        addGuiElement(new Label(128, 6, "guistrings.automation.inventory_accessed"));

        int height = 18;
        for (RelativeSide side : RotationType.FOUR_WAY.getValidSides()) {
            addGuiElement(new Label(8, height, side.getTranslationKey()));
            Direction dir = RelativeSide.getMCSideToAccess(RotationType.FOUR_WAY,
                    getContainer().tileEntity.getPrimaryFacing(), side);
            addGuiElement(new Label(74, height, dir == null ? "guistrings.inventory.side.none"
                    : com.skd.warhost.core.block.Direction.getDirectionFor(dir).getTranslationKey()));
            RelativeSide accessed = getContainer().receivedSides.contains(dir) ? RelativeSide.TOP
                    : getContainer().sendSides.contains(dir) ? RelativeSide.BOTTOM : RelativeSide.NONE;
            addGuiElement(new SideButton(128, height, side, accessed));
            height += 14;
        }
    }

    @Override
    protected boolean onGuiCloseRequested() {
        getContainer().setGui(parent);
        getContainer().addSlots();
        Minecraft.getInstance().setScreen(parent);
        return false;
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
            selection = switch (selection) {
                case TOP -> RelativeSide.BOTTOM;
                case BOTTOM -> RelativeSide.NONE;
                default -> RelativeSide.TOP;
            };
            setText(selection.getTranslationKey());
            getContainer().sendSlotChange(side, selection);
            getContainer().updateSides(side, selection);
        }
    }
}
