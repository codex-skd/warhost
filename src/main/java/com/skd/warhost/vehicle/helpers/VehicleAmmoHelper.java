package com.skd.warhost.vehicle.helpers;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.vehicle.NpcSiegeEngineer;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.network.PacketAmmoSelect;
import com.skd.warhost.vehicle.network.PacketAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.registry.VehicleAmmoEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.skd.warhost.core.util.compat.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.BiFunction;
import com.skd.warhost.core.inventory.compat.IItemHandler;

public class VehicleAmmoHelper implements INBTSerializable<CompoundTag> {
    private static final String CURRENT_AMMO_TYPE_TAG = "currentAmmoType";
    private final VehicleBase vehicle;

    @Nullable
    private ResourceLocation currentAmmoType = null;
    private final NavigableMap<ResourceLocation, VehicleAmmoEntry> ammoEntries = new TreeMap<>();

    public VehicleAmmoHelper(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public int getCountOf(IAmmo type) {
        VehicleAmmoEntry ammo = ammoEntries.get(type.getRegistryName());
        return ammo == null ? 0 : ammo.ammoCount;
    }

    void decreaseCurrentAmmo() {
        if (vehicle.level().isClientSide()) {
            return;
        }
        if (currentAmmoType != null && ammoEntries.containsKey(currentAmmoType)) {
            int removed = removeItems(vehicle.inventory.ammoInventory, new ItemStack(AmmoRegistry.getItem(currentAmmoType)), 1);
            VehicleAmmoEntry entry = this.ammoEntries.get(this.currentAmmoType);
            int origCount = entry.ammoCount;
            entry.ammoCount -= removed;
            if (entry.ammoCount < 0) {
                entry.ammoCount = 0;
            }
            if (entry.ammoCount != origCount) {
                com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle,
                        new PacketSingleAmmoUpdate(vehicle, currentAmmoType.toString(), entry.ammoCount));
            }
        }
    }

    private int removeItems(IItemHandler handler, ItemStack stack, int count) {
        int remaining = count;
        for (int i = 0; i < handler.getSlots() && remaining > 0; i++) {
            ItemStack inSlot = handler.getStackInSlot(i);
            if (!ItemStack.isSameItemSameComponents(inSlot, stack)) {
                continue;
            }
            ItemStack extracted = handler.extractItem(i, remaining, false);
            remaining -= extracted.getCount();
        }
        return count - remaining;
    }

    public int getCurrentAmmoCount() {
        if (vehicle.getControllingPassenger() instanceof NpcFaction
                || AWVehicleStatics.generalSettings.ownedSoldiersUseAmmo && vehicle.getControllingPassenger() instanceof NpcSiegeEngineer) {
            return 64;
        }
        if (currentAmmoType != null && ammoEntries.containsKey(currentAmmoType)) {
            return this.ammoEntries.get(currentAmmoType).ammoCount;
        }
        return 0;
    }

    boolean doesntUseAmmo() {
        return vehicle.vehicleType.getValidAmmoTypes().isEmpty();
    }

    public void addUseableAmmo(IAmmo ammo) {
        this.ammoEntries.put(ammo.getRegistryName(), new VehicleAmmoEntry(ammo));
    }

    public void setNextAmmo() {
        getAvailable(this::getHigherWrapped).ifPresent(this::setCurrentAmmo);
    }

    private <K, V> Map.Entry<K, V> getHigherWrapped(NavigableMap<K, V> map, K key) {
        Map.Entry<K, V> entry = map.higherEntry(key);
        return entry == null ? map.firstEntry() : entry;
    }

    private void setCurrentAmmo(ResourceLocation registryName) {
        currentAmmoType = registryName;
        handleClientAmmoSelection(currentAmmoType);
    }

    private Optional<ResourceLocation> getAvailable(
            BiFunction<NavigableMap<ResourceLocation, VehicleAmmoEntry>, ResourceLocation,
                    Map.Entry<ResourceLocation, VehicleAmmoEntry>> getNextEntry) {
        if (currentAmmoType == null) {
            return Optional.empty();
        }
        Map.Entry<ResourceLocation, VehicleAmmoEntry> entry = getNextEntry.apply(ammoEntries, currentAmmoType);
        int guard = 0;
        while (entry.getValue().ammoCount <= 0 && !currentAmmoType.equals(entry.getKey()) && guard++ < ammoEntries.size()) {
            entry = getNextEntry.apply(ammoEntries, entry.getKey());
        }
        return Optional.of(entry.getKey());
    }

    private <K, V> Map.Entry<K, V> getLowerWrapped(NavigableMap<K, V> map, K key) {
        Map.Entry<K, V> entry = map.lowerEntry(key);
        return entry == null ? map.lastEntry() : entry;
    }

