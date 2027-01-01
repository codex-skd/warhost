package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.gamedata.TeamData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketTeamMembershipUpdate. */
public class PacketTeamMembershipUpdate extends PacketBase {
    public static final Type<PacketTeamMembershipUpdate> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "team_membership_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketTeamMembershipUpdate> STREAM_CODEC =
            codec(PacketTeamMembershipUpdate::new);

    private ResourceLocation teamName = ResourceLocation.withDefaultNamespace("warhost");
    private String playerName = "";
    private boolean add;

    public PacketTeamMembershipUpdate() {
    }

    public PacketTeamMembershipUpdate(ResourceLocation teamName, String playerName, Action action) {
        this.teamName = teamName;
        this.playerName = playerName;
        this.add = action == Action.ADD;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(teamName);
        buffer.writeUtf(playerName);
        buffer.writeBoolean(add);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        teamName = buffer.readResourceLocation();
        playerName = buffer.readUtf();
        add = buffer.readBoolean();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketTeamMembershipUpdate payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            TeamData teamData = TeamData.get(context.player().level());
            if (payload.add) {
                teamData.addTeamMember(payload.teamName, payload.playerName);
            } else {
                teamData.removeTeamMember(payload.teamName, payload.playerName,
                        context.player().level().getGameTime(), false);
            }
        });
    }

    public enum Action {
        ADD,
        REMOVE
    }
}
