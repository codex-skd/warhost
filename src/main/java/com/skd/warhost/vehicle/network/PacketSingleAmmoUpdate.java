package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketSingleAmmoUpdate extends PacketVehicleBase {
    public static final Type<PacketSingleAmmoUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_single_ammo_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketSingleAmmoUpdate> STREAM_CODEC = codec(PacketSingleAmmoUpdate::new);

    private String ammoRegistryName = "";
    private int count;

    public PacketSingleAmmoUpdate() {
    }

    public PacketSingleAmmoUpdate(VehicleBase vehicle, String ammoRegistryName, int count) {
        super(vehicle);
        this.ammoRegistryName = ammoRegistryName;
        this.count = count;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeUtf(ammoRegistryName, 128);
        buffer.writeInt(count);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        ammoRegistryName = buffer.readUtf(128);
        count = buffer.readInt();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.ammoHelper.updateAmmoCount(ammoRegistryName, count);
    }

    public static void handle(PacketSingleAmmoUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