    public void setPreviousAmmo() {
        getAvailable(this::getLowerWrapped).ifPresent(this::setCurrentAmmo);
    }

    public void handleClientAmmoSelection(ResourceLocation ammoRegistryName) {
        com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketAmmoSelect(vehicle, ammoRegistryName.toString()));
    }

    public void updateSelectedAmmo(String ammoRegistryName) {
        if (!ammoRegistryName.equals(currentAmmoType == null ? "" : currentAmmoType.toString())) {
            this.currentAmmoType = ResourceLocation.parse(ammoRegistryName);
            if (!vehicle.level().isClientSide()) {
                com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, new PacketAmmoSelect(vehicle, ammoRegistryName));
            }
            float maxPower = vehicle.firingHelper.getAdjustedMaxMissileVelocity();
            if (!vehicle.canAimPower()) {
                vehicle.localLaunchPower = maxPower;
            } else if (vehicle.localLaunchPower > maxPower) {
                vehicle.localLaunchPower = maxPower;
                if (vehicle.level().isClientSide() && vehicle.firingHelper.clientLaunchSpeed > maxPower) {
                    vehicle.firingHelper.clientLaunchSpeed = maxPower;
                }
            }
        }
    }

    public void updateAmmoCount(String registryName, int count) {
        updateAmmoCount(ResourceLocation.parse(registryName), count);
    }

    private void updateAmmoCount(ResourceLocation registryNameLocation, int count) {
        if (ammoEntries.containsKey(registryNameLocation)) {
            this.ammoEntries.get(registryNameLocation).ammoCount = count;
        }
    }

    public void updateAmmoCounts() {
        if (vehicle.level().isClientSide()) {
            return;
        }
        for (VehicleAmmoEntry ent : this.ammoEntries.values()) {
            ent.ammoCount = 0;
        }
        for (VehicleAmmoEntry count : vehicle.inventory.getAmmoCounts()) {
            updateAmmoCount(count.baseAmmoType.getRegistryName(), count.ammoCount);
            if (currentAmmoType == null && count.ammoCount > 0) {
                updateSelectedAmmo(count.baseAmmoType.getRegistryName().toString());
            }
        }
        com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle,
                new PacketAmmoUpdate(vehicle, serializeAmmo(new CompoundTag())));
    }

    @Nullable
    public IAmmo getCurrentAmmoType() {
        if (currentAmmoType != null && ammoEntries.containsKey(currentAmmoType)) {
            VehicleAmmoEntry entry = this.ammoEntries.get(currentAmmoType);
            if (entry != null && (!(vehicle.getControllingPassenger() instanceof NpcBase) || entry.ammoCount > 0)) {
                return entry.baseAmmoType;
            }
        }
        if (vehicle.getControllingPassenger() instanceof NpcFaction
                || !AWVehicleStatics.generalSettings.ownedSoldiersUseAmmo && vehicle.getControllingPassenger() instanceof NpcSiegeEngineer) {
            NpcBase npc = (NpcBase) vehicle.getControllingPassenger();
            return vehicle.vehicleType.getAmmoForSoldierRank(npc.getLevelingStats().getLevel());
        }
        return null;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (currentAmmoType != null) {
            tag.putString(CURRENT_AMMO_TYPE_TAG, currentAmmoType.toString());
        }
        serializeAmmo(tag);
        return tag;
    }

    private CompoundTag serializeAmmo(CompoundTag tag) {
        ListTag tagList = new ListTag();
        for (VehicleAmmoEntry ent : this.ammoEntries.values()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("type", ent.baseAmmoType.getRegistryName().toString());
            entryTag.putInt("count", ent.ammoCount);
            tagList.add(entryTag);
        }
        tag.put("list", tagList);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        for (VehicleAmmoEntry ent : this.ammoEntries.values()) {
            ent.ammoCount = 0;
        }
        if (tag.contains(CURRENT_AMMO_TYPE_TAG)) {
            currentAmmoType = ResourceLocation.parse(tag.getString(CURRENT_AMMO_TYPE_TAG));
        }
        deserializeAmmo(tag);
    }

    public void updateAmmo(CompoundTag tag) {
        for (VehicleAmmoEntry ent : this.ammoEntries.values()) {
            ent.ammoCount = 0;
        }
        deserializeAmmo(tag);
    }

    private void deserializeAmmo(CompoundTag tag) {
        ListTag ammo = tag.getList("list", Tag.TAG_COMPOUND);
        for (int i = 0; i < ammo.size(); i++) {
            CompoundTag entryTag = ammo.getCompound(i);
            String type = entryTag.getString("type");
            int count = entryTag.getInt("count");
            updateAmmoCount(type, count);
        }
    }

    @SuppressWarnings("unused")
    private Level level() {
        return vehicle.level();
    }
}
