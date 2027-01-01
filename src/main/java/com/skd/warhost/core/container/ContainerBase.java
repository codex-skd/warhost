package com.skd.warhost.core.container;

import com.skd.warhost.core.interfaces.IContainerGuiCallback;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketGui;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;

public abstract class ContainerBase extends AbstractContainerMenu {
    public final Player player;
    private final ContainerLevelAccess access;
    @Nullable
    private final Block block;
    private IContainerGuiCallback gui;
    public int playerSlots = 0;

    protected ContainerBase(@Nullable MenuType<?> menuType, Player player, int containerId) {
        this(menuType, player, containerId, ContainerLevelAccess.NULL, null);
    }

    protected ContainerBase(@Nullable MenuType<?> menuType, Player player, int containerId, ContainerLevelAccess access, @Nullable Block block) {
        super(menuType, containerId);
        this.player = player;
        this.access = access;
        this.block = block;
    }

    protected ContainerBase(Player player, int containerId) {
        this(null, player, containerId);
    }

    public final void setGui(IContainerGuiCallback gui) {
        this.gui = gui;
    }

    protected int addPlayerSlots(int tx, int ty, int gap) {
        for (int x = 0; x < 9; x++) {
            addSlot(new Slot(player.getInventory(), x, tx + x * 18, ty + gap + 3 * 18));
        }
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                int slotNum = y * 9 + x + 9;
                addSlot(new Slot(player.getInventory(), slotNum, tx + x * 18, ty + y * 18));
            }
        }
        playerSlots = 36;
        return ty + (4 * 18) + gap;
    }

    protected int addPlayerSlots(int ty) {
        return addPlayerSlots(8, ty, 4);
    }

    protected int addPlayerSlots() {
        return addPlayerSlots(8, 240 - 4 - 8 - 4 * 18, 4);
    }

    protected final void sendDataToGui(CompoundTag data) {
        if (!player.level().isClientSide()) {
            CompoundTag wrapper = new CompoundTag();
            wrapper.put("gui", data);
            NetworkHandler.sendToPlayer(player, new PacketGui(wrapper));
        }
    }

    protected void sendDataToServer(String tagName, Tag tag) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.put(tagName, tag);
        sendDataToServer(compoundTag);
    }

    protected void sendDataToServer(CompoundTag data) {
        if (player.level().isClientSide()) {
            NetworkHandler.sendToServer(new PacketGui(data));
        }
    }

    protected void sendDataToClient(CompoundTag data) {
        if (!player.level().isClientSide()) {
            NetworkHandler.sendToPlayer(player, new PacketGui(data));
        }
    }

    public final void onPacketData(CompoundTag data) {
        if (data.contains("gui")) {
            if (gui != null) {
                gui.handlePacketData(data.getCompound("gui"));
            }
        } else {
            handlePacketData(data);
        }
    }

    public void sendInitData() {
    }

    public void handlePacketData(CompoundTag tag) {
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.block == null) {
            return true;
        }
        return AbstractContainerMenu.stillValid(this.access, player, this.block);
    }

    public void refreshGui() {
        if (gui != null) {
            gui.refreshGui();
        }
    }

    private final java.util.List<Slot> removedSlots = new java.util.ArrayList<>();

    public void removeSlots() {
        removedSlots.clear();
        removedSlots.addAll(this.slots);
        this.slots.clear();
    }

    public void addSlots() {
        if (removedSlots.isEmpty()) {
            return;
        }
        this.slots.addAll(removedSlots);
        removedSlots.clear();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size() || this.playerSlots <= 0) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int containerSlots = this.slots.size() - this.playerSlots;
        boolean moved;
        if (index < containerSlots) {
            moved = this.moveItemStackTo(stack, containerSlots, this.slots.size(), true);
        } else {
            moved = this.moveItemStackTo(stack, 0, containerSlots, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}
