package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStorage;
import com.skd.warhost.automation.tile.warehouse2.WarehouseFilterNbt;
import com.skd.warhost.automation.tile.warehouse2.WarehouseStorageFilter;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.inventory.ItemHashEntry;
import com.skd.warhost.core.inventory.ItemQuantityMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ContainerWarehouseStorage. */
public class ContainerWarehouseStorage extends ContainerTileBase<TileWarehouseStorage> {
    private static final String REQ_ITEM_TAG = "reqItem";
    private static final String IS_SHIFT_CLICK_TAG = "isShiftClick";
    private static final String IS_RIGHT_CLICK_TAG = "isRightClick";
    private static final String SLOT_CLICK_TAG = "slotClick";
    private static final String FILTER_LIST_TAG = "filterList";
    private static final String CHANGE_LIST_TAG = "changeList";

    private boolean shouldSynch = true;
    private final ItemQuantityMap cache = new ItemQuantityMap();
    public final ItemQuantityMap itemMap = new ItemQuantityMap();
    public List<WarehouseStorageFilter> filters = new ArrayList<>();

    public ContainerWarehouseStorage(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWarehouseStorage(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WAREHOUSE_STORAGE.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        tileEntity.addViewer(this);
        filters.addAll(tileEntity.getFilters());
        addPlayerSlots(148 + 8);
    }

    @Override
    public void removed(Player player) {
        tileEntity.removeViewer(this);
        super.removed(player);
    }

    public void handleClientRequestSpecific(ItemStack stack, boolean isShiftClick, boolean isRightClick) {
        CompoundTag tag = new CompoundTag();
        if (!stack.isEmpty()) {
            ItemStack copy = stack.copy();
            copy.setCount(Math.min(stack.getCount(), stack.getMaxStackSize()));
            tag.put(REQ_ITEM_TAG, copy.save(player.level().registryAccess()));
        }
        tag.putBoolean(IS_SHIFT_CLICK_TAG, isShiftClick);
        tag.putBoolean(IS_RIGHT_CLICK_TAG, isRightClick);
        CompoundTag packet = new CompoundTag();
        packet.put(SLOT_CLICK_TAG, tag);
        sendDataToServer(packet);
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.put(FILTER_LIST_TAG, WarehouseFilterNbt.writeStorageFilters(filters, player.level().registryAccess()));
        sendDataToClient(tag);
    }

    public void sendFiltersToServer() {
        CompoundTag tag = new CompoundTag();
        tag.put(FILTER_LIST_TAG, WarehouseFilterNbt.writeStorageFilters(filters, player.level().registryAccess()));
        sendDataToServer(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(FILTER_LIST_TAG)) {
            List<WarehouseStorageFilter> deserialized = WarehouseFilterNbt.readStorageFilters(tag, FILTER_LIST_TAG,
                    player.level().registryAccess());
            if (player.level().isClientSide()) {
                filters = deserialized;
                refreshGui();
            } else {
                tileEntity.setFilters(deserialized);
            }
        } else if (tag.contains(SLOT_CLICK_TAG)) {
            CompoundTag reqTag = tag.getCompound(SLOT_CLICK_TAG);
            ItemStack item = reqTag.contains(REQ_ITEM_TAG)
                    ? ItemStack.parseOptional(player.level().registryAccess(), reqTag.getCompound(REQ_ITEM_TAG))
                    : ItemStack.EMPTY;
            tileEntity.handleSlotClick(player, item, reqTag.getBoolean(IS_SHIFT_CLICK_TAG), reqTag.getBoolean(IS_RIGHT_CLICK_TAG));
        } else if (tag.contains(CHANGE_LIST_TAG)) {
            handleChangeList(tag.getList(CHANGE_LIST_TAG, Tag.TAG_COMPOUND));
            refreshGui();
        }
        super.handlePacketData(tag);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (shouldSynch) {
            synchItemMaps();
            shouldSynch = false;
        }
    }

    private void handleChangeList(ListTag changeList) {
        for (int i = 0; i < changeList.size(); i++) {
            itemMap.putEntryFromNBT(changeList.getCompound(i));
        }
    }

    private void synchItemMaps() {
        cache.clear();
        tileEntity.addItems(cache);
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

    public void onStorageInventoryUpdated() {
        shouldSynch = true;
    }

    public void onFilterListUpdated() {
        this.filters.clear();
        this.filters.addAll(tileEntity.getFilters());
        sendInitData();
    }
}
