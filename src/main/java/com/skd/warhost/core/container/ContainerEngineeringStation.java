package com.skd.warhost.core.container;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.tile.CraftingRecipeMemory;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;
import com.skd.warhost.core.inventory.compat.CombinedInvWrapper;
import com.skd.warhost.core.inventory.compat.InvWrapper;
import com.skd.warhost.core.inventory.compat.PlayerInvWrapper;

public class ContainerEngineeringStation extends ContainerTileBase<com.skd.warhost.structure.block.entity.TileEngineeringStation> implements ICraftingContainer {
    private static final int BOOK_SLOT = 1;
    private static final int CRAFTING_SLOT = 0;
    public final ContainerCraftingRecipeMemory containerCrafting;
    private int currentCraftTotalSize = 0;

    public ContainerEngineeringStation(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerEngineeringStation(int containerId, Inventory inventory, BlockPos pos) {
        this(containerId, inventory, pos, inventory.player.level() == null ? ContainerLevelAccess.NULL
                : ContainerLevelAccess.create(inventory.player.level(), pos));
    }

    private ContainerEngineeringStation(int containerId, Inventory inventory, BlockPos pos, ContainerLevelAccess access) {
        super(Registration.ENGINEERING_STATION_MENU.get(), inventory, containerId, pos, access, Registration.ENGINEERING_STATION.get());

        containerCrafting = new ContainerCraftingRecipeMemory(tileEntity.craftingRecipeMemory, inventory.player) {
            @Override
            protected OnTakeResult handleOnTake(Player player, ItemStack stack) {
                ICraftingRecipe recipe = tileEntity.craftingRecipeMemory.getRecipe();
                if (recipe == null) {
                    return new OnTakeResult(InteractionResult.PASS, stack);
                }
                CraftingInput craftInput = CraftingInput.of(3, 3, containerCrafting.getCraftingStacks());
                NonNullList<ItemStack> reusableStacks = AWCraftingManager.getReusableStacks(recipe, craftInput);
                java.util.List<ItemStack> resources = InventoryTools.removeItems(
                        AWCraftingManager.getRecipeInventoryMatch(recipe, containerCrafting.getCraftingStacks(),
                                new CombinedInvWrapper(tileEntity.extraSlots, new ItemStackHandler(reusableStacks))), reusableStacks);
                if (!resources.isEmpty()) {
                    InventoryTools.removeItems(tileEntity.extraSlots, resources);
                    NonNullList<ItemStack> remainingItems = recipe.getRemainingItems(CraftingInput.of(3, 3, resources));
                    java.util.List<ItemStack> remaining = InventoryTools.removeItems(remainingItems, reusableStacks);
                    InventoryTools.insertOrDropItems(tileEntity.extraSlots, remaining, tileEntity.getLevel(), tileEntity.getBlockPos());
                    return new OnTakeResult(InteractionResult.SUCCESS, stack);
                }
                return new OnTakeResult(InteractionResult.PASS, stack);
            }

            @Override
            protected boolean canTakeStackFromOutput(Player player) {
                return true;
            }
        };
        for (Slot slot : containerCrafting.getSlots()) {
            addSlot(slot);
        }

        for (int y1 = 0; y1 < 2; y1++) {
            int y2 = y1 * 18 + 8 + 3 * 18 + 4;
            for (int x1 = 0; x1 < 9; x1++) {
                int x2 = x1 * 18 + 8;
                int slotNum = y1 * 9 + x1;
                addSlot(new SlotItemHandler(tileEntity.extraSlots, slotNum, x2, y2));
            }
        }

        int y1 = 8 + 3 * 18 + 8 + 2 * 18 + 4;
        this.addPlayerSlots(y1);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("recipe")) {
            containerCrafting.handleRecipeUpdate(tag);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotClickedIndex) {
        if (slotClickedIndex == CRAFTING_SLOT && !updateAndCheckCraftStackOrLessInTotal()) {
            return ItemStack.EMPTY;
        }
        ItemStack slotStackCopy = ItemStack.EMPTY;
        Slot theSlot = this.getSlot(slotClickedIndex);
        if (theSlot != null && theSlot.hasItem()) {
            ItemStack slotStack = theSlot.getItem();
            slotStackCopy = slotStack.copy();
            int craftSlotStart = 2;
            int storageSlotsStart = craftSlotStart + 9;
            int playerSlotStart = storageSlotsStart + tileEntity.extraSlots.getSlots();
            int playerSlotEnd = playerSlotStart + playerSlots;
            if (slotClickedIndex < craftSlotStart) {
                if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotClickedIndex < storageSlotsStart) {
                if (!this.moveItemStackTo(slotStack, storageSlotsStart, playerSlotStart, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotClickedIndex < playerSlotStart) {
                if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotClickedIndex < playerSlotEnd && !moveItemStackTo(slotStack, BOOK_SLOT, BOOK_SLOT + 1, false)
                    && !this.moveItemStackTo(slotStack, storageSlotsStart, playerSlotStart, false)) {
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

    private boolean updateAndCheckCraftStackOrLessInTotal() {
        ItemStack craftedStack = getSlot(CRAFTING_SLOT).getItem();
        currentCraftTotalSize += craftedStack.getCount();
        return currentCraftTotalSize <= craftedStack.getMaxStackSize();
    }

    @Override
    public ContainerCraftingRecipeMemory getCraftingMemoryContainer() {
        return containerCrafting;
    }

    @Override
    public IItemHandlerModifiable[] getInventories() {
        return new IItemHandlerModifiable[]{tileEntity.extraSlots, new PlayerInvWrapper(player.getInventory())};
    }

    @Override
    public boolean pushCraftingMatrixToInventories() {
        IItemHandler craftMatrixWrapper = new InvWrapper(tileEntity.craftingRecipeMemory.craftMatrix);
        java.util.List<ItemStack> craftingItems = InventoryTools.getItems(craftMatrixWrapper);
        IItemHandler inventories = new CombinedInvWrapper(tileEntity.extraSlots, new PlayerInvWrapper(player.getInventory()));
        if (InventoryTools.insertItems(inventories, craftingItems, true).isEmpty()) {
            InventoryTools.insertItems(inventories, craftingItems, false);
            InventoryTools.removeItems(craftMatrixWrapper, craftingItems);
            return true;
        }
        return false;
    }
}
