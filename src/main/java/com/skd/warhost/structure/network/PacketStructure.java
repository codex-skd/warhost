package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-bound full template data (1.12 PacketStructure). */
public class PacketStructure extends PacketBase {
    public static final Type<PacketStructure> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "structure"));
    public static final StreamCodec<FriendlyByteBuf, PacketStructure> STREAM_CODEC = codec(PacketStructure::new);

    private CompoundTag packetData = new CompoundTag();

    public PacketStructure() {
    }

    public PacketStructure(CompoundTag data) {
        this.packetData = data;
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

    public static void handle(PacketStructure payload, IPayloadContext context) {
        context.enqueueWork(() -> StructureTemplateManager.onTemplateData(payload.packetData));
    }
}
