package com.skd.warhost.structure.api;

public class StructurePluginRegistrationEvent {
    public final IStructurePluginRegister register;

    public StructurePluginRegistrationEvent(IStructurePluginRegister register) {
        this.register = register;
    }
}
