package com.skd.warhost.core.network;

import com.skd.warhost.core.container.ContainerBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public record PacketGui(CompoundTag data) implements CustomPacketPayload {
    public static final Type<PacketGui> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "gui"));

    public static final StreamCodec<FriendlyByteBuf, PacketGui> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> buf.writeNbt(p.data()),
            buf -> {
                CompoundTag tag = buf.readNbt();
                return new PacketGui(tag == null ? new CompoundTag() : tag);
            }
    );

    private static final Map<String, Consumer<CompoundTag>> HANDLERS = new HashMap<>();

    public static void registerHandler(String type, Consumer<CompoundTag> handler) {
        HANDLERS.put(type, handler);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketGui payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            CompoundTag data = payload.data();
            Player player = context.player();
            String type = data.contains("type") ? data.getString("type") : "";
            Consumer<CompoundTag> handler = HANDLERS.get(type);
            if (handler != null) {
                handler.accept(data);
            } else if (player.containerMenu instanceof ContainerBase container) {
                container.onPacketData(data);
            }
        });
    }
}
