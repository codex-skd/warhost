package com.skd.warhost.npc.orders;

import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.interfaces.IWorker;
import com.skd.warhost.core.util.OrderingList;
import com.skd.warhost.core.util.WorldTools;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.item.ItemWorkOrder;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class WorkOrder extends OrderingList<WorkOrder.WorkEntry> {
    private static final int MAX_SIZE = 8;
    private static final String ORDERS_TAG = "orders";
    private WorkPriorityType priorityType = WorkPriorityType.ROUTE;
    private boolean nightShift;

    public boolean isNightShift() {
        return nightShift;
    }

    public void toggleShift() {
        nightShift = !nightShift;
    }

    public WorkPriorityType getPriorityType() {
        return priorityType;
    }

    public List<WorkEntry> getEntries() {
        return points;
    }

    public boolean addWorkPosition(Level level, BlockPos position) {
        if (position != null && size() < MAX_SIZE) {
            add(new WorkEntry(position, level.dimension().location().hashCode(), 0));
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Work Orders size: " + size() + " of type: " + priorityType;
    }

    public static WorkOrder getWorkOrder(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemWorkOrder) {
            WorkOrder order = new WorkOrder();
            CompoundTag data = NpcItemStackNbt.getSubTag(stack, ORDERS_TAG);
            if (!data.isEmpty()) {
                order.deserializeNBT(data);
            }
            return order;
        }
        return null;
    }

    public void write(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemWorkOrder) {
            NpcItemStackNbt.putSubTag(stack, ORDERS_TAG, serializeNBT());
        }
    }

    public void togglePriority() {
        WorkPriorityType[] type = WorkPriorityType.values();
        priorityType = type[(priorityType.ordinal() + 1) % type.length];
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag entryList = new ListTag();
        for (WorkEntry entry : points) {
            entryList.add(entry.writeToNBT(new CompoundTag()));
        }
        tag.put("entryList", entryList);
        tag.putInt("priorityType", priorityType.ordinal());
        tag.putBoolean("nightShift", nightShift);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        clear();
        ListTag entryList = tag.getList("entryList", Tag.TAG_COMPOUND);
        for (int i = 0; i < entryList.size(); i++) {
            add(new WorkEntry(entryList.getCompound(i)));
        }
        priorityType = WorkPriorityType.values()[tag.getInt("priorityType")];
        nightShift = tag.getBoolean("nightShift");
    }

    public static final class WorkEntry {
        private BlockPos position = BlockPos.ZERO;
        private int dimension;
        private int workLength;

        private WorkEntry(CompoundTag tag) {
            readFromNBT(tag);
        }

        private WorkEntry(BlockPos position, int dimension, int workLength) {
            this.position = position;
            this.dimension = dimension;
            this.workLength = workLength;
        }

        public void readFromNBT(CompoundTag tag) {
            position = BlockPos.of(tag.getLong("pos"));
            dimension = tag.getInt("dim");
            workLength = tag.getInt("length");
        }

        public CompoundTag writeToNBT(CompoundTag tag) {
            tag.putLong("pos", getPosition().asLong());
            tag.putInt("dim", dimension);
            tag.putInt("length", getWorkLength());
            return tag;
        }

        public Block getBlock(Level level) {
            return level.getBlockState(getPosition()).getBlock();
        }

        public BlockPos getPosition() {
            return position;
        }

        public void setPosition(BlockPos position) {
            this.position = position;
        }

        public int getWorkLength() {
            return workLength;
        }

        public void setWorkLength(int workLength) {
            this.workLength = workLength;
        }
    }

    public enum WorkPriorityType {
        SITE_NEED {
            @Override
            public int getNextWorkIndex(int current, List<WorkEntry> orders, NpcBase npc) {
                for (int i = 0; i < orders.size(); i++) {
                    if (WorldTools.getTile(npc.level(), orders.get(i).getPosition(), IWorkSite.class)
                            .filter(site -> ((IWorker) npc).canWorkAt(site.getWorkType()) && site.hasWork()).isPresent()) {
                        return i;
                    }
                }
                return 0;
            }
        }, ROUTE, TIMED;

        public int getNextWorkIndex(int current, List<WorkEntry> orders, NpcBase npcBase) {
            if (current + 1 >= orders.size()) {
                return 0;
            }
            return current + 1;
        }

        public boolean isTimed() {
            return this == TIMED;
        }
    }
}
