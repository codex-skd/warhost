package com.skd.warhost.structure.gui;

import com.skd.warhost.structure.container.ContainerSpawnerAdvanced;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Advanced spawner with its internal inventory (1.12 GuiSpawnerAdvancedInventory). */
public class GuiSpawnerAdvancedInventory extends GuiSpawnerAdvanced {
    public GuiSpawnerAdvancedInventory(ContainerSpawnerAdvanced menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
