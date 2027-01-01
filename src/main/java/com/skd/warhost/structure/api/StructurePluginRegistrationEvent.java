package com.skd.warhost.structure.api;

public class StructurePluginRegistrationEvent extends net.neoforged.bus.api.Event {
    public final IStructurePluginRegister register;

    public StructurePluginRegistrationEvent(IStructurePluginRegister register) {
        this.register = register;
    }
}
