package com.skd.warhost.core.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;
import java.util.function.Consumer;
import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.npc.network.PacketFactionUpdate;
import com.skd.warhost.npc.network.PacketNpcCommand;
import com.skd.warhost.npc.network.PacketNpcGui;
import com.skd.warhost.npc.network.PacketTeamMembershipUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingsUpdate;
import com.skd.warhost.structure.network.PacketHighlightBlock;
import com.skd.warhost.structure.network.PacketShowBoundingBoxes;
import com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues;
import com.skd.warhost.structure.network.PacketStructure;
import com.skd.warhost.structure.network.PacketStructureEntry;
import com.skd.warhost.structure.network.PacketStructureRemove;
import com.skd.warhost.vehicle.network.PacketAimUpdate;
import com.skd.warhost.vehicle.network.PacketAmmoSelect;
import com.skd.warhost.vehicle.network.PacketAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketFireUpdate;
import com.skd.warhost.vehicle.network.PacketPackCommand;
import com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate;
import com.skd.warhost.vehicle.network.PacketUpgradeUpdate;
import com.skd.warhost.vehicle.network.PacketVehicleInput;
import com.skd.warhost.vehicle.network.PacketVehicleMove;

public final class NetworkHandler {
    private static volatile MinecraftServer server;
    private static volatile Consumer<CustomPacketPayload> clientSender;

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(startedServer -> server = startedServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(stoppedServer -> {
            if (server == stoppedServer) {
                server = null;
            }
        });

        PayloadTypeRegistry.playC2S().register(PacketGui.TYPE, PacketGui.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketGui.TYPE, PacketGui.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketBlockEvent.TYPE, PacketBlockEvent.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketSpawnData.TYPE, PacketSpawnData.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketEntity.TYPE, PacketEntity.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketEntity.TYPE, PacketEntity.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketItemInteraction.TYPE, PacketItemInteraction.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketItemMouseScroll.TYPE, PacketItemMouseScroll.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(
                com.skd.warhost.npc.network.PacketExtendedReachAttack.TYPE,
                com.skd.warhost.npc.network.PacketExtendedReachAttack.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PacketGui.TYPE, (payload, context) ->
                PacketGui.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketEntity.TYPE, (payload, context) ->
                PacketEntity.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketItemInteraction.TYPE, (payload, context) ->
                PacketItemInteraction.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketItemMouseScroll.TYPE, (payload, context) ->
                PacketItemMouseScroll.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(
                com.skd.warhost.npc.network.PacketExtendedReachAttack.TYPE, (payload, context) ->
                        com.skd.warhost.npc.network.PacketExtendedReachAttack.handle(
                                payload, PacketContext.of(context.player())));

        PayloadTypeRegistry.playS2C().register(PacketManualReload.TYPE, PacketManualReload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketResearchInit.TYPE, PacketResearchInit.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketResearchStart.TYPE, PacketResearchStart.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketResearchUpdate.TYPE, PacketResearchUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketStructure.TYPE, PacketStructure.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketStructureEntry.TYPE, PacketStructureEntry.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketStructureRemove.TYPE, PacketStructureRemove.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketShowBoundingBoxes.TYPE, PacketShowBoundingBoxes.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketHighlightBlock.TYPE, PacketHighlightBlock.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketFactionUpdate.TYPE, PacketFactionUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketTeamMembershipUpdate.TYPE, PacketTeamMembershipUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketTeamStandingUpdate.TYPE, PacketTeamStandingUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketTeamStandingsUpdate.TYPE, PacketTeamStandingsUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketAmmoUpdate.TYPE, PacketAmmoUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketSingleAmmoUpdate.TYPE, PacketSingleAmmoUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketTurretAnglesUpdate.TYPE, PacketTurretAnglesUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketUpgradeUpdate.TYPE, PacketUpgradeUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(PacketVehicleMove.TYPE, PacketVehicleMove.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketResearchUpdate.TYPE, PacketResearchUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketSoundBlockPlayerSpecValues.TYPE, PacketSoundBlockPlayerSpecValues.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketNpcCommand.TYPE, PacketNpcCommand.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketNpcGui.TYPE, PacketNpcGui.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketAutomationGui.TYPE, PacketAutomationGui.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketAimUpdate.TYPE, PacketAimUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketAmmoSelect.TYPE, PacketAmmoSelect.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketFireUpdate.TYPE, PacketFireUpdate.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketPackCommand.TYPE, PacketPackCommand.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PacketVehicleInput.TYPE, PacketVehicleInput.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PacketResearchUpdate.TYPE, (payload, context) ->
                PacketResearchUpdate.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketSoundBlockPlayerSpecValues.TYPE, (payload, context) ->
                PacketSoundBlockPlayerSpecValues.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketNpcCommand.TYPE, (payload, context) ->
                PacketNpcCommand.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketNpcGui.TYPE, (payload, context) ->
                PacketNpcGui.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketAutomationGui.TYPE, (payload, context) ->
                PacketAutomationGui.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketAimUpdate.TYPE, (payload, context) ->
                PacketAimUpdate.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketAmmoSelect.TYPE, (payload, context) ->
                PacketAmmoSelect.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketFireUpdate.TYPE, (payload, context) ->
                PacketFireUpdate.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketPackCommand.TYPE, (payload, context) ->
                PacketPackCommand.handle(payload, PacketContext.of(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(PacketVehicleInput.TYPE, (payload, context) ->
                PacketVehicleInput.handle(payload, PacketContext.of(context.player())));
    }

    public static void setClientSender(Consumer<CustomPacketPayload> sender) {
        clientSender = Objects.requireNonNull(sender);
    }

    public static void sendToPlayer(Player player, CustomPacketPayload payload) {
        if (player instanceof ServerPlayer serverPlayer && ServerPlayNetworking.canSend(serverPlayer, payload.type())) {
            ServerPlayNetworking.send(serverPlayer, payload);
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        Consumer<CustomPacketPayload> sender = clientSender;
        if (sender != null) {
            sender.accept(payload);
        }
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        MinecraftServer currentServer = server;
        if (currentServer != null) {
            PlayerLookup.all(currentServer).forEach(player -> sendToPlayer(player, payload));
        }
    }

    public static void sendToAllTracking(Entity entity, CustomPacketPayload payload) {
        PlayerLookup.tracking(entity).forEach(player -> sendToPlayer(player, payload));
    }

    private NetworkHandler() {
    }
}
