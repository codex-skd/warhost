package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerEntityBase;
import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

/** 1.12 ContainerNpcBase: entity container plus the common NPC management actions. */
public class ContainerNpcBase<T extends NpcBase> extends ContainerEntityBase<T> {
    protected ContainerNpcBase(MenuType<?> menuType, Inventory inventory, int containerId, int entityId) {
        super(menuType, inventory, containerId, entityId);
    }

    @Override
    public boolean stillValid(Player player) {
        return super.stillValid(player) && player.distanceToSqr(entity) < 64;
    }

    public void repack() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("repack", true);
        sendDataToServer(tag);
    }

    public void setHome() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("setHome", true);
        sendDataToServer(tag);
    }

    public void clearHome() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("clearHome", true);
        sendDataToServer(tag);
    }

    public void togglefollow() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("togglefollow", true);
        sendDataToServer(tag);
    }
}
