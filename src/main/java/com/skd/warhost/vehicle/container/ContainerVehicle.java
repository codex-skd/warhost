package com.skd.warhost.vehicle.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class ContainerVehicle extends ContainerBase {
    @Nullable
    public VehicleBase vehicle;

    public ContainerVehicle(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, buffer, AWVehicleMenus.VEHICLE_AMMO_SELECTION.get());
    }

    protected ContainerVehicle(int id, Inventory inventory, FriendlyByteBuf buffer, MenuType<?> type) {
        super(type, inventory.player, id);
        int entityId = buffer.readVarInt();
        if (inventory.player.level().getEntity(entityId) instanceof VehicleBase vehicleBase) {
            this.vehicle = vehicleBase;
        }
    }

    public ContainerVehicle(MenuType<?> type, int id, Player player, VehicleBase vehicle) {
        super(type, player, id);
        this.vehicle = vehicle;
    }
}
