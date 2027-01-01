package com.skd.warhost.core.container;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.item.ItemBackpack;
import com.skd.warhost.core.inventory.ItemHandlerBackpack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

public class ContainerBackpack extends ContainerBase {
    private final ItemStack backpackStack;
    public final int backpackSlotIndex;
    public final InteractionHand hand;
    public final int guiHeight;

    private final ItemHandlerBackpack handler;

    public ContainerBackpack(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public ContainerBackpack(int containerId, Inventory inventory, InteractionHand hand) {
        super(Registration.BACKPACK_MENU.get(), inventory.player, containerId, net.minecraft.world.inventory.ContainerLevelAccess.NULL, null);
        this.hand = hand;
        this.backpackStack = inventory.player.getItemInHand(hand);
        this.backpackSlotIndex = hand == InteractionHand.MAIN_HAND ? inventory.selected : -1;
        this.handler = new ItemHandlerBackpack(backpackStack, ItemBackpack.getSlots(backpackStack),
                stack -> !(stack.getItem() instanceof ItemBackpack));

        for (int i = 0; i < handler.getSlots(); i++) {
            int xPos = (i % 9) * 18 + 8;
            int yPos = (i / 9) * 18 + 8;
            addSlot(new SlotItemHandler(handler, i, xPos, yPos) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return !(stack.getItem() instanceof ItemBackpack) && super.mayPlace(stack);
                }
            });
        }
        int height = (ItemBackpack.getSize(backpackStack) + 1) * 18 + 8;
        this.guiHeight = addPlayerSlots(height + 8) + 8;
    }

    @Override
    protected int addPlayerSlots(int tx, int ty, int gap) {
        for (int x = 0; x < 9; x++) {
            if (x == backpackSlotIndex) {
                continue;
            }
            addSlot(new Slot(player.getInventory(), x, tx + x * 18, ty + gap + 3 * 18));
        }
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                int slotNum = y * 9 + x + 9;
                addSlot(new Slot(player.getInventory(), slotNum, tx + x * 18, ty + y * 18));
            }
        }
        playerSlots = 35;
        return ty + (4 * 18) + gap;
    }

    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slotClickedIndex) {
        ItemStack slotStackCopy = ItemStack.EMPTY;
        Slot theSlot = this.getSlot(slotClickedIndex);
        int size = handler.getSlots();
        if (theSlot != null && theSlot.hasItem()) {
            ItemStack slotStack = theSlot.getItem();
            slotStackCopy = slotStack.copy();
            if (slotClickedIndex < size) {
                if (!this.moveItemStackTo(slotStack, size, size + playerSlots, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotStack, 0, size, false)) {
                return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) {
                theSlot.set(ItemStack.EMPTY);
            } else {
                theSlot.setChanged();
            }
            if (slotStack.getCount() == slotStackCopy.getCount()) {
                return ItemStack.EMPTY;
            }
            theSlot.onTake(player, slotStack);
        }
        return slotStackCopy;
    }
}
