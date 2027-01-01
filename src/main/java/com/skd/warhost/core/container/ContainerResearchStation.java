package com.skd.warhost.core.container;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.research.ResearchTracker;
import com.skd.warhost.core.tile.CraftingRecipeMemory;
import com.skd.warhost.core.tile.TileResearchStation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

public class ContainerResearchStation extends ContainerTileBase<TileResearchStation> {
    public boolean useAdjacentInventory;
    public String researcherName;
    public String currentGoal = "";
    public int progress = 0;
    public final List<String> queuedResearch = new ArrayList<>();
    private boolean initDataSent = false;

    public ContainerResearchStation(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerResearchStation(int containerId, Inventory inventory, BlockPos pos) {
        this(containerId, inventory, pos, inventory.player.level() == null ? ContainerLevelAccess.NULL
                : ContainerLevelAccess.create(inventory.player.level(), pos));
    }

    private ContainerResearchStation(int containerId, Inventory inventory, BlockPos pos, ContainerLevelAccess access) {
        super(Registration.RESEARCH_STATION_MENU.get(), inventory, containerId, pos, access, Registration.RESEARCH_STATION.get());
        researcherName = tileEntity.getCrafterName();
        useAdjacentInventory = tileEntity.useAdjacentInventory;
        if (!inventory.player.level().isClientSide() && researcherName != null) {
            currentGoal = ResearchTracker.INSTANCE.getCurrentGoal(inventory.player.level(), researcherName).orElse("");
            progress = ResearchTracker.INSTANCE.getProgress(inventory.player.level(), researcherName);
            queuedResearch.addAll(ResearchTracker.INSTANCE.getResearchQueueFor(inventory.player.level(), researcherName));
        }

        Slot slot = new SlotItemHandler(tileEntity.bookInventory, 0, 8, 18 + 4) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CraftingRecipeMemory.getResearcherName(stack) != null;
            }
        };
        addSlot(slot);

        int yBase = 8 + 3 * 18 + 10 + 12 + 4 + 10;
        int slotNum = 0;
        for (int y1 = 0; y1 < 3; y1++) {
            int y2 = y1 * 18 + yBase;
            for (int x1 = 0; x1 < 3; x1++) {
                int x2 = x1 * 18 + 8 + 18;
                addSlot(new SlotItemHandler(tileEntity.resourceInventory, slotNum, x2, y2));
                slotNum++;
            }
        }

