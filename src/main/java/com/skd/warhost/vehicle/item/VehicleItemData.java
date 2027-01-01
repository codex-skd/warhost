package com.skd.warhost.vehicle.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

/**
 * 1.21 replacement for the 1.12 item damage/metadata based vehicle and ammo variants.
 * The original tag layout ("spawnData" -> "level") is preserved inside CUSTOM_DATA.
 */
public final class VehicleItemData {
    public static final String SPAWN_DATA_TAG = "spawnData";
    public static final String LEVEL_TAG = "level";
    public static final String HEALTH_TAG = "health";
    public static final String VEHICLE_TYPE_TAG = "vehType";

    private VehicleItemData() {
    }

    public static CompoundTag getCustomData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static void setCustomData(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static CompoundTag getSpawnData(ItemStack stack) {
        CompoundTag data = getCustomData(stack);
        return data.contains(SPAWN_DATA_TAG) ? data.getCompound(SPAWN_DATA_TAG) : new CompoundTag();
    }

    public static void putSpawnData(ItemStack stack, CompoundTag spawnData) {
        CompoundTag data = getCustomData(stack);
        data.put(SPAWN_DATA_TAG, spawnData);
        setCustomData(stack, data);
    }

    public static int getLevel(ItemStack stack) {
        return getSpawnData(stack).getInt(LEVEL_TAG);
    }

    public static int getVehicleType(ItemStack stack) {
        CompoundTag spawnData = getSpawnData(stack);
        if (spawnData.contains(VEHICLE_TYPE_TAG)) {
            return spawnData.getInt(VEHICLE_TYPE_TAG);
        }
        CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return modelData == null ? 0 : Math.max(0, modelData.value() / 5);
    }

    public static void setModelVariant(ItemStack stack, int value) {
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(value));
    }
}
