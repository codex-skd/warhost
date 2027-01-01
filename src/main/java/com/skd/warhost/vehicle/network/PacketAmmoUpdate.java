package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketAmmoUpdate extends PacketVehicleBase {
    public static final Type<PacketAmmoUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_ammo_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketAmmoUpdate> STREAM_CODEC = codec(PacketAmmoUpdate::new);

    private CompoundTag ammoTag = new CompoundTag();

    public PacketAmmoUpdate() {
    }

    public PacketAmmoUpdate(VehicleBase vehicle, CompoundTag ammoTag) {
        super(vehicle);
        this.ammoTag = ammoTag;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeNbt(ammoTag);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        CompoundTag tag = buffer.readNbt();
        ammoTag = tag == null ? new CompoundTag() : tag;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.ammoHelper.updateAmmo(ammoTag);
    }

    public static void handle(PacketAmmoUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
