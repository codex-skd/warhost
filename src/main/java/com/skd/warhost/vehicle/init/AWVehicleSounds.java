package com.skd.warhost.vehicle.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

public final class AWVehicleSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "warhost");

    public static final DeferredHolder<SoundEvent, SoundEvent> BALLISTA_BOLT_HIT_ENTITY = register("ballista_bolt_hit_entity");
    public static final DeferredHolder<SoundEvent, SoundEvent> BALLISTA_BOLT_HIT_GROUND = register("ballista_bolt_hit_ground");
    public static final DeferredHolder<SoundEvent, SoundEvent> BALLISTA_LAUNCH = register("ballista_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> BALLISTA_RELOAD = register("ballista_reload");
    public static final DeferredHolder<SoundEvent, SoundEvent> BATTERING_RAM_HIT_WOOD = register("battering_ram_hit_wood");
    public static final DeferredHolder<SoundEvent, SoundEvent> BATTERING_RAM_HIT_IRON = register("battering_ram_hit_iron");
    public static final DeferredHolder<SoundEvent, SoundEvent> BATTERING_RAM_HIT_STONE = register("battering_ram_hit_stone");
    public static final DeferredHolder<SoundEvent, SoundEvent> BATTERING_RAM_LAUNCH = register("battering_ram_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> CATAPULT_LAUNCH = register("catapult_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> CATAPULT_RELOAD = register("catapult_reload");
    public static final DeferredHolder<SoundEvent, SoundEvent> GIANT_TREBUCHET_LAUNCH = register("giant_trebuchet_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREBUCHET_LAUNCH = register("trebuchet_launch");
    public static final DeferredHolder<SoundEvent, SoundEvent> TREBUCHET_RELOAD = register("trebuchet_reload");
    public static final DeferredHolder<SoundEvent, SoundEvent> VEHICLE_MOVING = register("vehicle_moving");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath("warhost", name)));
    }

    private AWVehicleSounds() {
    }
}
