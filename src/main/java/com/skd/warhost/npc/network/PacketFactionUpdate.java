package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.gamedata.FactionData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketFactionUpdate: faction init and standing updates to the client. */
public class PacketFactionUpdate extends PacketBase {
    public static final Type<PacketFactionUpdate> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "faction_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketFactionUpdate> STREAM_CODEC = codec(PacketFactionUpdate::new);

    private CompoundTag packetData = new CompoundTag();

    public PacketFactionUpdate() {
    }

    public PacketFactionUpdate(CompoundTag tag) {
        this.packetData = tag;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeNbt(packetData);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        packetData = tag == null ? new CompoundTag() : tag;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketFactionUpdate payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!payload.packetData.isEmpty()) {
                FactionData.get(context.player().level()).handlePacketData(context.player(), payload.packetData);
            }
        });
    }
}
