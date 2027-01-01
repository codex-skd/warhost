package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerBackpack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiBackpack extends GuiContainerBase<ContainerBackpack> {
    public GuiBackpack(ContainerBackpack menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 178;
        this.imageHeight = menu.guiHeight;
    }

    @Override
    public void initElements() {
        // no-op, matching the original backpack screen
    }

    @Override
    public void setupElements() {
        // no-op
    }

    /*
     * Prevents the backpack stack from being moved out of its own hotbar slot with the number keys.
     */
    @Override
    protected boolean checkHotbarKeyPressed(int keyCode, int scanCode) {
        if (this.minecraft != null) {
            for (int slot = 0; slot < 9; slot++) {
                if (this.minecraft.options.keyHotbarSlots[slot].matches(keyCode, scanCode)
                        && slot == getContainer().backpackSlotIndex) {
                    return false;
                }
            }
        }
        return super.checkHotbarKeyPressed(keyCode, scanCode);
    }
}
