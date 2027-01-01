package com.skd.warhost.vehicle.network;

import com.skd.warhost.vehicle.entity.VehicleBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketUpgradeUpdate extends PacketVehicleBase {
    public static final Type<PacketUpgradeUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "vehicle_upgrade_update"));
    public static final StreamCodec<FriendlyByteBuf, PacketUpgradeUpdate> STREAM_CODEC = codec(PacketUpgradeUpdate::new);

    private String[] upgradeRegistryNames = new String[0];
    private String[] armorRegistryNames = new String[0];

    public PacketUpgradeUpdate() {
    }

    public PacketUpgradeUpdate(VehicleBase vehicle) {
        super(vehicle);
        upgradeRegistryNames = vehicle.upgradeHelper.serializeUpgrades();
        armorRegistryNames = vehicle.upgradeHelper.serializeInstalledArmors();
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        super.write(buffer);
        buffer.writeInt(upgradeRegistryNames.length);
        for (String upgrade : upgradeRegistryNames) {
            buffer.writeUtf(upgrade, 128);
        }
        buffer.writeInt(armorRegistryNames.length);
        for (String armor : armorRegistryNames) {
            buffer.writeUtf(armor, 128);
        }
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        super.read(buffer);
        upgradeRegistryNames = new String[buffer.readInt()];
        for (int i = 0; i < upgradeRegistryNames.length; i++) {
            upgradeRegistryNames[i] = buffer.readUtf(128);
        }
        armorRegistryNames = new String[buffer.readInt()];
        for (int i = 0; i < armorRegistryNames.length; i++) {
            armorRegistryNames[i] = buffer.readUtf(128);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    protected void execute() {
        vehicle.upgradeHelper.updateUpgrades(armorRegistryNames, upgradeRegistryNames);
    }

    public static void handle(PacketUpgradeUpdate payload, IPayloadContext context) {
        payload.handlePayload(context);
    }
}
