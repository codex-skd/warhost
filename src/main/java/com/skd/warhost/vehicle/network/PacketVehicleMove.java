package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketVehicleMove extends PacketVehicleBase {
    public static final Type<PacketVehicleMove> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_move"));
    public static final StreamCodec<FriendlyByteBuf, PacketVehicleMove> STREAM_CODEC = codec(PacketVehicleMove::new);

    private double posX;
    private double posY;
    private double posZ;
    private boolean air;
    private float motion;
    private float yaw;
    private float pitch;

    public PacketVehicleMove() {
    }

    public PacketVehicleMove(VehicleBase vehicle, double posX, double posY, double posZ, boolean air, float motion, float yaw, float pitch) {
        super(vehicle);
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.air = air;
        this.motion = motion;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeDouble(posX);
        buffer.writeDouble(posY);
        buffer.writeDouble(posZ);
        buffer.writeBoolean(air);
        buffer.writeFloat(motion);
        buffer.writeFloat(yaw);
        buffer.writeFloat(pitch);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        posX = buffer.readDouble();
        posY = buffer.readDouble();
        posZ = buffer.readDouble();
        air = buffer.readBoolean();
        motion = buffer.readFloat();
        yaw = buffer.readFloat();
        pitch = buffer.readFloat();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.moveHelper.updateMoveData(posX, posY, posZ, air, motion, yaw, pitch);
    }

    public static void handle(PacketVehicleMove payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
