package com.skd.warhost.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkProtocol;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.function.BiConsumer;

/**
 * Forge network entry point. Payloads keep their NeoForge-style {@code TYPE}/{@code STREAM_CODEC}/
 * {@code handle(payload, IPayloadContext)} shape; this class registers them on a single
 * {@link SimpleChannel} and sends them through it.
 */
public final class NetworkHandler {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named("warhost:main")
            .networkProtocolVersion(1)
            .simpleChannel();

    /** Registers every payload. Call once from the common setup (enqueueWork). */
    public static void register() {
        add(PacketGui.class, PacketGui.STREAM_CODEC, null, PacketGui::handle);
        add(PacketBlockEvent.class, PacketBlockEvent.STREAM_CODEC, PacketFlow.CLIENTBOUND, PacketBlockEvent::handle);
        add(PacketEntity.class, PacketEntity.STREAM_CODEC, null, PacketEntity::handle);
        add(PacketItemInteraction.class, PacketItemInteraction.STREAM_CODEC, PacketFlow.SERVERBOUND, PacketItemInteraction::handle);
        add(PacketItemMouseScroll.class, PacketItemMouseScroll.STREAM_CODEC, PacketFlow.SERVERBOUND, PacketItemMouseScroll::handle);
        add(PacketManualReload.class, PacketManualReload.STREAM_CODEC, PacketFlow.CLIENTBOUND, PacketManualReload::handle);
        add(PacketResearchInit.class, PacketResearchInit.STREAM_CODEC, PacketFlow.CLIENTBOUND, PacketResearchInit::handle);
        add(PacketResearchStart.class, PacketResearchStart.STREAM_CODEC, PacketFlow.CLIENTBOUND, PacketResearchStart::handle);
        add(PacketResearchUpdate.class, PacketResearchUpdate.STREAM_CODEC, null, PacketResearchUpdate::handle);
        add(com.skd.warhost.structure.network.PacketStructure.class, com.skd.warhost.structure.network.PacketStructure.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.structure.network.PacketStructure::handle);
        add(com.skd.warhost.structure.network.PacketStructureEntry.class, com.skd.warhost.structure.network.PacketStructureEntry.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.structure.network.PacketStructureEntry::handle);
        add(com.skd.warhost.structure.network.PacketStructureRemove.class, com.skd.warhost.structure.network.PacketStructureRemove.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.structure.network.PacketStructureRemove::handle);
        add(com.skd.warhost.structure.network.PacketShowBoundingBoxes.class, com.skd.warhost.structure.network.PacketShowBoundingBoxes.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.structure.network.PacketShowBoundingBoxes::handle);
        add(com.skd.warhost.structure.network.PacketHighlightBlock.class, com.skd.warhost.structure.network.PacketHighlightBlock.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.structure.network.PacketHighlightBlock::handle);
        add(com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues.class, com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues::handle);
        add(com.skd.warhost.npc.network.PacketNpcCommand.class, com.skd.warhost.npc.network.PacketNpcCommand.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.npc.network.PacketNpcCommand::handle);
        add(com.skd.warhost.npc.network.PacketExtendedReachAttack.class, com.skd.warhost.npc.network.PacketExtendedReachAttack.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.npc.network.PacketExtendedReachAttack::handle);
        add(com.skd.warhost.npc.network.PacketNpcGui.class, com.skd.warhost.npc.network.PacketNpcGui.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.npc.network.PacketNpcGui::handle);
        add(com.skd.warhost.npc.network.PacketFactionUpdate.class, com.skd.warhost.npc.network.PacketFactionUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.npc.network.PacketFactionUpdate::handle);
        add(com.skd.warhost.npc.network.PacketTeamMembershipUpdate.class, com.skd.warhost.npc.network.PacketTeamMembershipUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.npc.network.PacketTeamMembershipUpdate::handle);
        add(com.skd.warhost.npc.network.PacketTeamStandingUpdate.class, com.skd.warhost.npc.network.PacketTeamStandingUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.npc.network.PacketTeamStandingUpdate::handle);
        add(com.skd.warhost.npc.network.PacketTeamStandingsUpdate.class, com.skd.warhost.npc.network.PacketTeamStandingsUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.npc.network.PacketTeamStandingsUpdate::handle);
        add(com.skd.warhost.automation.network.PacketAutomationGui.class, com.skd.warhost.automation.network.PacketAutomationGui.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.automation.network.PacketAutomationGui::handle);
        add(com.skd.warhost.vehicle.network.PacketAimUpdate.class, com.skd.warhost.vehicle.network.PacketAimUpdate.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.vehicle.network.PacketAimUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketAmmoSelect.class, com.skd.warhost.vehicle.network.PacketAmmoSelect.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.vehicle.network.PacketAmmoSelect::handle);
        add(com.skd.warhost.vehicle.network.PacketAmmoUpdate.class, com.skd.warhost.vehicle.network.PacketAmmoUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.vehicle.network.PacketAmmoUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketFireUpdate.class, com.skd.warhost.vehicle.network.PacketFireUpdate.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.vehicle.network.PacketFireUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketPackCommand.class, com.skd.warhost.vehicle.network.PacketPackCommand.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.vehicle.network.PacketPackCommand::handle);
        add(com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate.class, com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate.class, com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketUpgradeUpdate.class, com.skd.warhost.vehicle.network.PacketUpgradeUpdate.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.vehicle.network.PacketUpgradeUpdate::handle);
        add(com.skd.warhost.vehicle.network.PacketVehicleInput.class, com.skd.warhost.vehicle.network.PacketVehicleInput.STREAM_CODEC, PacketFlow.SERVERBOUND, com.skd.warhost.vehicle.network.PacketVehicleInput::handle);
        add(com.skd.warhost.vehicle.network.PacketVehicleMove.class, com.skd.warhost.vehicle.network.PacketVehicleMove.STREAM_CODEC, PacketFlow.CLIENTBOUND, com.skd.warhost.vehicle.network.PacketVehicleMove::handle);
    }

    private static <M extends CustomPacketPayload> void add(Class<M> type,
            StreamCodec<? super RegistryFriendlyByteBuf, M> codec, PacketFlow flow,
            BiConsumer<M, IPayloadContext> handler) {
        CHANNEL.messageBuilder(type, NetworkProtocol.PLAY)
                .direction(flow)
                .encoder((message, buf) -> codec.encode(buf, message))
                .decoder(codec::decode)
                .consumerNetworkThread((message, context) -> {
                    handler.accept(message, new IPayloadContext(context));
                    context.setPacketHandled(true);
                })
                .add();
    }

    public static void sendToPlayer(Player player, CustomPacketPayload payload) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && CHANNEL.isRemotePresent(serverPlayer.connection.getConnection())) {
            CHANNEL.send(payload, PacketDistributor.PLAYER.with(serverPlayer));
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.ALL.noArg());
    }

    public static void sendToAllTracking(net.minecraft.world.entity.Entity entity, CustomPacketPayload payload) {
        CHANNEL.send(payload, PacketDistributor.TRACKING_ENTITY.with(entity));
    }

    private NetworkHandler() {
    }
}
