package com.skd.warhost.vehicle.init;

import com.skd.warhost.vehicle.container.ContainerVehicle;
import com.skd.warhost.vehicle.container.ContainerVehicleInventory;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import com.skd.warhost.core.menu.compat.MenuTypes;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;
import com.skd.warhost.core.menu.compat.MenuOpener;

public final class AWVehicleMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");

    public static final int GUI_VEHICLE_INVENTORY = 0;
    public static final int GUI_VEHICLE_AMMO_SELECTION = 1;
    public static final int GUI_VEHICLE_STATS = 2;

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerVehicleInventory>> VEHICLE_INVENTORY =
            MENUS.register("vehicle_inventory", () -> MenuTypes.create(ContainerVehicleInventory::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerVehicle>> VEHICLE_AMMO_SELECTION =
            MENUS.register("vehicle_ammo_selection", () -> MenuTypes.create(ContainerVehicle::new));

    private AWVehicleMenus() {
    }

    public static void openVehicleInventory(Player player, VehicleBase vehicle) {
        if (player.level().isClientSide()) {
            return;
        }
        MenuOpener.open(player, new SimpleMenuProvider(
                (id, inv, p) -> new ContainerVehicleInventory(id, inv, bufferFor(vehicle)),
                Component.translatable("gui.warhost.vehicle.inventory")),
                buffer -> buffer.writeVarInt(vehicle.getId()));
    }

    public static void openVehicleAmmoSelection(Player player, VehicleBase vehicle) {
        if (player.level().isClientSide()) {
            return;
        }
        MenuOpener.open(player, new SimpleMenuProvider(
                (id, inv, p) -> new ContainerVehicle(AWVehicleMenus.VEHICLE_AMMO_SELECTION.get(), id, p, vehicle),
                Component.translatable("gui.warhost.vehicle.ammo")),
                buffer -> buffer.writeVarInt(vehicle.getId()));
    }

    private static net.minecraft.network.FriendlyByteBuf bufferFor(VehicleBase vehicle) {
        net.minecraft.network.FriendlyByteBuf buffer = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        buffer.writeVarInt(vehicle.getId());
        return buffer;
    }

    public static int entityId(VehicleBase vehicle) {
        return vehicle.getId();
    }
}
