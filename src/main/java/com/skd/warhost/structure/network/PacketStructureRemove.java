package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-bound template removal (1.12 PacketStructureRemove). */
public class PacketStructureRemove extends PacketBase {
    public static final Type<PacketStructureRemove> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "structure_remove"));
    public static final StreamCodec<FriendlyByteBuf, PacketStructureRemove> STREAM_CODEC = codec(PacketStructureRemove::new);

    private String structureName = "";

    public PacketStructureRemove() {
    }

    public PacketStructureRemove(String name) {
        this.structureName = name;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(structureName);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        structureName = buffer.readUtf();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketStructureRemove payload, IPayloadContext context) {
        context.enqueueWork(() -> StructureTemplateManager.removeTemplate(payload.structureName));
    }
}
