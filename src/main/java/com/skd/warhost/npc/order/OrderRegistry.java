package com.skd.warhost.npc.order;

import java.util.HashMap;
import java.util.Map;

public final class OrderRegistry {
    private static final Map<String, Order> ORDERS = new HashMap<>();

    public static void register(Order order) {
        ORDERS.put(order.id, order);
    }

    public static Order get(String id) {
        return ORDERS.get(id);
    }

    private OrderRegistry() {
    }
}
