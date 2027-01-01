package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.inventory.InventorySlotlessBasic;
import com.skd.warhost.core.inventory.ItemQuantityMap;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 1.12 TileWarehouseStorage: slotless quantity storage. */
public class TileWarehouseStorage extends TileControlled implements IWarehouseStorageTile, com.skd.warhost.core.interfaces.IInteractableTile, com.skd.warhost.core.tile.IBlockBreakHandler {
    private static final String INVENTORY_TAG = "inventory";
    private static final String FILTER_TAG = "filterList";

    private final InventorySlotlessBasic inventory = new InventorySlotlessBasic(9 * 64);
    private final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(this::getInventoryHandler);
    private final List<WarehouseStorageFilter> filters = new ArrayList<>();
    private final Set<com.skd.warhost.automation.container.ContainerWarehouseStorage> viewers = new HashSet<>();

    public TileWarehouseStorage(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouseStorage(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STORAGE_BE.get(), pos, state);
    }

    /** 1.12 updateTile() was a no-op for warehouse storage. */
    public void tick() {
    }

    public List<WarehouseStorageFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<WarehouseStorageFilter> filters) {
        List<WarehouseStorageFilter> old = new ArrayList<>(this.filters);
        this.filters.clear();
        this.filters.addAll(filters);
        getController().ifPresent(controller -> {
            if (controller instanceof TileWarehouseBase warehouse) {
                warehouse.onStorageFilterChanged(this, old, this.filters);
            }
        });
        updateViewers();
        setChanged();
    }

    @Override
    public int getStorageAdditionSize() {
        return 9 * 64;
    }

    @Override
    public void addItems(ItemQuantityMap map) {
        inventory.getItems(map);
    }

    @Override
    public int getQuantityStored(ItemStack filter) {
        return inventory.getQuantityStored(filter);
    }

    @Override
    public int getAvailableSpaceFor(ItemStack filter) {
        return inventory.getAvailableSpaceFor(filter);
    }

    @Override
    public int extractItem(ItemStack filter, int amount) {
        int removed = inventory.extractItem(filter, amount);
        if (removed > 0) {
            setChanged();
            updateViewersForInventory();
        }
        return removed;
    }

    @Override
    public int insertItem(ItemStack filter, int amount) {
        int inserted = inventory.insertItem(filter, amount);
        if (inserted > 0) {
            setChanged();
            updateViewersForInventory();
        }
        return inserted;
    }

    public ItemStack tryAdd(ItemStack cursorStack) {
        int moved = insertItem(cursorStack, cursorStack.getCount());
        getController().ifPresent(controller -> {
            if (controller instanceof TileWarehouseBase warehouse) {
                warehouse.changeCachedQuantity(cursorStack.copyWithCount(1), moved);
            }
        });
        cursorStack.shrink(moved);
        return cursorStack.isEmpty() ? ItemStack.EMPTY : cursorStack;
    }

    public void handleSlotClick(Player player, ItemStack filter, boolean shiftClick, boolean rightClick) {
        ItemStack carried = player.containerMenu.getCarried();
        if (!shiftClick && !carried.isEmpty()) {
            ItemStack remaining = tryAdd(carried.copy());
            player.containerMenu.setCarried(remaining);
        } else {
            tryGetItem(player, filter, shiftClick, rightClick);
        }
    }

    private void tryGetItem(Player player, ItemStack filter, boolean shiftClick, boolean rightClick) {
        int stackSize = 0;
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty()) {
            stackSize = carried.getCount();
            ItemStack comparableStack = carried.copy();
            comparableStack.setCount(filter.getCount());
            if (!ItemStack.isSameItemSameComponents(filter, comparableStack)) {
                return;
            }
        }
        int count = getQuantityStored(filter);
        int toMoveMax = filter.getMaxStackSize();
        if (rightClick && toMoveMax > 1) {
            if (shiftClick) {
                toMoveMax = Math.min(stackSize + 1, toMoveMax);
            } else {
                if (toMoveMax > count) {
                    toMoveMax = count;
                }
                toMoveMax = (int) Math.ceil(toMoveMax / 2.0);
            }
        }
        int toMove = Math.min(Math.max(0, toMoveMax - stackSize), count);
        if (toMove > 0) {
            extractItem(filter, toMove);
            getController().ifPresent(controller -> {
                if (controller instanceof TileWarehouseBase warehouse) {
                    warehouse.changeCachedQuantity(filter, -toMove);
                }
            });
        }
        ItemStack newCursorStack = filter.copy();
        newCursorStack.setCount(stackSize + toMove);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            InventoryTools.updateCursorItem(serverPlayer, newCursorStack, !rightClick && shiftClick);
        }
    }

    public void onWarehouseInventoryUpdated() {
        updateViewersForInventory();
    }

    public void addViewer(com.skd.warhost.automation.container.ContainerWarehouseStorage viewer) {
        if (level != null && !level.isClientSide()) {
            viewers.add(viewer);
        }
    }

    public void removeViewer(com.skd.warhost.automation.container.ContainerWarehouseStorage viewer) {
        viewers.remove(viewer);
    }

    private void updateViewers() {
        for (com.skd.warhost.automation.container.ContainerWarehouseStorage viewer : viewers) {
            viewer.onFilterListUpdated();
        }
    }

    private void updateViewersForInventory() {
        for (com.skd.warhost.automation.container.ContainerWarehouseStorage viewer : viewers) {
            viewer.onStorageInventoryUpdated();
        }
    }

    public IItemHandler getInventoryHandler() {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return 1;
            }

            @Override
            public @NotNull ItemStack getStackInSlot(int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                int moved = simulate ? Math.min(stack.getCount(), getAvailableSpaceFor(stack)) : TileWarehouseStorage.this.insertItem(stack, stack.getCount());
                if (moved <= 0) {
                    return stack;
                }
                ItemStack remaining = stack.copy();
                remaining.shrink(moved);
                return remaining;
            }

            @Override
            public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                return ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return true;
            }
        };
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return inventoryCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
    }

    @Override
    public boolean onBlockClicked(Player player, net.minecraft.world.InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseStorage(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level != null) {
            ItemQuantityMap map = new ItemQuantityMap();
            inventory.getItems(map);
            for (ItemStack stack : map.getItems()) {
                InventoryTools.dropItemInWorld(level, stack, worldPosition);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(INVENTORY_TAG, inventory.writeToNBT(new CompoundTag()));
        tag.put(FILTER_TAG, WarehouseFilterNbt.writeStorageFilters(filters, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.readFromNBT(tag.getCompound(INVENTORY_TAG));
        filters.clear();
        filters.addAll(WarehouseFilterNbt.readStorageFilters(tag, FILTER_TAG, registries));
    }
}
