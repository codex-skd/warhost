package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketTurretAnglesUpdate extends PacketVehicleBase {
    public static final Type<PacketTurretAnglesUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_turret_angles_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketTurretAnglesUpdate> STREAM_CODEC = codec(PacketTurretAnglesUpdate::new);

    private float pitch;
    private float rotation;

    public PacketTurretAnglesUpdate() {
    }

    public PacketTurretAnglesUpdate(VehicleBase vehicle, float pitch, float rotation) {
        super(vehicle);
        this.pitch = pitch;
        this.rotation = rotation;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeFloat(pitch);
        buffer.writeFloat(rotation);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        pitch = buffer.readFloat();
        rotation = buffer.readFloat();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.updateTurretAngles(pitch, rotation);
    }

    public static void handle(PacketTurretAnglesUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
