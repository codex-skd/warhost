package com.skd.warhost.vehicle.init;

import com.skd.warhost.vehicle.item.ItemAmmo;
import com.skd.warhost.vehicle.item.ItemArmor;
import com.skd.warhost.vehicle.item.ItemMisc;
import com.skd.warhost.vehicle.item.ItemSpawner;
import com.skd.warhost.vehicle.item.ItemUpgrade;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import com.skd.warhost.vehicle.registry.VehicleRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class AWVehicleItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");

    public static final RegistryObject<ItemSpawner> SPAWNER =
            ITEMS.register("spawner", () -> new ItemSpawner(new Item.Properties()));

    private static final List<RegistryObject<? extends Item>> MISC = new ArrayList<>();
    private static final java.util.Set<RegistryObject<? extends Item>> HIDDEN = new java.util.HashSet<>();

    static {
        registerMisc("flame_charge", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("explosive_charge", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("rocket_charge", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("cluster_charge", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("napalm_charge", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("clay_casing", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("iron_casing", ItemMisc.VehicleItemType.AMMO_MATERIAL);
        registerMisc("mobility_unit", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("turret_components", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("torsion_unit", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("counter_weight_unit", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("powder_case", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("equipment_bay", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("rough_wood", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("treated_wood", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("ironshod_wood", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("iron_core_wood", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("rough_iron", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("fine_iron", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("tempered_iron", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("minor_alloy", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
        registerMisc("major_alloy", ItemMisc.VehicleItemType.VEHICLE_COMPONENT);
    }

    private AWVehicleItems() {
    }

    public static void init() {
        AmmoRegistry.registerAmmo();
        ArmorRegistry.registerArmorTypes();
        UpgradeRegistry.registerUpgrades();
        VehicleRegistry.registerVehicles();
    }

    private static void registerMisc(String name, ItemMisc.VehicleItemType type) {
        MISC.add(ITEMS.register(name, () -> new ItemMisc(new Item.Properties(), name, type)));
    }

    public static RegistryObject<ItemAmmo> registerAmmoItem(String name, IAmmo ammo) {
        RegistryObject<ItemAmmo> holder = ITEMS.register(name, () -> new ItemAmmo(new Item.Properties(), name, ammo));
        if (!ammo.isAvailableAsItem()) {
            HIDDEN.add(holder);
        }
        return holder;
    }

    public static RegistryObject<ItemArmor> registerArmorItem(String name) {
        return ITEMS.register(name, () -> new ItemArmor(new Item.Properties(), name));
    }

    public static RegistryObject<ItemUpgrade> registerUpgradeItem(String name) {
        return ITEMS.register(name, () -> new ItemUpgrade(new Item.Properties(), name));
    }

    public static void addItems(CreativeModeTab.Output output) {
        for (ItemStack stack : ItemSpawner.getDisplayItems()) {
            output.accept(stack);
        }
        ITEMS.getEntries().forEach(holder -> {
            if (holder.get() != SPAWNER.get() && !HIDDEN.contains(holder)) {
                output.accept(holder.get());
            }
        });
    }
}
