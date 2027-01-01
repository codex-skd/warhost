package com.skd.warhost.npc.order;

public final class OrderDefaults {
    public static void registerAll() {
        OrderRegistry.register(new Order("patrol"));
        OrderRegistry.register(new Order("guard"));
        OrderRegistry.register(new Order("follow"));
        OrderRegistry.register(new Order("move"));
        OrderRegistry.register(new Order("attack"));
        OrderRegistry.register(new Order("stay"));
    }

    private OrderDefaults() {
    }
}
