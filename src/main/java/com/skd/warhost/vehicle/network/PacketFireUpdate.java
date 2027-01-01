package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketFireUpdate extends PacketVehicleBase {
    public static final Type<PacketFireUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_fire_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketFireUpdate> STREAM_CODEC = codec(PacketFireUpdate::new);

    public PacketFireUpdate() {
    }

    public PacketFireUpdate(VehicleBase vehicle) {
        super(vehicle);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.firingHelper.handleFireUpdate();
    }

    public static void handle(PacketFireUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
