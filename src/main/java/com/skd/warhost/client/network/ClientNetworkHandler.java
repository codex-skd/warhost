package com.skd.warhost.client.network;

import com.skd.warhost.core.network.PacketBlockEvent;
import com.skd.warhost.core.network.PacketContext;
import com.skd.warhost.core.network.PacketEntity;
import com.skd.warhost.core.network.PacketGui;
import com.skd.warhost.core.network.PacketManualReload;
import com.skd.warhost.core.network.PacketResearchInit;
import com.skd.warhost.core.network.PacketResearchStart;
import com.skd.warhost.core.network.PacketResearchUpdate;
import com.skd.warhost.core.network.PacketSpawnData;
import com.skd.warhost.npc.network.PacketFactionUpdate;
import com.skd.warhost.npc.network.PacketTeamMembershipUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingsUpdate;
import com.skd.warhost.structure.network.PacketHighlightBlock;
import com.skd.warhost.structure.network.PacketShowBoundingBoxes;
import com.skd.warhost.structure.network.PacketStructure;
import com.skd.warhost.structure.network.PacketStructureEntry;
import com.skd.warhost.structure.network.PacketStructureRemove;
import com.skd.warhost.vehicle.network.PacketAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate;
import com.skd.warhost.vehicle.network.PacketUpgradeUpdate;
import com.skd.warhost.vehicle.network.PacketVehicleMove;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientNetworkHandler {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(PacketGui.TYPE, (payload, context) ->
                PacketGui.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketBlockEvent.TYPE, (payload, context) ->
                PacketBlockEvent.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketEntity.TYPE, (payload, context) ->
                PacketEntity.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketSpawnData.TYPE, (payload, context) ->
                PacketSpawnData.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketManualReload.TYPE, (payload, context) ->
                PacketManualReload.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketResearchInit.TYPE, (payload, context) ->
                PacketResearchInit.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketResearchStart.TYPE, (payload, context) ->
                PacketResearchStart.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketResearchUpdate.TYPE, (payload, context) ->
                PacketResearchUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketStructure.TYPE, (payload, context) ->
                PacketStructure.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketStructureEntry.TYPE, (payload, context) ->
                PacketStructureEntry.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketStructureRemove.TYPE, (payload, context) ->
                PacketStructureRemove.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketShowBoundingBoxes.TYPE, (payload, context) ->
                PacketShowBoundingBoxes.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketHighlightBlock.TYPE, (payload, context) ->
                PacketHighlightBlock.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketFactionUpdate.TYPE, (payload, context) ->
                PacketFactionUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketTeamMembershipUpdate.TYPE, (payload, context) ->
                PacketTeamMembershipUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketTeamStandingUpdate.TYPE, (payload, context) ->
                PacketTeamStandingUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketTeamStandingsUpdate.TYPE, (payload, context) ->
                PacketTeamStandingsUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketAmmoUpdate.TYPE, (payload, context) ->
                PacketAmmoUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketSingleAmmoUpdate.TYPE, (payload, context) ->
                PacketSingleAmmoUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketTurretAnglesUpdate.TYPE, (payload, context) ->
                PacketTurretAnglesUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketUpgradeUpdate.TYPE, (payload, context) ->
                PacketUpgradeUpdate.handle(payload, PacketContext.of(context.player())));
        ClientPlayNetworking.registerGlobalReceiver(PacketVehicleMove.TYPE, (payload, context) ->
                PacketVehicleMove.handle(payload, PacketContext.of(context.player())));
    }

    private ClientNetworkHandler() {
    }
}
