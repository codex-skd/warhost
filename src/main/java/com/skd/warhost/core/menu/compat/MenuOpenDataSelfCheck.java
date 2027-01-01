package com.skd.warhost.core.menu.compat;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * Compilable, opt-in check for the menu compatibility API, whose NeoForge-mirroring names are
 * intentional. Later phases replace {@code player.openMenu(...)} with {@link MenuOpener#open} and
 * {@code IMenuTypeExtension.create} with {@link MenuTypes#create}.
 */
public final class MenuOpenDataSelfCheck {
    private MenuOpenDataSelfCheck() {
    }

    static void run() {
        BlockPos expectedPos = new BlockPos(12, 34, -56);
        int expectedEntityId = 987654;
        RegistryFriendlyByteBuf source = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        source.writeBlockPos(expectedPos);
        source.writeVarInt(expectedEntityId);
        byte[] payload = new byte[source.readableBytes()];
        source.getBytes(source.readerIndex(), payload);
        source.release();

        RegistryFriendlyByteBuf encoded = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        MenuOpenData.CODEC.encode(encoded, new MenuOpenData(payload));
        encoded.readerIndex(0);
        MenuOpenData decoded = MenuOpenData.CODEC.decode(encoded);
        encoded.release();

        RegistryFriendlyByteBuf roundTrip = new RegistryFriendlyByteBuf(
                Unpooled.wrappedBuffer(decoded.bytes()), RegistryAccess.EMPTY);
        if (!expectedPos.equals(roundTrip.readBlockPos()) || roundTrip.readVarInt() != expectedEntityId) {
            throw new IllegalStateException("Menu opening data did not round-trip");
        }
        roundTrip.release();
    }
}
