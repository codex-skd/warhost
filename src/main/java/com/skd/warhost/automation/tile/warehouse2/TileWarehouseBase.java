package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.automation.container.ContainerWarehouseControl;
import com.skd.warhost.automation.container.ContainerWarehouseCraftingStation;
import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.inventory.ItemQuantityMap;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.WorldTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 1.12 TileWarehouseBase: storage network scanning, cached quantities and interface transfer. */
public abstract class TileWarehouseBase extends WorksiteBounded implements IControllerTile {
    private static final String CACHE_TAG = "cachedItems";

    private boolean initialised;
    protected final Set<TileWarehouseStorage> storageTiles = new HashSet<>();
    protected final Set<TileWarehouseInterface> interfaceTiles = new HashSet<>();
    protected final ItemQuantityMap cachedItemMap = new ItemQuantityMap();
    private final Set<ContainerWarehouseControl> viewers = new HashSet<>();
    private final Set<ContainerWarehouseCraftingStation> craftingViewers = new HashSet<>();
    private int scanCooldown;

    protected TileWarehouseBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public BlockPos getPosisition() {
        return worldPosition;
    }

    @Override
    public int getBoundsMaxHeight() {
        return 3;
    }

    @Override
    public com.skd.warhost.core.interfaces.IWorkSite.WorkType getWorkType() {
        return com.skd.warhost.core.interfaces.IWorkSite.WorkType.CRAFTING;
    }

