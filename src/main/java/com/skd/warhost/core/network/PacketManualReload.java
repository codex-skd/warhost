package com.skd.warhost.core.network;

import com.skd.warhost.core.manual.ManualContentRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketManualReload extends PacketBase {
    public static final Type<PacketManualReload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "manual_reload"));
    public static final StreamCodec<FriendlyByteBuf, PacketManualReload> STREAM_CODEC = codec(PacketManualReload::new);

    public PacketManualReload() {
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketManualReload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ManualContentRegistry.clearContents();
            ManualContentRegistry.reload();
            context.player().displayClientMessage(Component.literal("Manual content reloaded"), false);
        });
    }
}
