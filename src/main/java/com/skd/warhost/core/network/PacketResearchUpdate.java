package com.skd.warhost.core.network;

import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketResearchUpdate extends PacketBase {
    public static final Type<PacketResearchUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "research_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketResearchUpdate> STREAM_CODEC = codec(PacketResearchUpdate::new);

    private String playerName = "";
    private String toAdd = "";
    private boolean add;
    private boolean live;

    public PacketResearchUpdate() {
    }

    public PacketResearchUpdate(String playerName, String toAdd, boolean add, boolean live) {
        this.playerName = playerName;
        this.toAdd = toAdd;
        this.add = add;
        this.live = live;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(toAdd, 40);
        buffer.writeBoolean(add);
        buffer.writeBoolean(live);
        buffer.writeUtf(playerName, 16);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        toAdd = buffer.readUtf(40);
        add = buffer.readBoolean();
        live = buffer.readBoolean();
        playerName = buffer.readUtf(16);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketResearchUpdate payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.live) {
                if (payload.add) {
                    ResearchTracker.INSTANCE.addResearch(context.player().level(), payload.playerName, payload.toAdd);
                }
            } else {
                if (payload.add) {
                    ResearchTracker.INSTANCE.addQueuedGoal(context.player().level(), payload.playerName, payload.toAdd);
                } else {
                    ResearchTracker.INSTANCE.removeQueuedGoal(context.player().level(), payload.playerName, payload.toAdd);
                }
            }
        });
    }
}
