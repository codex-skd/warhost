package com.skd.warhost.client;

import com.skd.warhost.client.network.ClientNetworkHandler;
import com.skd.warhost.core.ClientEvents;
import com.skd.warhost.core.network.NetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class WarhostClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NetworkHandler.setClientSender(payload -> ClientPlayNetworking.send(payload));
        ClientNetworkHandler.register();
        ClientEvents.register();
    }
}
