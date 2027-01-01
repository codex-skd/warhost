package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouse;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.inventory.ItemHashEntry;
import com.skd.warhost.core.inventory.ItemQuantityMap;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry.SortOrder;
import com.skd.warhost.core.util.InventoryTools.ComparatorItemHashEntry.SortType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/** 1.12 ContainerWarehouseControl. */
public class ContainerWarehouseControl extends ContainerTileBase<TileWarehouse> {
    private static final String SLOT_CLICK_TAG = "slotClick";
    private static final String REQ_ITEM_TAG = "reqItem";
    private static final String CHANGE_LIST_TAG = "changeList";
    private static final String MAX_STORAGE_TAG = "maxStorage";
    private static final String SORT_TYPE_TAG = "sortType";
    private static final String SORT_ORDER_TAG = "sortOrder";

    public final ItemQuantityMap itemMap = new ItemQuantityMap();
    private final ItemQuantityMap cache = new ItemQuantityMap();
    private boolean shouldUpdate = true;
    public int maxStorage;
    public int currentStored;

    public ContainerWarehouseControl(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWarehouseControl(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WAREHOUSE_CONTROL.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        addPlayerSlots(142);
        maxStorage = tileEntity.getMaxStorage();
        currentStored = tileEntity.getCachedItemMap().getTotalItemCount();
        tileEntity.addViewer(this);
    }

    @Override
    public void removed(Player player) {
        tileEntity.removeViewer(this);
        super.removed(player);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(SLOT_CLICK_TAG)) {
            CompoundTag reqTag = tag.getCompound(SLOT_CLICK_TAG);
            ItemStack item = reqTag.contains(REQ_ITEM_TAG)
                    ? ItemStack.parseOptional(player.level().registryAccess(), reqTag.getCompound(REQ_ITEM_TAG))
                    : ItemStack.EMPTY;
            tileEntity.handleSlotClick(player, item, reqTag.getBoolean("isShiftClick"), reqTag.getBoolean("isRightClick"));
        } else if (tag.contains(CHANGE_LIST_TAG)) {
            ListTag changeList = tag.getList(CHANGE_LIST_TAG, Tag.TAG_COMPOUND);
            for (int i = 0; i < changeList.size(); i++) {
                itemMap.putEntryFromNBT(changeList.getCompound(i));
            }
        } else {
            if (tag.contains(MAX_STORAGE_TAG)) {
                maxStorage = tag.getInt(MAX_STORAGE_TAG);
            }
            if (tag.contains(SORT_TYPE_TAG)) {
                tileEntity.setSortType(SortType.values()[Math.floorMod(tag.getByte(SORT_TYPE_TAG), SortType.values().length)]);
            }
            if (tag.contains(SORT_ORDER_TAG)) {
                tileEntity.setSortOrder(SortOrder.values()[Math.floorMod(tag.getByte(SORT_ORDER_TAG), SortOrder.values().length)]);
            }
        }
        currentStored = itemMap.getTotalItemCount();
        refreshGui();
    }

    public void handleClientRequestSpecific(CompoundTag itemTag, int count, boolean isShiftClick, boolean isRightClick) {
        CompoundTag tag = new CompoundTag();
        if (itemTag != null) {
            ItemStack copy = ItemStack.parseOptional(player.level().registryAccess(), itemTag);
            if (!copy.isEmpty()) {
                copy.setCount(Math.min(count, copy.getMaxStackSize()));
                tag.put(REQ_ITEM_TAG, copy.save(player.level().registryAccess()));
            }
        }
        tag.putBoolean("isShiftClick", isShiftClick);
        tag.putBoolean("isRightClick", isRightClick);
        CompoundTag packet = new CompoundTag();
        packet.put(SLOT_CLICK_TAG, tag);
        sendDataToServer(packet);
    }

    @Override
    public void sendInitData() {
        super.sendInitData();
        CompoundTag tag = new CompoundTag();
        tag.putInt(MAX_STORAGE_TAG, maxStorage);
        tag.putByte(SORT_ORDER_TAG, (byte) getSortOrder().ordinal());
        tag.putByte(SORT_TYPE_TAG, (byte) getSortType().ordinal());
        sendDataToClient(tag);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (shouldUpdate) {
            synchItemMaps();
            shouldUpdate = false;
        }
        if (maxStorage != tileEntity.getMaxStorage()) {
            maxStorage = tileEntity.getMaxStorage();
            CompoundTag tag = new CompoundTag();
            tag.putInt(MAX_STORAGE_TAG, maxStorage);
            tag.putByte(SORT_ORDER_TAG, (byte) getSortOrder().ordinal());
            tag.putByte(SORT_TYPE_TAG, (byte) getSortType().ordinal());
            sendDataToClient(tag);
        }
    }

    private void synchItemMaps() {
        cache.clear();
        tileEntity.getItems(cache);
        ListTag changeList = new ListTag();
        for (ItemHashEntry entry : itemMap.keySet()) {
            int qty = itemMap.getCount(entry);
            if (qty != cache.getCount(entry)) {
                qty = cache.getCount(entry);
                changeList.add(cache.writeEntryToNBT(entry));
                itemMap.put(entry, qty);
            }
        }
        for (ItemHashEntry entry : cache.keySet()) {
            if (!itemMap.contains(entry)) {
                changeList.add(cache.writeEntryToNBT(entry));
                itemMap.put(entry, cache.getCount(entry));
            }
        }
        if (!changeList.isEmpty()) {
            CompoundTag tag = new CompoundTag();
            tag.put(CHANGE_LIST_TAG, changeList);
            sendDataToClient(tag);
        }
    }

    public void onWarehouseInventoryUpdated() {
        shouldUpdate = true;
    }

    public SortType getSortType() {
        return tileEntity.getSortType();
    }

    public void setSortType(SortType sortType) {
        tileEntity.setSortType(sortType);
        CompoundTag tag = new CompoundTag();
        tag.putByte(SORT_TYPE_TAG, (byte) sortType.ordinal());
        sendDataToServer(tag);
    }

    public SortOrder getSortOrder() {
        return tileEntity.getSortOrder();
    }

    public void setSortOrder(SortOrder sortOrder) {
        tileEntity.setSortOrder(sortOrder);
        CompoundTag tag = new CompoundTag();
        tag.putByte(SORT_ORDER_TAG, (byte) sortOrder.ordinal());
        sendDataToServer(tag);
    }

    public boolean isWarehouseFull() {
        return currentStored == maxStorage;
    }
}
