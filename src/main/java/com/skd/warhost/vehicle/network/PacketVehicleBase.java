package com.skd.warhost.vehicle.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class PacketVehicleBase extends PacketBase {
    private int entityID;
    protected VehicleBase vehicle = null;

    protected PacketVehicleBase() {
    }

    protected PacketVehicleBase(VehicleBase vehicle) {
        this.entityID = vehicle.getId();
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityID);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        entityID = buffer.readVarInt();
    }

    public final void handlePayload(IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(entityID);
            if (entity instanceof VehicleBase vehicleBase) {
                this.vehicle = vehicleBase;
                this.execute();
            }
        });
    }

    protected abstract void execute();
}
