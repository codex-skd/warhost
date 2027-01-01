package com.skd.warhost.core.container;

import com.skd.warhost.core.Registration;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

public class ContainerManual extends ContainerBase {
    public ContainerManual(int containerId, Inventory inventory) {
        super(Registration.MANUAL_MENU.get(), inventory.player, containerId, ContainerLevelAccess.NULL, null);
    }
}