    @Override
    protected void updateWorksite() {
        if (level == null || level.isClientSide()) {
            return;
        }
        ensureDefaultBounds();
        if (!initialised || --scanCooldown <= 0) {
            scanCooldown = 40;
            scanForTiles();
            recountInventory();
            initialised = true;
        }
        for (TileWarehouseInterface warehouseInterface : new HashSet<>(interfaceTiles)) {
            IItemHandler handler = warehouseInterface.getInventory();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    ItemStack remaining = tryAddToStorage(stack.copy());
                    handler.extractItem(slot, stack.getCount() - remaining.getCount(), false);
                }
            }
        }
    }

    private void scanForTiles() {
        storageTiles.clear();
        interfaceTiles.clear();
        List<BlockEntity> tiles = WorldTools.getTileEntitiesInArea(level, bbMin.getX(), bbMin.getY(), bbMin.getZ(),
                bbMax.getX(), bbMax.getY() + 3, bbMax.getZ());
        for (BlockEntity tile : tiles) {
            if (tile == this) {
                continue;
            }
            if (tile instanceof TileWarehouseStorage storage) {
                storageTiles.add(storage);
                storage.setController(this);
            } else if (tile instanceof TileWarehouseInterface warehouseInterface) {
                interfaceTiles.add(warehouseInterface);
                warehouseInterface.setController(this);
            } else if (tile instanceof TileControlled controlled) {
                controlled.setController(this);
            }
        }
    }

    private void recountInventory() {
        cachedItemMap.clear();
        for (TileWarehouseStorage storage : storageTiles) {
            storage.addItems(cachedItemMap);
        }
    }

    public ItemStack tryAddToStorage(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        for (TileWarehouseStorage storage : storageTiles) {
            int moved = storage.insertItem(stack, stack.getCount());
            if (moved > 0) {
                ItemStack filter = stack.copyWithCount(1);
                cachedItemMap.addCount(filter, moved);
                stack.shrink(moved);
            }
            if (stack.isEmpty()) {
                break;
            }
        }
        return stack;
    }

    public ItemStack tryRemoveFromStorage(ItemStack filter, int count) {
        if (filter.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        int removed = 0;
        for (TileWarehouseStorage storage : storageTiles) {
            int found = storage.getQuantityStored(filter);
            int take = Math.min(found, count - removed);
            if (take > 0) {
                removed += storage.extractItem(filter, take);
            }
            if (removed >= count) {
                break;
            }
        }
        if (removed == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = filter.copy();
        result.setCount(removed);
        cachedItemMap.decreaseCount(filter, removed);
        return result;
    }

    public int getCountOf(ItemStack stack) {
        return cachedItemMap.getCount(stack);
    }

    public void changeCachedQuantity(ItemStack filter, int change) {
        if (change > 0) {
            cachedItemMap.addCount(filter, change);
        } else {
            cachedItemMap.decreaseCount(filter, -change);
        }
        informViewers();
    }

    public void getItems(ItemQuantityMap map) {
        map.addAll(cachedItemMap);
    }

    public void clearItemCache() {
        cachedItemMap.clear();
    }

    public void addItemsToCache(ItemQuantityMap map) {
        cachedItemMap.addAll(map);
    }

    public void addControlledTile(TileControlled tile) {
        if (tile != null) {
            tile.setController(this);
        }
    }

    public void onIterfaceInventoryChanged(TileWarehouseInterface warehouseInterface) {
        // Interface requests are recalculated on the next warehouse tick.
    }

    public void onStorageFilterChanged(TileWarehouseStorage storage, List<WarehouseStorageFilter> oldFilters, List<WarehouseStorageFilter> newFilters) {
        recountInventory();
        informViewers();
    }

    public void addViewer(ContainerWarehouseControl viewer) {
        if (level != null && !level.isClientSide()) {
            viewers.add(viewer);
        }
    }

    public void removeViewer(ContainerWarehouseControl viewer) {
        viewers.remove(viewer);
    }

    public void addCraftingViewer(ContainerWarehouseCraftingStation viewer) {
        if (level != null && !level.isClientSide()) {
            craftingViewers.add(viewer);
        }
    }

    public void removeCraftingViewer(ContainerWarehouseCraftingStation viewer) {
        craftingViewers.remove(viewer);
    }

    private void informViewers() {
        for (ContainerWarehouseControl viewer : viewers) {
            viewer.onWarehouseInventoryUpdated();
        }
        for (ContainerWarehouseCraftingStation viewer : craftingViewers) {
            viewer.onWarehouseInventoryUpdated();
        }
        for (TileWarehouseStorage storage : storageTiles) {
            storage.onWarehouseInventoryUpdated();
        }
    }

    public IItemHandlerModifiable getItemHandler() {
        NonNullList<ItemStack> cachedItems = cachedItemMap.getItems();
        for (int i = 0; i < 10; i++) {
            cachedItems.add(ItemStack.EMPTY);
        }
        return new WarehouseItemHandler(cachedItems);
    }

    private class WarehouseItemHandler implements IItemHandlerModifiable {
        private final NonNullList<ItemStack> cachedItems;

        private WarehouseItemHandler(NonNullList<ItemStack> cachedItems) {
            this.cachedItems = cachedItems;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (slot < 0 || slot >= cachedItems.size()) {
                return;
            }
            ItemStack currentStack = cachedItems.get(slot);
            if (currentStack.isEmpty()) {
                insertItem(slot, stack, false);
            } else {
                int countChange = stack.getCount() - currentStack.getCount();
                if (countChange > 0) {
                    ItemStack copy = stack.copy();
                    copy.setCount(countChange);
                    insertItem(slot, copy, false);
                } else if (countChange < 0) {
                    extractItem(slot, -countChange, false);
                }
            }
        }

        @Override
        public int getSlots() {
            return cachedItems.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot >= 0 && slot < cachedItems.size() ? cachedItems.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot < 0 || slot >= cachedItems.size() || stack.isEmpty()) {
                return stack;
            }
            ItemStack cachedStack = cachedItems.get(slot);
            if (!cachedStack.isEmpty() && !InventoryTools.doItemStacksMatchRelaxed(stack, cachedStack)) {
                return stack;
            }
            int maxToAdd = Math.min(stack.getMaxStackSize() - cachedStack.getCount(), stack.getCount());
            if (maxToAdd <= 0) {
                return stack;
            }
            if (!simulate) {
                ItemStack remaining = tryAddToStorage(stack.copyWithCount(maxToAdd));
                int added = maxToAdd - remaining.getCount();
                cachedStack.setCount(cachedStack.getCount() + added);
                ItemStack ret = stack.copy();
                ret.shrink(added);
                return ret;
            }
            ItemStack ret = stack.copy();
            ret.shrink(maxToAdd);
            return ret;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot >= cachedItems.size() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack cachedStack = cachedItems.get(slot);
            if (cachedStack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int maxToRemove = Math.min(cachedStack.getCount(), amount);
            ItemStack result = simulate ? cachedStack.copyWithCount(maxToRemove) : tryRemoveFromStorage(cachedStack, maxToRemove);
            if (!simulate) {
                cachedStack.shrink(result.getCount());
            }
            return result;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    public ItemQuantityMap getCachedItemMap() {
        return cachedItemMap;
    }

    public int getMaxStorage() {
        int max = 0;
        for (TileWarehouseStorage storage : storageTiles) {
            max += storage.getStorageAdditionSize();
        }
        return max;
    }

    @Override
    protected boolean processWork() {
        return false;
    }

    @Override
    public boolean onBlockClicked(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (level != null && !level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseControl(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        super.onBlockBroken(state);
        if (level != null) {
            for (TileWarehouseStorage storage : storageTiles) {
                storage.onBlockBroken(state);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(CACHE_TAG, cachedItemMap.writeToNBT(new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cachedItemMap.readFromNBT(tag.getCompound(CACHE_TAG));
    }
}
