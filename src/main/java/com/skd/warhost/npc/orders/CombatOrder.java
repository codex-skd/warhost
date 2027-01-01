package com.skd.warhost.npc.orders;

import com.skd.warhost.core.util.OrderingList;
import com.skd.warhost.npc.item.ItemCombatOrder;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CombatOrder extends OrderingList<BlockPos> {
    private static final String ORDERS_TAG = "orders";

    int patrolDimensionId = 0;

    public CombatOrder() {
    }

    public void addPatrolPoint(Level level, BlockPos point) {
        int dimensionId = level.dimension().location().hashCode();
        if (dimensionId != patrolDimensionId) {
            clear();
            patrolDimensionId = dimensionId;
        }
        add(point);
    }

    public int getPatrolDimension() {
        return patrolDimensionId;
    }

    public static CombatOrder getCombatOrder(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemCombatOrder) {
            CombatOrder order = new CombatOrder();
            CompoundTag data = NpcItemStackNbt.getSubTag(stack, ORDERS_TAG);
            if (!data.isEmpty()) {
                order.deserializeNBT(data);
            }
            return order;
        }
        return null;
    }

    public void write(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemCombatOrder) {
            NpcItemStackNbt.putSubTag(stack, ORDERS_TAG, serializeNBT());
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("dim", patrolDimensionId);
        if (!isEmpty()) {
            ListTag list = new ListTag();
            for (BlockPos point : points) {
                list.add(net.minecraft.nbt.LongTag.valueOf(point.asLong()));
            }
            tag.put("pointList", list);
        }
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        clear();
        patrolDimensionId = tag.getInt("dim");
        if (tag.contains("pointList")) {
            ListTag list = tag.getList("pointList", Tag.TAG_LONG);
            for (int i = 0; i < list.size(); i++) {
                add(BlockPos.of(((net.minecraft.nbt.LongTag) list.get(i)).getAsLong()));
            }
        }
    }
}
