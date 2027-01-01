package com.skd.warhost.core.tile;

import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 3x3 crafting memory used by the engineering/research stations. The recipe lookup itself lives in
 * the crafting module (step C1b); this class only keeps the slots and a recipe reference alive.
 */
public class CraftingRecipeMemory {
    private final BlockEntity tileEntity;
    @Nullable
    private ICraftingRecipe recipe;

    public final ItemStackHandler bookSlot = new ItemStackHandler(1) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return getResearcherName(stack) != null ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        protected void onContentsChanged(int slot) {
            tileEntity.setChanged();
        }
    };
    public final ResultContainer outputSlot = new ResultContainer();
    public final TransientCraftingContainer craftMatrix;

    public CraftingRecipeMemory(BlockEntity tileEntity) {
        this.tileEntity = tileEntity;
        this.craftMatrix = new TransientCraftingContainer(new DummyMenu(), 3, 3) {
            @Override
            public void setItem(int slot, ItemStack stack) {
                super.setItem(slot, stack);
                tileEntity.setChanged();
                updateOutput();
            }

            @Override
            public ItemStack removeItem(int slot, int amount) {
                ItemStack ret = super.removeItem(slot, amount);
                tileEntity.setChanged();
                updateOutput();
                return ret;
            }
        };
    }

    public List<ItemStack> getCraftingStacks() {
        return craftMatrix.getItems();
    }

    public void dropInventory() {
        if (tileEntity.getLevel() != null) {
            InventoryTools.dropItemsInWorld(tileEntity.getLevel(), bookSlot, tileEntity.getBlockPos());
            InventoryTools.dropItemsInWorld(tileEntity.getLevel(), craftMatrix, tileEntity.getBlockPos());
        }
    }

    @Nullable
    public String getCrafterName() {
        return getResearcherName(bookSlot.getStackInSlot(0));
    }

    @Nullable
    public static String getResearcherName(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof com.skd.warhost.core.item.ItemResearchBook)) {
            return null;
        }
        CompoundTag data = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return data.contains("researcherName") ? data.getString("researcherName")
                : (data.contains("researcher") ? data.getString("researcher") : null);
    }

    public void readFromNBT(CompoundTag tag, HolderLookup.Provider provider) {
        bookSlot.deserializeNBT(provider, tag.getCompound("bookSlot"));
        InventoryTools.readInventoryFromNBT(outputSlot, tag.getCompound("outputSlot"), provider);
        NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(tag.getCompound("craftMatrix"), items, provider);
        for (int i = 0; i < items.size(); i++) {
            craftMatrix.setItem(i, items.get(i));
        }
        recipe = null;
    }

    public CompoundTag writeToNBT(CompoundTag tag, HolderLookup.Provider provider) {
        tag.put("bookSlot", bookSlot.serializeNBT(provider));
        tag.put("outputSlot", InventoryTools.writeInventoryToNBT(outputSlot, new CompoundTag(), provider));
        tag.put("craftMatrix", InventoryTools.writeInventoryToNBT(new SimpleCraftingContainer(craftMatrix), new CompoundTag(), provider));
        return tag;
    }

    public void setRecipe(@Nullable ICraftingRecipe recipe) {
        this.recipe = recipe;
        updateOutput();
    }

    @Nullable
    public ICraftingRecipe getRecipe() {
        return recipe;
    }

    private void updateOutput() {
        if (recipe == null || tileEntity.getLevel() == null) {
            outputSlot.setItem(0, ItemStack.EMPTY);
            return;
        }
        CraftingInput input = CraftingInput.of(3, 3, craftMatrix.getItems());
        outputSlot.setItem(0, recipe.getCraftingResult(input));
    }

    public ItemStack getCraftingResult() {
        return outputSlot.getItem(0);
    }

    public NonNullList<ItemStack> getRemainingItems() {
        NonNullList<ItemStack> ret = NonNullList.withSize(9, ItemStack.EMPTY);
        if (recipe == null) {
            return ret;
        }
        // CraftingInput trims empty rows and columns: put each remainder back in its grid slot.
        CraftingInput.Positioned positioned = CraftingInput.ofPositioned(3, 3, craftMatrix.getItems());
        CraftingInput input = positioned.input();
        NonNullList<ItemStack> remaining = recipe.getRemainingItems(input);
        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                int index = y * input.width() + x;
                if (index < remaining.size()) {
                    ret.set((y + positioned.top()) * 3 + x + positioned.left(), remaining.get(index));
                }
            }
        }
        return ret;
    }

    public void consumeIngredients(Player player) {
        NonNullList<ItemStack> remaining = getRemainingItems();
        for (int i = 0; i < craftMatrix.getContainerSize(); i++) {
            ItemStack stack = craftMatrix.getItem(i);
            if (!stack.isEmpty()) {
                craftMatrix.removeItem(i, 1);
            }
            ItemStack remainingStack = remaining.get(i);
            if (!remainingStack.isEmpty()) {
                if (craftMatrix.getItem(i).isEmpty()) {
                    craftMatrix.setItem(i, remainingStack);
                } else if (!player.getInventory().add(remainingStack)) {
                    player.drop(remainingStack, false);
                }
            }
        }
    }

    /** Adapts a CraftingContainer to the Container API used by InventoryTools. */
    private static final class SimpleCraftingContainer implements net.minecraft.world.Container {
        private final CraftingContainer delegate;

        private SimpleCraftingContainer(CraftingContainer delegate) {
            this.delegate = delegate;
        }

        @Override
        public int getContainerSize() {
            return delegate.getContainerSize();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return delegate.getItem(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return delegate.removeItem(slot, amount);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return delegate.removeItemNoUpdate(slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            delegate.setItem(slot, stack);
        }

        @Override
        public void setChanged() {
            delegate.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return delegate.stillValid(player);
        }

        @Override
        public void clearContent() {
            delegate.clearContent();
        }
    }

    private static final class DummyMenu extends AbstractContainerMenu {
        private DummyMenu() {
            super(null, 0);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
