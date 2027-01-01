package com.skd.warhost.core.item;

public class ItemComponent extends ItemMulti {
    public static final int WOODEN_GEAR_SET = 0;
    public static final int IRON_GEAR_SET = 1;
    public static final int STEEL_GEAR_SET = 2;
    public static final int WOODEN_BEARINGS = 3;
    public static final int IRON_BEARINGS = 4;
    public static final int STEEL_BEARINGS = 5;
    public static final int WOODEN_TORQUE_SHAFT = 6;
    public static final int IRON_TORQUE_SHAFT = 7;
    public static final int STEEL_TORQUE_SHAFT = 8;

    public ItemComponent(Properties properties) {
        super(properties);
        addSubItem(WOODEN_GEAR_SET, "wooden_gear", "gearWood");
        addSubItem(IRON_GEAR_SET, "iron_gear", "gearIron");
        addSubItem(STEEL_GEAR_SET, "steel_gear", "gearSteel");
        addSubItem(WOODEN_BEARINGS, "wooden_bearings", "bearingWood");
        addSubItem(IRON_BEARINGS, "iron_bearings", "bearingIron");
        addSubItem(STEEL_BEARINGS, "steel_bearings", "bearingSteel");
        addSubItem(WOODEN_TORQUE_SHAFT, "wooden_torque_shaft", "shaftWood");
        addSubItem(IRON_TORQUE_SHAFT, "iron_torque_shaft", "shaftIron");
        addSubItem(STEEL_TORQUE_SHAFT, "steel_torque_shaft", "shaftSteel");
    }
}
