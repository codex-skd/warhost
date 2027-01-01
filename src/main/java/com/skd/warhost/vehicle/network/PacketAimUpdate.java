package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

public class PacketAimUpdate extends PacketVehicleBase {
    public static final Type<PacketAimUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_aim_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketAimUpdate> STREAM_CODEC = codec(PacketAimUpdate::new);

    private Optional<Float> pitch = Optional.empty();
    private Optional<Float> yaw = Optional.empty();
    private Optional<Float> power = Optional.empty();

    public PacketAimUpdate() {
    }

    public PacketAimUpdate(VehicleBase vehicle, Optional<Float> pitch, Optional<Float> yaw, Optional<Float> power) {
        super(vehicle);
        this.pitch = pitch;
        this.yaw = yaw;
        this.power = power;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeBoolean(pitch.isPresent());
        pitch.ifPresent(buffer::writeFloat);
        buffer.writeBoolean(yaw.isPresent());
        yaw.ifPresent(buffer::writeFloat);
        buffer.writeBoolean(power.isPresent());
        power.ifPresent(buffer::writeFloat);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        pitch = buffer.readBoolean() ? Optional.of(buffer.readFloat()) : Optional.empty();
        yaw = buffer.readBoolean() ? Optional.of(buffer.readFloat()) : Optional.empty();
        power = buffer.readBoolean() ? Optional.of(buffer.readFloat()) : Optional.empty();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.firingHelper.updateAim(pitch, yaw, power);
    }

    public static void handle(PacketAimUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
