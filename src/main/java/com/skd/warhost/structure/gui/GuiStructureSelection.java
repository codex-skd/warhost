package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.container.ContainerStructureSelection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Structure builder selection screen (1.12 GuiStructureSelection). */
public class GuiStructureSelection extends GuiStructureSelectionBase<ContainerStructureSelection> {
    public GuiStructureSelection(ContainerStructureSelection menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
