package com.skd.warhost.core.container;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class ContainerEntityBase<T extends Entity> extends ContainerBase {
    public final T entity;

    @SuppressWarnings("unchecked")
    protected ContainerEntityBase(MenuType<?> menuType, Inventory inventory, int containerId, int entityId) {
        super(menuType, inventory.player, containerId);
        this.entity = (T) inventory.player.level().getEntity(entityId);
        if (this.entity == null) {
            throw new IllegalArgumentException("Id wasn't a valid entity");
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return entity.isAlive();
    }

    public T getEntity() {
        return entity;
    }
}
