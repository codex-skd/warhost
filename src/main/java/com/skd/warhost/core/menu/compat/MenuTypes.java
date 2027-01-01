package com.skd.warhost.core.menu.compat;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Mirrors NeoForge's {@code IMenuTypeExtension.create} on purpose. Later phases replace
 * {@code IMenuTypeExtension.create} with {@link #create} and {@code player.openMenu(...)} with
 * {@link MenuOpener#open}.
 */
public final class MenuTypes {
    private MenuTypes() {
    }

    public static <T extends AbstractContainerMenu> MenuType<T> create(MenuFactory<T> factory) {
        return new ExtendedScreenHandlerType<>((syncId, playerInventory, data) -> {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                    Unpooled.wrappedBuffer(data.bytes()), playerInventory.player.registryAccess());
            return factory.create(syncId, playerInventory, buffer);
        }, MenuOpenData.CODEC);
    }

    @FunctionalInterface
    public interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory inventory, FriendlyByteBuf buffer);
    }
}
