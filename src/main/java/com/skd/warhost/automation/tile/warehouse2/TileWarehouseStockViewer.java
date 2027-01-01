package com.skd.warhost.automation.tile.warehouse2;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 1.12 TileWarehouseStockViewer. */
public class TileWarehouseStockViewer extends TileControlled implements com.skd.warhost.core.interfaces.IInteractableTile {
    private static final String FILTER_TAG = "filterList";

    private final List<WarehouseStockFilter> filters = new ArrayList<>();
    private final Set<com.skd.warhost.automation.container.ContainerWarehouseStockViewer> viewers = new HashSet<>();

    public TileWarehouseStockViewer(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouseStockViewer(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_VIEWER_BE.get(), pos, state);
    }

    public List<WarehouseStockFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<WarehouseStockFilter> filters) {
        this.filters.clear();
        this.filters.addAll(filters);
        recountFilters();
        setChanged();
        updateViewers();
    }

    public void onWarehouseInventoryUpdated() {
        recountFilters();
        setChanged();
    }

    private void recountFilters() {
        getController().ifPresent(controller -> {
            if (controller instanceof TileWarehouseBase warehouse) {
                for (WarehouseStockFilter filter : filters) {
                    filter.setQuantity(filter.getFilterItem().isEmpty() ? 0 : warehouse.getCountOf(filter.getFilterItem()));
                }
            }
        });
    }

    public void addViewer(com.skd.warhost.automation.container.ContainerWarehouseStockViewer viewer) {
        viewers.add(viewer);
    }

    public void removeViewer(com.skd.warhost.automation.container.ContainerWarehouseStockViewer viewer) {
        viewers.remove(viewer);
    }

    private void updateViewers() {
        for (com.skd.warhost.automation.container.ContainerWarehouseStockViewer viewer : viewers) {
            viewer.onFiltersChanged();
        }
    }

    @Override
    public boolean onBlockClicked(Player player, net.minecraft.world.InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseStockViewer(player, worldPosition);
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(FILTER_TAG, WarehouseStockFilter.writeList(filters, registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filters.clear();
        filters.addAll(WarehouseStockFilter.readList(tag, FILTER_TAG, registries));
    }

    public static class WarehouseStockFilter {
        private static final String ITEM_TAG = "item";
        private static final String QUANTITY_TAG = "quantity";

        private ItemStack item = ItemStack.EMPTY;
        private int quantity;

        public WarehouseStockFilter() {
        }

        public WarehouseStockFilter(ItemStack item, int qty) {
            setQuantity(qty);
            setItem(item);
        }

        public void setItem(ItemStack item) {
            this.item = item.copy();
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public ItemStack getFilterItem() {
            return item;
        }

        public int getQuantity() {
            return quantity;
        }

        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            if (!item.isEmpty()) {
                tag.put(ITEM_TAG, item.save(provider));
            }
            tag.putInt(QUANTITY_TAG, quantity);
            return tag;
        }

        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
            setItem(tag.contains(ITEM_TAG) ? ItemStack.parseOptional(provider, tag.getCompound(ITEM_TAG)) : ItemStack.EMPTY);
            setQuantity(tag.getInt(QUANTITY_TAG));
        }

        public static net.minecraft.nbt.ListTag writeList(List<WarehouseStockFilter> filters, HolderLookup.Provider provider) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (WarehouseStockFilter filter : filters) {
                list.add(filter.serializeNBT(provider));
            }
            return list;
        }

        public static List<WarehouseStockFilter> readList(CompoundTag tag, String key, HolderLookup.Provider provider) {
            net.minecraft.nbt.ListTag list = tag.getList(key, net.minecraft.nbt.Tag.TAG_COMPOUND);
            List<WarehouseStockFilter> filters = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                WarehouseStockFilter filter = new WarehouseStockFilter();
                filter.deserializeNBT(provider, list.getCompound(i));
                filters.add(filter);
            }
            return filters;
        }
    }
}
