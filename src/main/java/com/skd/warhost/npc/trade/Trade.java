package com.skd.warhost.npc.trade;

import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.PlayerMainInvWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class Trade {
    protected NonNullList<ItemStack> input = NonNullList.withSize(size(), ItemStack.EMPTY);
    protected NonNullList<ItemStack> output = NonNullList.withSize(size(), ItemStack.EMPTY);

    public int size() {
        return 9;
    }

    public ItemStack getInputStack(int index) {
        return input.get(index);
    }

    public List<ItemStack> getInput() {
        return input;
    }

    public ItemStack getOutputStack(int index) {
        return output.get(index);
    }

    public List<ItemStack> getOutput() {
        return output;
    }

    public void setInputStack(int index, ItemStack stack) {
        input.set(index, stack);
    }

    public void setOutputStack(int index, ItemStack stack) {
        output.set(index, stack);
    }

    public boolean performTrade(Player player, @Nullable IItemHandler storage) {
        NonNullList<ItemStack> list = NonNullList.create();
        for (ItemStack temp : input) {
            if (!temp.isEmpty()) {
                list.add(temp.copy());
            }
        }
        for (ItemStack stack : InventoryTools.compactStackList(list)) {
            if (!hasEnoughOf(player, stack)) {
                return false;
            }
        }
        doTrade(player, storage);
        return true;
    }

    private boolean hasEnoughOf(Player player, ItemStack stack) {
        IItemHandler handler = new PlayerMainInvWrapper(player.getInventory());
        return InventoryTools.getCountOf(handler, stack) >= stack.getCount();
    }

    protected void doTrade(Player player, @Nullable IItemHandler storage) {
        IItemHandler playerInventory = new PlayerMainInvWrapper(player.getInventory());
        for (ItemStack inputStack : input) {
            if (inputStack.isEmpty()) {
                continue;
            }
            ItemStack result = InventoryTools.removeItems(playerInventory, inputStack, inputStack.getCount());
            if (!result.isEmpty() && storage != null) {
                InventoryTools.mergeItemStack(storage, result);
            }
        }
        for (ItemStack outputStack : output) {
            if (outputStack.isEmpty()) {
                continue;
            }
            if (storage != null) {
                outputStack = InventoryTools.removeItems(storage, outputStack, outputStack.getCount());
            } else {
                outputStack = outputStack.copy();
            }
            outputStack = InventoryTools.mergeItemStack(playerInventory, outputStack);
            if (!outputStack.isEmpty() && !player.level().isClientSide()) {
                player.drop(outputStack, false);
            }
        }
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        ListTag list = new ListTag();
        for (int i = 0; i < input.size(); i++) {
            if (input.get(i).isEmpty()) {
                continue;
            }
            CompoundTag itemTag = NpcItemStackNbt.write(input.get(i));
            itemTag.putInt("slot", i);
            list.add(itemTag);
        }
        tag.put("inputItems", list);

        list = new ListTag();
        for (int i = 0; i < output.size(); i++) {
            if (output.get(i).isEmpty()) {
                continue;
            }
            CompoundTag itemTag = NpcItemStackNbt.write(output.get(i));
            itemTag.putInt("slot", i);
            list.add(itemTag);
        }
        tag.put("outputItems", list);
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        ListTag inputList = tag.getList("inputItems", Tag.TAG_COMPOUND);
        for (int i = 0; i < inputList.size(); i++) {
            CompoundTag itemTag = inputList.getCompound(i);
            input.set(itemTag.getInt("slot"), NpcItemStackNbt.read(itemTag));
        }

        ListTag outputList = tag.getList("outputItems", Tag.TAG_COMPOUND);
        for (int i = 0; i < outputList.size(); i++) {
            CompoundTag itemTag = outputList.getCompound(i);
            output.set(itemTag.getInt("slot"), NpcItemStackNbt.read(itemTag));
        }
    }

    public boolean isValid() {
        return input.stream().anyMatch(s -> !s.isEmpty()) && output.stream().anyMatch(s -> !s.isEmpty());
    }
}
