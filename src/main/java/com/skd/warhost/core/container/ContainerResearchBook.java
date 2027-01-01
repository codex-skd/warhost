package com.skd.warhost.core.container;

import com.skd.warhost.core.Registration;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class ContainerResearchBook extends ContainerBase {
    public ContainerResearchBook(int containerId, Inventory inventory) {
        super(Registration.RESEARCH_BOOK_MENU.get(), inventory.player, containerId, ContainerLevelAccess.NULL, null);
        addPlayerSlots();
        removeSlots();
    }
}
