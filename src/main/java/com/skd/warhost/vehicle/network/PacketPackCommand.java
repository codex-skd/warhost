package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketPackCommand extends PacketVehicleBase {
    public static final Type<PacketPackCommand> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_pack_command"));
    public static final StreamCodec<FriendlyByteBuf, PacketPackCommand> STREAM_CODEC = codec(PacketPackCommand::new);

    public PacketPackCommand() {
    }

    public PacketPackCommand(VehicleBase vehicle) {
        super(vehicle);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.packVehicle();
    }

    public static void handle(PacketPackCommand payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
