package com.skd.warhost.structure.container;

import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.tile.TileDraftingStation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

/** Drafting station: survival resource bill and output (1.12 ContainerDraftingStation). */
public class ContainerDraftingStation extends ContainerStructureSelectionBase {
    private static final String IS_STARTED_TAG = "isStarted";
    private static final String IS_FINISHED_TAG = "isFinished";
    private static final String REMAINING_TIME_TAG = "remainingTime";
    private static final String TOTAL_TIME_TAG = "totalTime";
    private static final String STRUCT_NAME_TAG = "structName";
    private static final String RESOURCE_LIST_TAG = "resourceList";

    public boolean isStarted = false;
    public boolean isFinished = false;
    public int remainingTime;
    public int totalTime;
    public final NonNullList<ItemStack> neededResources = NonNullList.create();

    private final TileDraftingStation tile;

    public ContainerDraftingStation(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerDraftingStation(int containerId, Inventory inventory, BlockPos pos) {
        super(AWStructureMenus.DRAFTING_STATION.get(), inventory, containerId);
        if (inventory.player.level().getBlockEntity(pos) instanceof TileDraftingStation station) {
            tile = station;
        } else {
            throw new IllegalArgumentException("No drafting station");
        }
        structureName = tile.getCurrentTemplateName();
        neededResources.addAll(copyStacks(tile.getNeededResources()));
        isStarted = tile.isStarted();
        isFinished = tile.isFinished();
        remainingTime = tile.getRemainingTime();
        totalTime = tile.getTotalTime();

        int y2 = 94;
        for (int y1 = 0; y1 < 3; y1++) {
            for (int x1 = 0; x1 < 9; x1++) {
                int slotNum = y1 * 9 + x1;
                addSlot(new SlotItemHandler(tile.inputSlots, slotNum, 8 + x1 * 18, y2 + y1 * 18));
            }
        }
        addSlot(new SlotItemHandler(tile.outputSlot, 0, 8 + 4 * 18, 94 - 16 - 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        this.addPlayerSlots(156);
    }

    private static NonNullList<ItemStack> copyStacks(java.util.List<ItemStack> stacks) {
        NonNullList<ItemStack> result = NonNullList.create();
        for (ItemStack stack : stacks) {
            result.add(stack.copy());
        }
        return result;
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(IS_STARTED_TAG, isStarted);
        tag.putBoolean(IS_FINISHED_TAG, isFinished);
        tag.putInt(REMAINING_TIME_TAG, remainingTime);
        tag.putInt(TOTAL_TIME_TAG, totalTime);
        if (structureName != null) {
            tag.putString(STRUCT_NAME_TAG, structureName);
        }
        tag.put(RESOURCE_LIST_TAG, getResourceListTag());
        sendDataToClient(tag);
    }

    private ListTag getResourceListTag() {
        ListTag list = new ListTag();
        for (ItemStack stack : neededResources) {
            CompoundTag itemTag = new CompoundTag();
            itemTag.putString("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            itemTag.putInt("count", stack.getCount());
            CompoundTag data = com.skd.warhost.structure.util.ItemData.tag(stack);
            if (!data.isEmpty()) {
                itemTag.put("data", data);
            }
            list.add(itemTag);
        }
        return list;
    }

    private void readResourceList(ListTag list) {
        neededResources.clear();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag itemTag = list.getCompound(i);
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(itemTag.getString("item"));
            if (id == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) {
                continue;
            }
            ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id), Math.max(1, itemTag.getInt("count")));
            if (itemTag.contains("data")) {
                com.skd.warhost.structure.util.ItemData.setTag(stack, itemTag.getCompound("data"));
            }
            neededResources.add(stack);
        }
    }

    public void handleStopInput() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("stop", true);
        sendDataToServer(tag);
    }

    public void handleStartInput() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("start", true);
        sendDataToServer(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(STRUCT_NAME_TAG)) {
            if (player.level().isClientSide()) {
                structureName = tag.getString(STRUCT_NAME_TAG);
            } else {
                tile.setTemplate(tag.getString(STRUCT_NAME_TAG));
            }
        } else if (tag.contains("clearName")) {
            structureName = null;
        }
        if (tag.contains(IS_STARTED_TAG)) {
            isStarted = tag.getBoolean(IS_STARTED_TAG);
        }
        if (tag.contains(IS_FINISHED_TAG)) {
            isFinished = tag.getBoolean(IS_FINISHED_TAG);
        }
        if (tag.contains(REMAINING_TIME_TAG)) {
            remainingTime = tag.getInt(REMAINING_TIME_TAG);
        }
        if (tag.contains(TOTAL_TIME_TAG)) {
            totalTime = tag.getInt(TOTAL_TIME_TAG);
        }
        if (tag.contains(RESOURCE_LIST_TAG)) {
            readResourceList(tag.getList(RESOURCE_LIST_TAG, Tag.TAG_COMPOUND));
        }
        if (tag.contains("stop")) {
            tile.stopCurrentWork();
        } else if (tag.contains("start")) {
            tile.tryStart();
        }
        refreshGui();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (player.level().isClientSide()) {
            return;
        }
        CompoundTag tag = null;
        String tileName = tile.getCurrentTemplateName();
        if ((structureName == null && tileName != null) || (tileName == null && structureName != null)) {
            tag = new CompoundTag();
            structureName = tileName;
            if (structureName == null) {
                tag.putBoolean("clearName", true);
            } else {
                tag.putString(STRUCT_NAME_TAG, structureName);
            }
        } else if (structureName != null && !structureName.equals(tileName)) {
            structureName = tileName;
            tag = new CompoundTag();
            tag.putString(STRUCT_NAME_TAG, structureName);
        }
        if (tile.isFinished() != isFinished) {
            tag = tag == null ? new CompoundTag() : tag;
            isFinished = tile.isFinished();
            tag.putBoolean(IS_FINISHED_TAG, isFinished);
        }
        if (tile.isStarted() != isStarted) {
            tag = tag == null ? new CompoundTag() : tag;
            isStarted = tile.isStarted();
            tag.putBoolean(IS_STARTED_TAG, isStarted);
        }
        if (tile.getRemainingTime() != remainingTime) {
            tag = tag == null ? new CompoundTag() : tag;
            remainingTime = tile.getRemainingTime();
            tag.putInt(REMAINING_TIME_TAG, remainingTime);
        }
        if (tile.getTotalTime() != totalTime) {
            tag = tag == null ? new CompoundTag() : tag;
            totalTime = tile.getTotalTime();
            tag.putInt(TOTAL_TIME_TAG, totalTime);
        }
        if (!sameStacks(neededResources, tile.getNeededResources())) {
            tag = tag == null ? new CompoundTag() : tag;
            neededResources.clear();
            neededResources.addAll(copyStacks(tile.getNeededResources()));
            tag.put(RESOURCE_LIST_TAG, getResourceListTag());
        }
        if (tag != null) {
            sendDataToClient(tag);
        }
    }

    private static boolean sameStacks(java.util.List<ItemStack> first, java.util.List<ItemStack> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (!ItemStack.matches(first.get(i), second.get(i))) {
                return false;
            }
        }
        return true;
    }

    public TileDraftingStation getTile() {
        return tile;
    }
}
