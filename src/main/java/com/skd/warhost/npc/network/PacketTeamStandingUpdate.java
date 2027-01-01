package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.gamedata.TeamData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketTeamStandingUpdate. */
public class PacketTeamStandingUpdate extends PacketBase {
    public static final Type<PacketTeamStandingUpdate> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "team_standing_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketTeamStandingUpdate> STREAM_CODEC =
            codec(PacketTeamStandingUpdate::new);

    private ResourceLocation teamName = ResourceLocation.withDefaultNamespace("warhost");
    private String factionName = "";
    private int standing;

    public PacketTeamStandingUpdate() {
    }

    public PacketTeamStandingUpdate(ResourceLocation teamName, String factionName, int standing) {
        this.teamName = teamName;
        this.factionName = factionName;
        this.standing = standing;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(teamName);
        buffer.writeUtf(factionName);
        buffer.writeVarInt(standing);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        teamName = buffer.readResourceLocation();
        factionName = buffer.readUtf();
        standing = buffer.readVarInt();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketTeamStandingUpdate payload, IPayloadContext context) {
        context.enqueueWork(() -> TeamData.get(context.player().level())
                .updateTeamStanding(payload.teamName, payload.factionName, payload.standing));
    }
}
