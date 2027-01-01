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

/** 1.12 TileWarehouseStockLinker. */
public class TileWarehouseStockLinker extends TileControlled implements com.skd.warhost.core.interfaces.IInteractableTile {
    private static final String FILTER_TAG = "filterList";

    private final List<WarehouseStockFilter> filters = new ArrayList<>();
    private final Set<com.skd.warhost.automation.container.ContainerWarehouseStockLinker> viewers = new HashSet<>();

    public TileWarehouseStockLinker(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouseStockLinker(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_STOCK_LINKER_BE.get(), pos, state);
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

    public void addViewer(com.skd.warhost.automation.container.ContainerWarehouseStockLinker viewer) {
        viewers.add(viewer);
    }

    public void removeViewer(com.skd.warhost.automation.container.ContainerWarehouseStockLinker viewer) {
        viewers.remove(viewer);
    }

    private void updateViewers() {
        for (com.skd.warhost.automation.container.ContainerWarehouseStockLinker viewer : viewers) {
            viewer.onFiltersChanged();
        }
    }

    @Override
    public boolean onBlockClicked(Player player, net.minecraft.world.InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseStockLinker(player, worldPosition);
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
        private static final String EQUALITY_TAG = "equality_sign";
        private static final String COMPARE_VALUE_TAG = "compare_value";

        private ItemStack item = ItemStack.EMPTY;
        public EqualitySignType equalitySignType = EqualitySignType.EQUAL_TO;
        public int compareValue;
        public int quantity;

        public WarehouseStockFilter() {
        }

        public WarehouseStockFilter(ItemStack item, int equalitySign, int qty, int compareValue) {
            setItem(item);
            setEqualitySignType((byte) equalitySign);
            setQuantity(qty);
            setCompareValue(compareValue);
        }

        public void setItem(ItemStack item) {
            this.item = item.copy();
        }

        private void setEqualitySignType(byte equalitySignType) {
            this.equalitySignType = EqualitySignType.values()[Math.floorMod(equalitySignType, EqualitySignType.values().length)];
        }

        private void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public void setCompareValue(int compareValue) {
            this.compareValue = compareValue;
        }

        public ItemStack getFilterItem() {
            return item;
        }

        public EqualitySignType getEqualitySignType() {
            return equalitySignType;
        }

        public int getCompareValue() {
            return compareValue;
        }

        public int getQuantity() {
            return quantity;
        }

        public void changeEqualitySign(boolean isRmb) {
            equalitySignType = isRmb ? equalitySignType.previous() : equalitySignType.next();
        }

        public boolean handleEqualitySign() {
            int compare = compareValue;
            if (compare == 0) {
                return false;
            }
            return switch (equalitySignType) {
                case EQUAL_TO -> quantity == compare;
                case GREATER_THAN -> quantity > compare;
                case LESS_THAN -> quantity < compare;
                case GREATER_THAN_OR_EQUAL_TO -> quantity >= compare;
                case LESS_THAN_OR_EQUAL_TO -> quantity <= compare;
            };
        }

        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            CompoundTag tag = new CompoundTag();
            if (!item.isEmpty()) {
                tag.put(ITEM_TAG, item.save(provider));
            }
            tag.putByte(EQUALITY_TAG, (byte) equalitySignType.ordinal());
            tag.putInt(QUANTITY_TAG, quantity);
            tag.putInt(COMPARE_VALUE_TAG, compareValue);
            return tag;
        }

        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
            setItem(tag.contains(ITEM_TAG) ? ItemStack.parseOptional(provider, tag.getCompound(ITEM_TAG)) : ItemStack.EMPTY);
            setEqualitySignType(tag.getByte(EQUALITY_TAG));
            setQuantity(tag.getInt(QUANTITY_TAG));
            setCompareValue(tag.getInt(COMPARE_VALUE_TAG));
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

    public enum EqualitySignType {
        EQUAL_TO("equality.equal"),
        GREATER_THAN("equality.greaterthan"),
        LESS_THAN("equality.lessthan"),
        GREATER_THAN_OR_EQUAL_TO("equality.greaterthanorequalto"),
        LESS_THAN_OR_EQUAL_TO("equality.lessthanorequalto");

        final String key;

        EqualitySignType(String key) {
            this.key = key;
        }

        public String getTranslationKey() {
            return key;
        }

        public EqualitySignType next() {
            int ordinal = ordinal() + 1;
            if (ordinal >= EqualitySignType.values().length) {
                ordinal = 0;
            }
            return EqualitySignType.values()[ordinal];
        }

        public EqualitySignType previous() {
            int ordinal = ordinal() - 1;
            if (ordinal < 0) {
                ordinal = EqualitySignType.values().length - 1;
            }
            return EqualitySignType.values()[ordinal];
        }
    }
}