        this.addPlayerSlots();
        if (!inventory.player.level().isClientSide()) {
            sendInitData();
            initDataSent = true;
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotClickedIndex) {
        ItemStack slotStackCopy = ItemStack.EMPTY;
        Slot theSlot = this.getSlot(slotClickedIndex);
        if (theSlot != null && theSlot.hasItem()) {
            ItemStack slotStack = theSlot.getItem();
            slotStackCopy = slotStack.copy();

            int playerSlotStart = tileEntity.bookInventory.getSlots() + tileEntity.resourceInventory.getSlots();
            int playerSlotEnd = playerSlotStart + playerSlots;
            if (slotClickedIndex < playerSlotStart) {
                if (!this.moveItemStackTo(slotStack, playerSlotStart, playerSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotClickedIndex < playerSlotEnd) {
                if (!this.moveItemStackTo(slotStack, 1, playerSlotStart, false)) {
                    return ItemStack.EMPTY;
                }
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

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        if (researcherName != null) {
            tag.putString("researcherName", researcherName);
        } else {
            tag.putBoolean("clearResearcher", true);
        }
        tag.putString("currentGoal", currentGoal);
        tag.putInt("progress", progress);
        if (!queuedResearch.isEmpty()) {
            ListTag queued = new ListTag();
            queuedResearch.forEach(r -> queued.add(StringTag.valueOf(r)));
            tag.put("queuedResearch", queued);
        }
        tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
        tag.putInt("inventoryDirection", tileEntity.inventoryDirection.ordinal());
        tag.putInt("inventorySide", tileEntity.inventorySide.ordinal());
        this.sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("researcherName")) {
            researcherName = tag.getString("researcherName");
        } else if (tag.contains("clearResearcher")) {
            researcherName = null;
        }
        if (tag.contains("currentGoal")) {
            currentGoal = tag.getString("currentGoal");
        }
        if (tag.contains("progress")) {
            progress = tag.getInt("progress");
        }
        if (tag.contains("queuedResearch")) {
            queuedResearch.clear();
            ListTag queued = tag.getList("queuedResearch", net.minecraft.nbt.Tag.TAG_STRING);
            for (int i = 0; i < queued.size(); i++) {
                queuedResearch.add(queued.getString(i));
            }
        }
        if (this.researcherName == null) {
            this.queuedResearch.clear();
            this.progress = 0;
            this.currentGoal = "";
        }
        if (tag.contains("useAdjacentInventory")) {
            this.useAdjacentInventory = tag.getBoolean("useAdjacentInventory");
            if (!player.level().isClientSide()) {
                tileEntity.useAdjacentInventory = useAdjacentInventory;
            }
        }
        if (tag.contains("inventoryDirection")) {
            tileEntity.inventoryDirection = net.minecraft.core.Direction.values()[tag.getInt("inventoryDirection") % net.minecraft.core.Direction.values().length];
        }
        if (tag.contains("inventorySide")) {
            tileEntity.inventorySide = net.minecraft.core.Direction.values()[tag.getInt("inventorySide") % net.minecraft.core.Direction.values().length];
        }
        if (!player.level().isClientSide()) {
            tileEntity.setChanged();
        }
        this.refreshGui();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (player.level().isClientSide()) {
            return;
        }
        if (!initDataSent) {
            initDataSent = true;
            sendInitData();
        }
        tileEntity.addTorque(null, Config.RESEARCH_PER_TICK.get());
        CompoundTag tag = null;
        String name = tileEntity.getCrafterName();
        if (name == null && researcherName == null) {
            // no change
        } else if (name == null) {
            tag = new CompoundTag();
            researcherName = null;
            tag.putBoolean("clearResearcher", true);
            tag.putString("currentGoal", "");
            tag.putInt("progress", 0);
        } else if (researcherName == null || !name.equals(researcherName)) {
            tag = new CompoundTag();
            researcherName = name;
            tag.putString("researcherName", name);
            currentGoal = ResearchTracker.INSTANCE.getCurrentGoal(player.level(), researcherName).orElse("");
            tag.putString("currentGoal", currentGoal);
            progress = ResearchTracker.INSTANCE.getProgress(player.level(), researcherName);
            tag.putInt("progress", progress);
        } else {
            String g = ResearchTracker.INSTANCE.getCurrentGoal(player.level(), researcherName).orElse("");
            if (!g.equals(currentGoal)) {
                tag = new CompoundTag();
                currentGoal = g;
                tag.putString("currentGoal", currentGoal);
            }
            int p = ResearchTracker.INSTANCE.getProgress(player.level(), researcherName);
            if (p != progress) {
                if (tag == null) {
                    tag = new CompoundTag();
                }
                progress = p;
                tag.putInt("progress", progress);
            }
        }

        if (researcherName != null) {
            List<String> queue = ResearchTracker.INSTANCE.getResearchQueueFor(player.level(), researcherName);
            if (!queue.equals(queuedResearch)) {
                if (tag == null) {
                    tag = new CompoundTag();
                }
                queuedResearch.clear();
                queuedResearch.addAll(queue);
                ListTag queued = new ListTag();
                queuedResearch.forEach(r -> queued.add(StringTag.valueOf(r)));
                tag.put("queuedResearch", queued);
            }
        } else {
            queuedResearch.clear();
        }

        if (tileEntity.useAdjacentInventory != useAdjacentInventory) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            this.useAdjacentInventory = tileEntity.useAdjacentInventory;
            tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
        }

        if (tag != null) {
            this.sendDataToClient(tag);
        }
    }

    public void toggleUseAdjacentInventory() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("useAdjacentInventory", !useAdjacentInventory);
        useAdjacentInventory = !useAdjacentInventory;
        sendDataToServer(tag);
    }

    public void onSidePressed() {
        int o = (tileEntity.inventorySide.ordinal() + 1) % net.minecraft.core.Direction.values().length;
        CompoundTag tag = new CompoundTag();
        tag.putInt("inventorySide", o);
        sendDataToServer(tag);
        tileEntity.inventorySide = net.minecraft.core.Direction.values()[o];
    }

    public void onDirPressed() {
        int o = (tileEntity.inventoryDirection.ordinal() + 1) % net.minecraft.core.Direction.values().length;
        CompoundTag tag = new CompoundTag();
        tag.putInt("inventoryDirection", o);
        sendDataToServer(tag);
        tileEntity.inventoryDirection = net.minecraft.core.Direction.values()[o];
    }
}
