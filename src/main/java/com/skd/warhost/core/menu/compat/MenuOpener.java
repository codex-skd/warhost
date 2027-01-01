package com.skd.warhost.core.menu.compat;

import java.util.OptionalInt;
import java.util.function.Consumer;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/**
 * Mirrors NeoForge's {@code Player.openMenu} overloads on purpose. Later phases replace
 * {@code player.openMenu(...)} with {@link #open} and {@code IMenuTypeExtension.create} with
 * {@link MenuTypes#create}.
 */
public final class MenuOpener {
    private MenuOpener() {
    }

    public static OptionalInt open(Player player, MenuProvider provider,
            Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return OptionalInt.empty();
        }

        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), serverPlayer.registryAccess());
        byte[] bytes;
        try {
            extraDataWriter.accept(buffer);
            bytes = new byte[buffer.readableBytes()];
            buffer.getBytes(buffer.readerIndex(), bytes);
        } finally {
            buffer.release();
        }

        return serverPlayer.openMenu(factory(provider, new MenuOpenData(bytes)));
    }

    public static OptionalInt open(Player player, MenuProvider provider, BlockPos pos) {
        return open(player, provider, buffer -> buffer.writeBlockPos(pos));
    }

    public static OptionalInt open(Player player, MenuProvider provider) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return OptionalInt.empty();
        }
        return serverPlayer.openMenu(factory(provider, MenuOpenData.EMPTY));
    }

    private static ExtendedScreenHandlerFactory<MenuOpenData> factory(MenuProvider provider, MenuOpenData data) {
        return new ExtendedScreenHandlerFactory<>() {
            @Override
            public MenuOpenData getScreenOpeningData(ServerPlayer player) {
                return data;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int syncId,
                    Inventory playerInventory, Player player) {
                return provider.createMenu(syncId, playerInventory, player);
            }
        };
    }
}
