package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.container.ContainerStructureSelectionBase;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Set;

/** Template picker opened from the drafting station; returns to the parent screen. */
public class GuiStructureSelectionDraftingStation extends GuiStructureSelectionBase<ContainerStructureSelectionBase> {
    private final GuiDraftingStation parent;

    public GuiStructureSelectionDraftingStation(ContainerStructureSelectionBase menu, Inventory inventory, Component title, GuiDraftingStation parent) {
        super(menu, inventory, title);
        this.parent = parent;
    }

    @Override
    protected Set<String> getTemplatesForDisplay() {
        return StructureTemplateManager.getSurvivalTemplates();
    }

    @Override
    protected boolean onGuiCloseRequested() {
        Minecraft.getInstance().setScreen(parent);
        return false;
    }
}
