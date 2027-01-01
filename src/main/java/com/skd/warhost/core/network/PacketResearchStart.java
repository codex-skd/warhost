package com.skd.warhost.core.network;

import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketResearchStart extends PacketBase {
    public static final Type<PacketResearchStart> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "research_start"));
    public static final StreamCodec<FriendlyByteBuf, PacketResearchStart> STREAM_CODEC = codec(PacketResearchStart::new);

    private String playerName = "";
    private String toAdd = "";
    private boolean start;

    public PacketResearchStart() {
    }

    public PacketResearchStart(String playerName, String toAdd, boolean start) {
        this.playerName = playerName;
        this.toAdd = toAdd;
        this.start = start;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(toAdd, 40);
        buffer.writeUtf(playerName, 16);
        buffer.writeBoolean(start);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        toAdd = buffer.readUtf(40);
        playerName = buffer.readUtf(16);
        start = buffer.readBoolean();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketResearchStart payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.start) {
                ResearchTracker.INSTANCE.startResearch(context.player().level(), payload.playerName, payload.toAdd);
            } else {
                ResearchTracker.INSTANCE.finishResearch(context.player().level(), payload.playerName, payload.toAdd);
            }
        });
    }
}
