package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.faction.FactionEntry;
import com.skd.warhost.npc.gamedata.TeamData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketTeamStandingsUpdate. */
public class PacketTeamStandingsUpdate extends PacketBase {
    public static final Type<PacketTeamStandingsUpdate> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "team_standings_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketTeamStandingsUpdate> STREAM_CODEC =
            codec(PacketTeamStandingsUpdate::new);

    private ResourceLocation teamName = ResourceLocation.withDefaultNamespace("warhost");
    private FactionEntry factionEntry = new FactionEntry();

    public PacketTeamStandingsUpdate() {
    }

    public PacketTeamStandingsUpdate(ResourceLocation teamName, FactionEntry factionEntry) {
        this.teamName = teamName;
        this.factionEntry = factionEntry;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(teamName);
        buffer.writeNbt(factionEntry.writeToNBT(new CompoundTag()));
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        teamName = buffer.readResourceLocation();
        CompoundTag tag = buffer.readNbt();
        factionEntry = tag == null ? null : new FactionEntry(tag);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketTeamStandingsUpdate payload, IPayloadContext context) {
        context.enqueueWork(() -> TeamData.get(context.player().level())
                .updateTeamStandings(payload.teamName, payload.factionEntry));
    }
}
