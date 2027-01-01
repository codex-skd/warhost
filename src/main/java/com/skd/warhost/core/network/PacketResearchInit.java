package com.skd.warhost.core.network;

import com.skd.warhost.core.research.ResearchData;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketResearchInit extends PacketBase {
    public static final Type<PacketResearchInit> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "research_init"));
    public static final StreamCodec<FriendlyByteBuf, PacketResearchInit> STREAM_CODEC = codec(PacketResearchInit::new);

    private CompoundTag researchDataTag = new CompoundTag();

    public PacketResearchInit() {
    }

    public PacketResearchInit(ResearchData data) {
        this.researchDataTag = data.writeToNBT(new CompoundTag());
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeNbt(researchDataTag);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        researchDataTag = tag == null ? new CompoundTag() : tag;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketResearchInit payload, IPayloadContext context) {
        context.enqueueWork(() -> ResearchTracker.INSTANCE.onClientResearchReceived(payload.researchDataTag));
    }
}
