package com.skd.warhost.npc.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

import java.util.HashMap;
import java.util.Map;

public final class AWNPCSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "warhost");
    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> SOUND_EVENTS = new HashMap<>();

    public static final DeferredHolder<SoundEvent, SoundEvent> HUMAN_HURT = register("human_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HUMAN_FEMALE_HURT = register("human_female_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HUMAN_FEMALE_DEATH = register("human_female_death");

    private static final String[] ALL_SOUNDS = {
            "bard.tune1", "bard.tune2", "bard.tune3", "bard.tune4", "bard.tune5", "bard.tune6",
            "teleport_in", "teleport_out",
            "barbarian_attack", "barbarian_hurt", "beast_attack", "beast_death", "beast_hurt",
            "brigand_attack", "brigand_death", "brigand_hurt",
            "coven_dryad_death", "coven_dryad_hurt", "coven_familiar_attack", "coven_familiar_death",
            "coven_familiar_hurt", "coven_puppet_attack", "coven_puppet_death", "coven_puppet_hurt",
            "coven_satyr_death", "coven_satyr_hurt", "coven_scarecrow_attack", "coven_scarecrow_death",
            "coven_scarecrow_hurt", "coven_witch_attack", "coven_witch_death", "coven_witch_hurt",
            "dwarf_attack", "dwarf_death", "dwarf_hurt", "elf_attack", "elf_death", "elf_hurt",
            "ent_attack", "ent_death", "ent_hurt", "gargoyle_attack", "gargoyle_death", "gargoyle_hurt",
            "giant_attack", "giant_death", "giant_hurt", "gnome_attack", "gnome_death", "gnome_hurt",
            "gremlin_attack", "gremlin_death", "gremlin_hurt", "hobbit_attack", "hobbit_death", "hobbit_hurt",
            "human_attack", "human_death", "human_female_attack", "human_female_death", "human_female_hurt",
            "human_hurt", "ishtari_anubite_attack", "ishtari_anubite_death", "ishtari_anubite_hurt",
            "ishtari_mummy_attack", "ishtari_mummy_death", "ishtari_mummy_hurt", "ishtari_pharoah_attack",
            "ishtari_pharoah_death", "ishtari_pharoah_hurt", "klown_attack", "klown_death", "klown_hurt",
            "kobold_attack", "kobold_death", "kobold_hurt", "kong_ape_attack", "kong_ape_death", "kong_ape_hurt",
            "lizardman_ambient", "lizardman_attack", "lizardman_death", "lizardman_hurt",
            "malice_attack", "malice_death", "malice_hurt", "monster_attack", "monster_death", "monster_hurt",
            "norska_attack", "norska_death", "norska_hurt", "orc_ambient", "orc_attack", "orc_death", "orc_hurt",
            "orc_uruk_attack", "orc_uruk_death", "orc_uruk_hurt", "pirate_ambient", "pirate_attack",
            "pirate_death", "pirate_hurt", "skeleton_death", "skeleton_hurt", "vampire_attack",
            "vampire_boss_attack", "vampire_boss_death", "vampire_boss_hurt", "vampire_bride_attack",
            "vampire_bride_death", "vampire_bride_hurt", "vampire_death", "vampire_hurt",
            "zombie_ambient", "zombie_attack", "zombie_death", "zombie_hurt"
    };

    static {
        for (String name : ALL_SOUNDS) {
            if (!SOUND_EVENTS.containsKey(name)) {
                register(name);
            }
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        DeferredHolder<SoundEvent, SoundEvent> holder = SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("warhost", name)));
        SOUND_EVENTS.put(name, holder);
        return holder;
    }

    public static boolean isValidSound(String sound) {
        return SOUND_EVENTS.containsKey(sound);
    }

    public static SoundEvent getSoundEventFromString(String name) {
        if (name == null) {
            return null;
        }
        DeferredHolder<SoundEvent, SoundEvent> holder = SOUND_EVENTS.get(name.toLowerCase());
        return holder == null ? null : holder.get();
    }

    private AWNPCSounds() {
    }
}
