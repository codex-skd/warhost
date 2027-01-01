package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry.SortOrder;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry.SortType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** 1.12 TileWarehouse: warehouse controller with sort settings and cursor transfers. */
public class TileWarehouse extends TileWarehouseBase {
    private SortType sortType = SortType.NAME;
    private SortOrder sortOrder = SortOrder.DESCENDING;

    public TileWarehouse(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouse(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CONTROL_BE.get(), pos, state);
    }

    public ItemStack tryAdd(ItemStack stack) {
        return tryAddToStorage(stack);
    }

    public ItemStack tryGet(ItemStack filter, int count) {
        return tryRemoveFromStorage(filter, count);
    }

    public void handleSlotClick(Player player, ItemStack filter, boolean shiftClick, boolean rightClick) {
        ItemStack carried = player.containerMenu.getCarried();
        if (!shiftClick && !carried.isEmpty()) {
            ItemStack result = tryAddToStorage(carried.copy());
            player.containerMenu.setCarried(result);
        } else if (!filter.isEmpty()) {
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

        int toMoveMax = filter.getMaxStackSize();
        if (rightClick && toMoveMax > 1) {
            if (shiftClick) {
                toMoveMax = Math.min(stackSize + 1, toMoveMax);
            } else {
                int available = getCountOf(filter);
                if (toMoveMax > available) {
                    toMoveMax = available;
                }
                toMoveMax = (int) Math.ceil(toMoveMax / 2.0);
            }
        }
        int toRemove = Math.max(0, toMoveMax - stackSize);
        ItemStack removedStack = tryRemoveFromStorage(filter, toRemove);
        ItemStack newCursorStack = filter.copy();
        newCursorStack.setCount(stackSize + removedStack.getCount());
        InventoryTools.updateCursorItem((net.minecraft.server.level.ServerPlayer) player, newCursorStack, !rightClick && shiftClick);
    }

    public SortType getSortType() {
        return sortType;
    }

    public void setSortType(SortType sortType) {
        this.sortType = sortType;
        setChanged();
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByte("sortOrder", (byte) sortOrder.ordinal());
        tag.putByte("sortType", (byte) sortType.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("sortOrder")) {
            sortOrder = SortOrder.values()[Math.floorMod(tag.getByte("sortOrder"), SortOrder.values().length)];
        }
        if (tag.contains("sortType")) {
            sortType = SortType.values()[Math.floorMod(tag.getByte("sortType"), SortType.values().length)];
        }
    }
}
