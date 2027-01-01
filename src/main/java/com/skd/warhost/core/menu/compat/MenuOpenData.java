package com.skd.warhost.core.menu.compat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Opaque menu opening data, mirroring NeoForge menu-opening conventions on purpose. Later phases
 * use {@link MenuOpener#open} and replace {@code IMenuTypeExtension.create} with
 * {@link MenuTypes#create}.
 */
public record MenuOpenData(byte[] bytes) {
    public static final MenuOpenData EMPTY = new MenuOpenData(new byte[0]);

    public static final StreamCodec<RegistryFriendlyByteBuf, MenuOpenData> CODEC = StreamCodec.of(
            (buffer, data) -> buffer.writeByteArray(data.bytes()),
            buffer -> new MenuOpenData(buffer.readByteArray()));
}
