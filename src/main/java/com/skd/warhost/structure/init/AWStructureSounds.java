package com.skd.warhost.structure.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

import java.util.HashSet;
import java.util.Set;

/** All sound events registered by the 1.12 structure module. */
public final class AWStructureSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "warhost");
    private static final Set<String> REGISTERED = new HashSet<>();

    public static final DeferredHolder<SoundEvent, SoundEvent> PROTECTION_FLAG_CLAIM = register("protection_flag_claim");
    public static final DeferredHolder<SoundEvent, SoundEvent> COFFIN_OPENS = register("coffin_opens");
    public static final DeferredHolder<SoundEvent, SoundEvent> URN_BREAK = register("urn_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> COIN_STACK_BREAK = register("coin_stack_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> COIN_STACK_INTERACT = register("coin_stack_interact");
    public static final DeferredHolder<SoundEvent, SoundEvent> IRON_GATE = register("iron_gate");
    public static final DeferredHolder<SoundEvent, SoundEvent> IRON_GATE_BREAK = register("iron_gate_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOODEN_GATE = register("wooden_gate");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOODEN_GATE_BREAK = register("wooden_gate_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> STONE_COFFIN_OPENS = register("stone_coffin_opens");
    public static final DeferredHolder<SoundEvent, SoundEvent> SANDSTONE_SARCOPHAGUS_OPENS = register("sandstone_sarcophagus_opens");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRISMARINE_COFFIN_OPENS = register("prismarine_coffin_opens");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEMONIC_COFFIN_OPENS = register("demonic_coffin_opens");

    private static final String[] ALL_SOUNDS = {
            "barbarian_drums_cautious",
            "barbarian_drums_distant",
            "barbarian_drums_slow_short",
            "barbarian_drums_warning",
            "barracks_ambiance",
            "clock_grandfather_chimes",
            "coffin_opens",
            "coin_stack_break",
            "coin_stack_interact",
            "creepy_chittering",
            "creepy_crypt_voice_1",
            "creepy_crypt_voice_2",
            "creepy_crypt_voice_4",
            "creepy_droning_1",
            "creepy_droning_2",
            "creepy_evil_girl",
            "creepy_ghostly_breath",
            "creepy_ghostly_whisper",
            "creepy_knock_knock",
            "creepy_spooky_ravens",
            "cthulhu",
            "cthulhu_background_1",
            "cthulhu_background_2",
            "cthulhu_background_3",
            "del_cashinhand",
            "del_cowboy",
            "del_dontbeaplonker",
            "del_dozytwonk",
            "del_gonnabecushty",
            "del_keepyourmitsoff",
            "del_millionares",
            "del_moneyforoldrope",
            "del_ohshutupyoutart",
            "del_packitin",
            "del_plonker",
            "del_youdipstick",
            "del_youpranny",
            "demonic_coffin_opens",
            "empire_church_bell",
            "evil_ambience_1",
            "evil_ambience_2",
            "evil_dark_prayer",
            "evil_demonichaunting1",
            "evil_demonichaunting2",
            "evil_demonichaunting3",
            "evil_demonichaunting4",
            "evil_getout",
            "gong_large",
            "gongs_1",
            "gongs_2",
            "gongs_3",
            "gongs_4",
            "gongs_5",
            "gongs_6",
            "grindstone_generic",
            "guardians_church_choir",
            "haunted_graveyard",
            "haunted_graveyard_entry_ambience",
            "haunted_graveyard_tree_rustling_leaves",
            "haunted_graveyard_wind_in_trees_01",
            "haunted_graveyard_wind_in_trees_02",
            "haunted_graveyard_wind_in_trees_03",
            "haunted_graveyard_wind_in_trees_04",
            "horn_1",
            "horn_3",
            "horn_5",
            "horn_6",
            "horn_7",
            "horn_8",
            "iron_gate",
            "iron_gate_break",
            "jungle_drums_1",
            "jungle_drums_2",
            "location_sigh_1",
            "magical_appearance",
            "market_generic",
            "market_generic_2",
            "myth_boldpredictions",
            "myth_pithhelmet",
            "mythbusters_eyebrow",
            "mythbusters_quack",
            "mythbusters_theresyourproblem",
            "nogg_church_bells",
            "nogg_clock_tower",
            "pirate_pugwash",
            "prismarine_coffin_opens",
            "protection_flag_claim",
            "religious_church_bells_12",
            "sandstone_sarcophagus_opens",
            "sarkonid_music",
            "stone_coffin_opens",
            "undead_ambience",
            "undead_haunting",
            "undead_spooky",
            "undead_vampire_evil_laugh",
            "undead_whispering_voices",
            "urn_break",
            "vampire_castle_organ_short",
            "vampire_crypt",
            "vampire_ghostly_voices",
            "vampire_organmusic",
            "vampire_watcher",
            "vampire_whispers",
            "village_carpenter_1",
            "village_carpenter_2",
            "village_carpenter_3",
            "village_carpenter_4",
            "village_carpenter_5",
            "village_farm_ambience_3",
            "village_general_ambience_1",
            "village_general_ambience_3",
            "village_lumberjack_1",
            "village_lumberjack_2",
            "village_market_general_background_1",
            "village_pigeons_1",
            "village_pigeons_2",
            "village_pigeons_3",
            "village_tavern_ambient_loop",
            "village_water_mill_wheel_turning",
            "village_weavers_loom",
            "village_well_crank",
            "village_windmill",
            "village_windmill_interior",
            "village_windmill_sails_turning_1",
            "village_windmill_sails_turning_2",
            "volcano",
            "volcano_1",
            "volcano_10",
            "volcano_2",
            "volcano_3",
            "volcano_4",
            "volcano_5",
            "volcano_6",
            "volcano_7",
            "volcano_8",
            "volcano_9",
            "volcano_erupts_1",
            "volcano_erupts_2",
            "volcano_erupts_3",
            "volcano_erupts_4",
            "volcano_explosion",
            "volcano_rumble",
            "witch_house_1",
            "witch_house_2_cackle",
            "witch_house_2_hungry",
            "witch_house_2_laugh_1",
            "witch_house_2_oooh",
            "witch_house_3",
            "witch_house_4",
            "witch_house_5_1",
            "witch_house_5_2",
            "witch_house_5_3",
            "witch_house_bubbling_cauldron_1",
            "witch_house_bubbling_cauldron_2",
            "witch_house_bubbling_cauldron_3",
            "witch_house_bubbling_cauldron_4",
            "witch_house_bugs",
            "witch_house_cat_screeching",
            "witch_house_crow_1",
            "witch_house_crow_2",
            "witch_house_mad_laugh",
            "witch_house_rats_squeak_1",
            "witch_house_rats_squeak_2",
            "witch_house_rats_squeak_3",
            "witch_house_toad_1",
            "witch_house_toad_2",
            "witchbane_church_entry",
            "witchbane_nuns_chant",
            "wizard_explosion_2",
            "wizard_tower_1",
            "wizard_tower_2",
            "wizard_tower_3",
            "wizard_tower_4",
            "wizard_tower_5",
            "wizard_tower_6",
            "wizard_tower_7",
            "wizard_tower_8",
            "wizard_tower_9",
            "wizard_tower_10",
            "wizard_tower_11",
            "wizard_tower_12",
            "wizards_tower_13",
            "wizards_tower_14",
            "wizards_tower_15",
            "wizards_tower_16",
            "wizards_tower_17",
            "wizards_tower_18",
            "wooden_gate",
            "wooden_gate_break",
            "xoltec_long_drum_beat",
            "xoltec_pyramid_drums",
            "xoltec_temple_flute",
            "xoltec_town_drums",
            "xoltec_town_flutes",
            "xoltec_town_long",
            "yo_way_yo",
            "zimba_drums_2",
            "zimba_village_dance",
            "evil_boogiemancackle"
    };

    static {
        for (String name : ALL_SOUNDS) {
            if (!REGISTERED.contains(name)) {
                register(name);
            }
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        REGISTERED.add(name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("warhost", name)));
    }

    private AWStructureSounds() {
    }
}
