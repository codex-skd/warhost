package com.skd.warhost.npc.gui;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.gui.elements.NumberInput;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.container.ContainerUpkeepOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Optional;

/** 1.12 GuiUpkeepOrder. */
public class GuiUpkeepOrder extends GuiContainerBase<ContainerUpkeepOrder> {
    private boolean hasChanged;

    public GuiUpkeepOrder(ContainerUpkeepOrder menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 246;
        this.imageHeight = 38;
    }

    @Override
    public void initElements() {
    }

    @Override
    public void setupElements() {
        clearElements();
        Optional<BlockPos> pos = getContainer().upkeepOrder.getUpkeepPosition();
        if (pos.isPresent()) {
            addGuiElement(new ItemSlot(8, 10, getContainer().upkeepBlock, this));
            addGuiElement(new Label(30, 8, StringTools.formatPos(pos.get())));
            addGuiElement(new Button(8 + 18 + 55 + 20, 18, 55, 12,
                    getSideName(getContainer().upkeepOrder.getUpkeepBlockSide())) {
                @Override
                protected void onPressed() {
                    getContainer().upkeepOrder.changeBlockSide();
                    setText(getSideName(getContainer().upkeepOrder.getUpkeepBlockSide()));
                    hasChanged = true;
                    refreshGui();
                }
            });
            addGuiElement(new Label(8 + 18 + 55 + 55 + 30, 8, "guistrings.npc.upkeep_time"));
            addGuiElement(new NumberInput(8 + 18 + 55 + 55 + 30, 18, 60,
                    (float) getContainer().upkeepOrder.getUpkeepAmount() / 1200.0F, this) {
                @Override
                public void onValueUpdated(float value) {
                    getContainer().upkeepOrder.setUpkeepAmount((int) (value * 1200.0F));
                    hasChanged = true;
                }
            });
        } else {
            addGuiElement(new Label(8, 8, "guistrings.npc.assign_upkeep_point"));
        }
    }

    private static String getSideName(net.minecraft.core.Direction side) {
        return side == null ? "" : "guistrings.inventory.direction." + side.getSerializedName();
    }

    @Override
    protected boolean onGuiCloseRequested() {
        if (hasChanged) {
            getContainer().onClose();
        }
        return super.onGuiCloseRequested();
    }
}
