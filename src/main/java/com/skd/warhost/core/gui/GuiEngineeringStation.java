package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.core.gui.crafting.ResearchCraftingElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiEngineeringStation extends GuiContainerBase<ContainerEngineeringStation> {
    public GuiEngineeringStation(ContainerEngineeringStation menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 192;
    }

    @Override
    public void initElements() {
        ResearchCraftingElement research = new ResearchCraftingElement(this, getContainer().containerCrafting, 0, 0);
        addGuiElement(research);
    }
}
