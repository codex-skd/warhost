package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

/** Shared name-selection container for the structure builder and drafting station (1.12). */
public class ContainerStructureSelectionBase extends ContainerBase {
    public String structureName;

    protected ContainerStructureSelectionBase(MenuType<?> menuType, Inventory inventory, int containerId) {
        super(menuType, inventory.player, containerId);
    }

    public void handleNameSelection(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("structName", name);
        sendDataToServer(tag);
    }
}
