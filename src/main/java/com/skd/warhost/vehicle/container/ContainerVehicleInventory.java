package com.skd.warhost.vehicle.container;

import com.skd.warhost.vehicle.item.ItemAmmo;
import com.skd.warhost.vehicle.item.ItemArmor;
import com.skd.warhost.vehicle.item.ItemUpgrade;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

public class ContainerVehicleInventory extends ContainerVehicle {
    public final int storageY;
    public final int extrasY;
    public final int playerY;

    public ContainerVehicleInventory(int id, Inventory inventory, FriendlyByteBuf buffer) {
        super(id, inventory, buffer, com.skd.warhost.vehicle.init.AWVehicleMenus.VEHICLE_INVENTORY.get());
        int storageRows = this.vehicle == null ? 0
                : Math.min(3, (this.vehicle.inventory.storageInventory.getSlots() + 8) / 9);
        int invHeight = storageRows * 18;

        storageY = 4 + 10 + 20;
        extrasY = storageY + (invHeight == 0 ? 0 : 10) + invHeight;
        playerY = extrasY + 4 + 10 + 2 * 18;
        this.addPlayerSlots(8, playerY, 4);

        if (this.vehicle != null) {
            addHandlerSlots(this.vehicle.inventory.ammoInventory, 0, 2, 3, 8, extrasY);
            addHandlerSlots(this.vehicle.inventory.upgradeInventory, 0, 2, 3, 8 + 3 * 18 + 5, extrasY);
            addHandlerSlots(this.vehicle.inventory.armorInventory, 0, 2, 3, 8 + 6 * 18 + 2 * 5, extrasY);
            if (invHeight > 0) {
                addHandlerSlots(this.vehicle.inventory.storageInventory, 0, storageRows, 9, 8, storageY);
            }
        }
    }

    private void addHandlerSlots(IItemHandler handler, int first, int rows, int columns, int x, int y) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                int slot = first + row * columns + col;
                if (slot < handler.getSlots()) {
                    this.addSlot(new SlotItemHandler(handler, slot, x + col * 18, y + row * 18));
                }
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slotClickedIndex) {
        ItemStack slotStackCopy = ItemStack.EMPTY;
        Slot theSlot = this.slots.get(slotClickedIndex);
        if (theSlot != null && theSlot.hasItem()) {
            ItemStack slotStack = theSlot.getItem();
            slotStackCopy = slotStack.copy();
            int ammoSlots = vehicle.inventory.ammoInventory.getSlots();
            int upgradeSlots = vehicle.inventory.upgradeInventory.getSlots();
            int armorSlots = vehicle.inventory.armorInventory.getSlots();
            int storageSlots = Math.min(27, vehicle.inventory.storageInventory.getSlots());
            if (slotClickedIndex < 36) {
                if (slotStackCopy.getItem() instanceof ItemAmmo) {
                    if (!this.moveItemStackTo(slotStack, 36, 36 + ammoSlots, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotStackCopy.getItem() instanceof ItemUpgrade) {
                    if (!this.moveItemStackTo(slotStack, 36 + ammoSlots, 36 + ammoSlots + upgradeSlots, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotStackCopy.getItem() instanceof ItemArmor) {
                    if (!this.moveItemStackTo(slotStack, 36 + ammoSlots + upgradeSlots,
                            36 + ammoSlots + upgradeSlots + armorSlots, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(slotStack, 36 + ammoSlots + upgradeSlots + armorSlots,
                        36 + ammoSlots + upgradeSlots + armorSlots + storageSlots, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 0, 36, true)) {
                return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) {
                theSlot.setByPlayer(ItemStack.EMPTY);
            } else {
                theSlot.setChanged();
            }
            if (slotStack.getCount() == slotStackCopy.getCount()) {
                return ItemStack.EMPTY;
            }
            theSlot.onTake(player, slotStack);
            vehicle.ammoHelper.updateAmmoCounts();
            vehicle.upgradeHelper.updateUpgrades();
        }
        return slotStackCopy;
    }

    public void nextRow() {
    }

    public void prevRow() {
    }

    @Override
    public void handlePacketData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        return this.vehicle != null && player.distanceTo(vehicle) < 8.d;
    }
}
