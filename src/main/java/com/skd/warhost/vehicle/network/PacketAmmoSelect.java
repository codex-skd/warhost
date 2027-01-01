package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketAmmoSelect extends PacketVehicleBase {
    public static final Type<PacketAmmoSelect> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_ammo_select"));
    public static final StreamCodec<FriendlyByteBuf, PacketAmmoSelect> STREAM_CODEC = codec(PacketAmmoSelect::new);

    private String ammoRegistryName = "";

    public PacketAmmoSelect() {
    }

    public PacketAmmoSelect(VehicleBase vehicle, String ammoRegistryName) {
        super(vehicle);
        this.ammoRegistryName = ammoRegistryName;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeUtf(ammoRegistryName, 128);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        ammoRegistryName = buffer.readUtf(128);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.ammoHelper.updateSelectedAmmo(ammoRegistryName);
    }

    public static void handle(PacketAmmoSelect payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
