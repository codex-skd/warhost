package com.skd.warhost.npc.orders;

import com.skd.warhost.npc.item.ItemTradeOrder;
import com.skd.warhost.npc.trade.POTradeList;
import com.skd.warhost.npc.trade.POTradeRestockData;
import com.skd.warhost.npc.trade.POTradeRoute;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class TradeOrder {
    private static final String ORDERS_TAG = "orders";

    private POTradeRoute tradeRoute = new POTradeRoute();
    private POTradeRestockData restockEntry = new POTradeRestockData();
    private POTradeList tradeList = new POTradeList();

    public TradeOrder() {
    }

    public static TradeOrder getTradeOrder(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemTradeOrder) {
            TradeOrder order = new TradeOrder();
            CompoundTag data = NpcItemStackNbt.getSubTag(stack, ORDERS_TAG);
            if (!data.isEmpty()) {
                order.deserializeNBT(data);
            }
            return order;
        }
        return null;
    }

    public void write(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemTradeOrder) {
            NpcItemStackNbt.putSubTag(stack, ORDERS_TAG, serializeNBT());
        }
    }

    public POTradeList getTradeList() {
        return tradeList;
    }

    public POTradeRoute getRoute() {
        return tradeRoute;
    }

    public POTradeRestockData getRestockData() {
        return restockEntry;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("tradeList", tradeList.serializeNBT());
        tag.put("tradeRoute", tradeRoute.writeToNBT(new CompoundTag()));
        tag.put("restockEntry", restockEntry.writeToNBT(new CompoundTag()));
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        tradeList = new POTradeList();
        tradeRoute = new POTradeRoute();
        restockEntry = new POTradeRestockData();
        tradeList.deserializeNBT(tag.getCompound("tradeList"));
        tradeRoute.readFromNBT(tag.getCompound("tradeRoute"));
        restockEntry.readFromNBT(tag.getCompound("restockEntry"));
    }
}
