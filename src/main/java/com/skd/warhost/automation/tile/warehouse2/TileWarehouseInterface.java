package com.skd.warhost.automation.tile.warehouse2;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 1.12 TileWarehouseInterface: buffer that pushes its contents into the warehouse. */
public class TileWarehouseInterface extends TileControlled implements com.skd.warhost.core.interfaces.IInteractableTile, com.skd.warhost.core.tile.IBlockBreakHandler {
    private static final String INVENTORY_TAG = "inventory";
    private static final String FILTER_TAG = "filterList";

    private final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            recalcRequests();
        }
    };

    private final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> inventory);

    private final List<InterfaceFillRequest> fillRequests = new ArrayList<>();
    private final List<InterfaceEmptyRequest> emptyRequests = new ArrayList<>();
    private final List<WarehouseInterfaceFilter> filters = new ArrayList<>();
    private final Set<com.skd.warhost.automation.container.ContainerWarehouseInterface> viewers = new HashSet<>();

    public TileWarehouseInterface(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouseInterface(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_INTERFACE_BE.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public List<WarehouseInterfaceFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<WarehouseInterfaceFilter> filters) {
        this.filters.clear();
        this.filters.addAll(filters);
        recalcRequests();
        updateViewers();
        setChanged();
    }

    public List<InterfaceFillRequest> getFillRequests() {
        return fillRequests;
    }

    public List<InterfaceEmptyRequest> getEmptyRequests() {
        return emptyRequests;
    }

    public void recalcRequests() {
        if (level == null || level.isClientSide()) {
            return;
        }
        fillRequests.clear();
        emptyRequests.clear();
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (!matchesFilter(stack)) {
                emptyRequests.add(new InterfaceEmptyRequest(slot, stack.getCount()));
            } else {
                int count = com.skd.warhost.core.util.InventoryTools.getCountOf(inventory, stack);
                int max = getFilterQuantity(stack);
                if (count > max) {
                    emptyRequests.add(new InterfaceEmptyRequest(slot, count - max));
                }
            }
        }
        for (WarehouseInterfaceFilter filter : filters) {
            if (filter.getFilterItem().isEmpty()) {
                continue;
            }
            int count = com.skd.warhost.core.util.InventoryTools.getCountOf(inventory, filter.getFilterItem());
            if (count < filter.getFilterQuantity()) {
                fillRequests.add(new InterfaceFillRequest(filter.getFilterItem().copy(), filter.getFilterQuantity() - count));
            }
        }
        getController().ifPresent(controller -> {
            if (controller instanceof TileWarehouseBase warehouse) {
                warehouse.onIterfaceInventoryChanged(this);
            }
        });
    }

    private boolean matchesFilter(ItemStack stack) {
        for (WarehouseInterfaceFilter filter : filters) {
            if (filter.apply(stack)) {
                return true;
            }
        }
        return false;
    }

    private int getFilterQuantity(ItemStack stack) {
        int qty = 0;
        for (WarehouseInterfaceFilter filter : filters) {
            if (filter.apply(stack)) {
                qty += filter.getFilterQuantity();
            }
        }
        return qty;
    }

    public void addViewer(com.skd.warhost.automation.container.ContainerWarehouseInterface viewer) {
        if (level != null && !level.isClientSide()) {
            viewers.add(viewer);
        }
    }

    public void removeViewer(com.skd.warhost.automation.container.ContainerWarehouseInterface viewer) {
        viewers.remove(viewer);
    }

    private void updateViewers() {
        for (com.skd.warhost.automation.container.ContainerWarehouseInterface viewer : viewers) {
            viewer.onInterfaceFiltersChanged();
        }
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
    public boolean onBlockClicked(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseInterface(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level != null) {
            com.skd.warhost.core.util.InventoryTools.dropItemsInWorld(level, inventory, worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(INVENTORY_TAG, inventory.serializeNBT(registries));
        tag.put(FILTER_TAG, WarehouseFilterNbt.writeInterfaceFilters(filters, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound(INVENTORY_TAG));
        filters.clear();
        filters.addAll(WarehouseFilterNbt.readInterfaceFilters(tag, FILTER_TAG, registries));
    }

    public static class InterfaceFillRequest {
        final ItemStack requestedItem;
        final int requestAmount;

        private InterfaceFillRequest(ItemStack item, int amount) {
            requestedItem = item;
            requestAmount = amount;
        }
    }

    public static class InterfaceEmptyRequest {
        final int slotNum;
        final int count;

        private InterfaceEmptyRequest(int slot, int count) {
            slotNum = slot;
            this.count = count;
        }
    }
}
