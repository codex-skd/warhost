package com.skd.warhost.core.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.Supplier;

/**
 * Base for the 1.12 packet family, now a CustomPacketPayload with an explicit stream codec.
 */
public abstract class PacketBase implements CustomPacketPayload {
    protected abstract void write(FriendlyByteBuf buffer);

    protected abstract void read(FriendlyByteBuf buffer);

    public static <T extends PacketBase> StreamCodec<FriendlyByteBuf, T> codec(Supplier<T> factory) {
        return StreamCodec.of((buffer, payload) -> payload.write(buffer), buffer -> {
            T payload = factory.get();
            payload.read(buffer);
            return payload;
        });
    }
}
