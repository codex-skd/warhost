package com.skd.warhost.vehicle.registry;

import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.armors.VehicleArmorIron;
import com.skd.warhost.vehicle.armors.VehicleArmorObsidian;
import com.skd.warhost.vehicle.armors.VehicleArmorStone;
import com.skd.warhost.vehicle.item.ItemArmor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import com.skd.warhost.core.registry.compat.DeferredHolder;

public final class ArmorRegistry {
    public static IVehicleArmor armorStone;
    public static IVehicleArmor armorIron;
    public static IVehicleArmor armorObsidian;

    private static final Map<ResourceLocation, IVehicleArmor> armorInstances = new HashMap<>();
    private static final Map<ResourceLocation, DeferredHolder<net.minecraft.world.item.Item, ItemArmor>> armorItems = new HashMap<>();

    private ArmorRegistry() {
    }

    public static void registerArmorTypes() {
        armorStone = registerArmorType(new VehicleArmorStone());
        armorIron = registerArmorType(new VehicleArmorIron());
        armorObsidian = registerArmorType(new VehicleArmorObsidian());
    }

    private static IVehicleArmor registerArmorType(IVehicleArmor armor) {
        armorInstances.put(armor.getRegistryName(), armor);
        armorItems.put(armor.getRegistryName(), com.skd.warhost.vehicle.init.AWVehicleItems.registerArmorItem(armor.getRegistryName().getPath()));
        return armor;
    }

    public static Optional<IVehicleArmor> getArmorType(ResourceLocation registryName) {
        return Optional.ofNullable(armorInstances.get(registryName));
    }

    public static Optional<IVehicleArmor> getArmorForStack(ItemStack stack) {
        if (stack.getItem() instanceof ItemArmor) {
            return Optional.ofNullable(armorInstances.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())));
        }
        return Optional.ofNullable(armorInstances.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public static ItemArmor getItem(IVehicleArmor armor) {
        var holder = armorItems.get(armor.getRegistryName());
        return holder == null ? null : holder.get();
    }
}
