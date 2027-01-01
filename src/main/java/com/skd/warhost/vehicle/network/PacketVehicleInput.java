package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketVehicleInput extends PacketVehicleBase {
    public static final Type<PacketVehicleInput> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_input"));
    public static final StreamCodec<FriendlyByteBuf, PacketVehicleInput> STREAM_CODEC = codec(PacketVehicleInput::new);

    private byte forwardInput = 0;
    private byte turnInput = 0;
    private byte powerInput = 0;
    private byte rotationInput = 0;

    public PacketVehicleInput() {
    }

    public PacketVehicleInput(VehicleBase vehicle) {
        super(vehicle);
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeByte(forwardInput);
        buffer.writeByte(turnInput);
        buffer.writeByte(powerInput);
        buffer.writeByte(rotationInput);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        forwardInput = buffer.readByte();
        turnInput = buffer.readByte();
        powerInput = buffer.readByte();
        rotationInput = buffer.readByte();
    }

    public void setForwardInput(byte input) {
        forwardInput = input;
    }

    public void setTurnInput(byte input) {
        turnInput = input;
    }

    public void setPowerInput(byte input) {
        powerInput = input;
    }

    public void setRotationInput(byte input) {
        rotationInput = input;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.moveHelper.handleInputData(forwardInput, turnInput, powerInput, rotationInput);
    }

    public static void handle(PacketVehicleInput payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
