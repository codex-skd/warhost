package com.skd.warhost.core.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "warhost")
public final class NetworkHandler {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("warhost");
        registrar.playBidirectional(PacketGui.TYPE, PacketGui.STREAM_CODEC, PacketGui::handle);
        registrar.playToClient(PacketBlockEvent.TYPE, PacketBlockEvent.STREAM_CODEC, PacketBlockEvent::handle);
        registrar.playBidirectional(PacketEntity.TYPE, PacketEntity.STREAM_CODEC, PacketEntity::handle);
        registrar.playToServer(PacketItemInteraction.TYPE, PacketItemInteraction.STREAM_CODEC, PacketItemInteraction::handle);
        registrar.playToServer(PacketItemMouseScroll.TYPE, PacketItemMouseScroll.STREAM_CODEC, PacketItemMouseScroll::handle);
        registrar.playToClient(PacketManualReload.TYPE, PacketManualReload.STREAM_CODEC, PacketManualReload::handle);
        registrar.playToClient(PacketResearchInit.TYPE, PacketResearchInit.STREAM_CODEC, PacketResearchInit::handle);
        registrar.playToClient(PacketResearchStart.TYPE, PacketResearchStart.STREAM_CODEC, PacketResearchStart::handle);
        registrar.playBidirectional(PacketResearchUpdate.TYPE, PacketResearchUpdate.STREAM_CODEC, PacketResearchUpdate::handle);
        registrar.playToClient(com.skd.warhost.structure.network.PacketStructure.TYPE,
                com.skd.warhost.structure.network.PacketStructure.STREAM_CODEC, com.skd.warhost.structure.network.PacketStructure::handle);
        registrar.playToClient(com.skd.warhost.structure.network.PacketStructureEntry.TYPE,
                com.skd.warhost.structure.network.PacketStructureEntry.STREAM_CODEC, com.skd.warhost.structure.network.PacketStructureEntry::handle);
        registrar.playToClient(com.skd.warhost.structure.network.PacketStructureRemove.TYPE,
                com.skd.warhost.structure.network.PacketStructureRemove.STREAM_CODEC, com.skd.warhost.structure.network.PacketStructureRemove::handle);
        registrar.playToClient(com.skd.warhost.structure.network.PacketShowBoundingBoxes.TYPE,
                com.skd.warhost.structure.network.PacketShowBoundingBoxes.STREAM_CODEC, com.skd.warhost.structure.network.PacketShowBoundingBoxes::handle);
        registrar.playToClient(com.skd.warhost.structure.network.PacketHighlightBlock.TYPE,
                com.skd.warhost.structure.network.PacketHighlightBlock.STREAM_CODEC, com.skd.warhost.structure.network.PacketHighlightBlock::handle);
        registrar.playToServer(com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues.TYPE,
                com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues.STREAM_CODEC, com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues::handle);
        registrar.playToServer(com.skd.warhost.npc.network.PacketNpcCommand.TYPE,
                com.skd.warhost.npc.network.PacketNpcCommand.STREAM_CODEC, com.skd.warhost.npc.network.PacketNpcCommand::handle);
        registrar.playToServer(com.skd.warhost.npc.network.PacketExtendedReachAttack.TYPE,
                com.skd.warhost.npc.network.PacketExtendedReachAttack.STREAM_CODEC, com.skd.warhost.npc.network.PacketExtendedReachAttack::handle);
        registrar.playToServer(com.skd.warhost.npc.network.PacketNpcGui.TYPE,
                com.skd.warhost.npc.network.PacketNpcGui.STREAM_CODEC, com.skd.warhost.npc.network.PacketNpcGui::handle);
        registrar.playToClient(com.skd.warhost.npc.network.PacketFactionUpdate.TYPE,
                com.skd.warhost.npc.network.PacketFactionUpdate.STREAM_CODEC, com.skd.warhost.npc.network.PacketFactionUpdate::handle);
        registrar.playToClient(com.skd.warhost.npc.network.PacketTeamMembershipUpdate.TYPE,
                com.skd.warhost.npc.network.PacketTeamMembershipUpdate.STREAM_CODEC, com.skd.warhost.npc.network.PacketTeamMembershipUpdate::handle);
        registrar.playToClient(com.skd.warhost.npc.network.PacketTeamStandingUpdate.TYPE,
                com.skd.warhost.npc.network.PacketTeamStandingUpdate.STREAM_CODEC, com.skd.warhost.npc.network.PacketTeamStandingUpdate::handle);
        registrar.playToClient(com.skd.warhost.npc.network.PacketTeamStandingsUpdate.TYPE,
                com.skd.warhost.npc.network.PacketTeamStandingsUpdate.STREAM_CODEC, com.skd.warhost.npc.network.PacketTeamStandingsUpdate::handle);
        registrar.playToServer(com.skd.warhost.automation.network.PacketAutomationGui.TYPE,
                com.skd.warhost.automation.network.PacketAutomationGui.STREAM_CODEC, com.skd.warhost.automation.network.PacketAutomationGui::handle);
        registrar.playToServer(com.skd.warhost.vehicle.network.PacketAimUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketAimUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketAimUpdate::handle);
        registrar.playToServer(com.skd.warhost.vehicle.network.PacketAmmoSelect.TYPE,
                com.skd.warhost.vehicle.network.PacketAmmoSelect.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketAmmoSelect::handle);
        registrar.playToClient(com.skd.warhost.vehicle.network.PacketAmmoUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketAmmoUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketAmmoUpdate::handle);
        registrar.playToServer(com.skd.warhost.vehicle.network.PacketFireUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketFireUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketFireUpdate::handle);
        registrar.playToServer(com.skd.warhost.vehicle.network.PacketPackCommand.TYPE,
                com.skd.warhost.vehicle.network.PacketPackCommand.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketPackCommand::handle);
        registrar.playToClient(com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate::handle);
        registrar.playToClient(com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate::handle);
        registrar.playToClient(com.skd.warhost.vehicle.network.PacketUpgradeUpdate.TYPE,
                com.skd.warhost.vehicle.network.PacketUpgradeUpdate.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketUpgradeUpdate::handle);
        registrar.playToServer(com.skd.warhost.vehicle.network.PacketVehicleInput.TYPE,
                com.skd.warhost.vehicle.network.PacketVehicleInput.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketVehicleInput::handle);
        registrar.playToClient(com.skd.warhost.vehicle.network.PacketVehicleMove.TYPE,
                com.skd.warhost.vehicle.network.PacketVehicleMove.STREAM_CODEC, com.skd.warhost.vehicle.network.PacketVehicleMove::handle);
    }

    public static void sendToPlayer(Player player, CustomPacketPayload payload) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && NetworkRegistry.hasChannel(serverPlayer.connection, payload.type().id())) {
            PacketDistributor.sendToPlayer(serverPlayer, payload);
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    public static void sendToAllTracking(net.minecraft.world.entity.Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    private NetworkHandler() {
    }
}
