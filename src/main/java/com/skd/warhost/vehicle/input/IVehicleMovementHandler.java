package com.skd.warhost.vehicle.input;

import com.skd.warhost.vehicle.network.PacketVehicleInput;
import net.minecraft.client.KeyMapping;

import java.util.function.Consumer;

public interface IVehicleMovementHandler {
    KeyMapping getKeyBinding();

    KeyMapping getReverseKeyBinding();

    void updatePacket(PacketVehicleInput pkt);

    class Impl implements IVehicleMovementHandler {
        private final KeyMapping keyBinding;
        private final KeyMapping reverseKeyBinding;
        private final Consumer<PacketVehicleInput> doUpdatePacket;

        public Impl(KeyMapping keyBinding, KeyMapping reverseKeyBinding, Consumer<PacketVehicleInput> doUpdatePacket) {
            this.keyBinding = keyBinding;
            this.reverseKeyBinding = reverseKeyBinding;
            this.doUpdatePacket = doUpdatePacket;
        }

        @Override
        public KeyMapping getKeyBinding() {
            return keyBinding;
        }

        @Override
        public KeyMapping getReverseKeyBinding() {
            return reverseKeyBinding;
        }

        @Override
        public void updatePacket(PacketVehicleInput pkt) {
            doUpdatePacket.accept(pkt);
        }
    }
}
