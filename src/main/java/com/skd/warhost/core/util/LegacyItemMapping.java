package com.skd.warhost.core.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Flattens the 1.12 item id + metadata pairs used by the shipped JSON data into 1.21 item ids.
 * The table mirrors the vanilla 1.13 flattening for the ids that Ancient Warfare data actually
 * uses; unknown ids are returned unchanged so the registry can still report them.
 */
public final class LegacyItemMapping {
    private static final String[] DYE_COLORS = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };
    private static final String[] LOG_VARIANTS = {"oak", "spruce", "birch", "jungle"};
    private static final String[] LOG2_VARIANTS = {"acacia", "dark_oak"};
    private static final String[] STONE_VARIANTS = {
            "stone", "granite", "polished_granite", "diorite", "polished_diorite", "andesite", "polished_andesite"
    };
    private static final String[] DIRT_VARIANTS = {"dirt", "coarse_dirt", "podzol"};
    private static final String[] SAND_VARIANTS = {"sand", "red_sand"};
    private static final String[] SANDSTONE_VARIANTS = {"sandstone", "chiseled_sandstone", "cut_sandstone"};
    private static final String[] RED_SANDSTONE_VARIANTS = {
            "red_sandstone", "chiseled_red_sandstone", "cut_red_sandstone"
    };
    private static final String[] SAPLING_VARIANTS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
    private static final String[] FLOWER_VARIANTS = {
            "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip",
            "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy"
    };
    private static final String[] DOUBLE_PLANT_VARIANTS = {
            "sunflower", "lilac", "tall_grass", "large_fern", "rose_bush", "peony"
    };
    private static final String[] FISH_VARIANTS = {"cod", "salmon", "tropical_fish", "pufferfish"};
    private static final String[] COOKED_FISH_VARIANTS = {"cooked_cod", "cooked_salmon"};
    private static final String[] COAL_VARIANTS = {"coal", "charcoal"};
    private static final String[] COBBLESTONE_WALL_VARIANTS = {"cobblestone_wall", "mossy_cobblestone_wall"};
    // Banners use the 1.12 dye damage order, the reverse of the wool metadata order.
    private static final String[] BANNER_COLORS = {
            "black", "red", "green", "brown", "blue", "purple", "cyan", "light_gray",
            "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    };
    // 1.12 dye metadata is not the same order as the wool colours.
    private static final String[] DYE_ITEMS = {
            "ink_sac", "red_dye", "green_dye", "cocoa_beans", "lapis_lazuli", "purple_dye", "cyan_dye",
            "light_gray_dye", "gray_dye", "pink_dye", "lime_dye", "yellow_dye", "light_blue_dye",
            "magenta_dye", "orange_dye", "bone_meal"
    };

    private static final Map<String, Flattening> FLATTENING = new HashMap<>();
    private static final Map<String, String> RENAMES = new HashMap<>();

    static {
        FLATTENING.put("minecraft:log", new Flattening("minecraft:%s_log", LOG_VARIANTS, "oak"));
        FLATTENING.put("minecraft:log2", new Flattening("minecraft:%s_log", LOG2_VARIANTS, "acacia"));
        FLATTENING.put("minecraft:planks", new Flattening("minecraft:%s_planks", SAPLING_VARIANTS, "oak"));
        FLATTENING.put("minecraft:sapling", new Flattening("minecraft:%s_sapling", SAPLING_VARIANTS, "oak"));
        FLATTENING.put("minecraft:wool", new Flattening("minecraft:%s_wool", DYE_COLORS, "white"));
        FLATTENING.put("minecraft:carpet", new Flattening("minecraft:%s_carpet", DYE_COLORS, "white"));
        FLATTENING.put("minecraft:dye", new Flattening("minecraft:%s", DYE_ITEMS, "ink_sac"));
        FLATTENING.put("minecraft:stained_hardened_clay",
                new Flattening("minecraft:%s_terracotta", DYE_COLORS, "white"));
        FLATTENING.put("minecraft:bed", new Flattening("minecraft:%s_bed", DYE_COLORS, "red"));
        FLATTENING.put("minecraft:banner", new Flattening("minecraft:%s_banner", BANNER_COLORS, "white"));
        FLATTENING.put("minecraft:stone", new Flattening("minecraft:%s", STONE_VARIANTS, "stone"));
        FLATTENING.put("minecraft:dirt", new Flattening("minecraft:%s", DIRT_VARIANTS, "dirt"));
        FLATTENING.put("minecraft:sand", new Flattening("minecraft:%s", SAND_VARIANTS, "sand"));
        FLATTENING.put("minecraft:sandstone", new Flattening("minecraft:%s", SANDSTONE_VARIANTS, "sandstone"));
        FLATTENING.put("minecraft:red_sandstone",
                new Flattening("minecraft:%s", RED_SANDSTONE_VARIANTS, "red_sandstone"));
        FLATTENING.put("minecraft:red_flower", new Flattening("minecraft:%s", FLOWER_VARIANTS, "poppy"));
        FLATTENING.put("minecraft:yellow_flower", new Flattening("minecraft:dandelion", new String[0], "dandelion"));
        FLATTENING.put("minecraft:double_plant",
                new Flattening("minecraft:%s", DOUBLE_PLANT_VARIANTS, "sunflower"));
        FLATTENING.put("minecraft:fish", new Flattening("minecraft:%s", FISH_VARIANTS, "cod"));
        FLATTENING.put("minecraft:cooked_fish", new Flattening("minecraft:%s", COOKED_FISH_VARIANTS, "cooked_cod"));
        FLATTENING.put("minecraft:coal", new Flattening("minecraft:%s", COAL_VARIANTS, "coal"));
        FLATTENING.put("minecraft:cobblestone_wall",
                new Flattening("minecraft:%s", COBBLESTONE_WALL_VARIANTS, "cobblestone_wall"));

        RENAMES.put("minecraft:hardened_clay", "minecraft:terracotta");
        RENAMES.put("minecraft:noteblock", "minecraft:note_block");
        RENAMES.put("minecraft:golden_rail", "minecraft:powered_rail");
        RENAMES.put("minecraft:stonebrick", "minecraft:stone_bricks");
        RENAMES.put("minecraft:sign", "minecraft:oak_sign");
        RENAMES.put("minecraft:reeds", "minecraft:sugar_cane");
        RENAMES.put("minecraft:fence", "minecraft:oak_fence");
        RENAMES.put("minecraft:fence_gate", "minecraft:oak_fence_gate");
        RENAMES.put("minecraft:boat", "minecraft:oak_boat");
        RENAMES.put("minecraft:wooden_door", "minecraft:oak_door");
        RENAMES.put("minecraft:web", "minecraft:cobweb");
        RENAMES.put("minecraft:waterlily", "minecraft:lily_pad");
        RENAMES.put("minecraft:speckled_melon", "minecraft:glistering_melon_slice");
        RENAMES.put("minecraft:snow_layer", "minecraft:snow");
        RENAMES.put("minecraft:brick_block", "minecraft:bricks");
        RENAMES.put("minecraft:stone_stairs", "minecraft:cobblestone_stairs");
        RENAMES.put("minecraft:wooden_pressure_plate", "minecraft:oak_pressure_plate");
        RENAMES.put("minecraft:wooden_slab", "minecraft:oak_slab");
        RENAMES.put("minecraft:wooden_stairs", "minecraft:oak_stairs");
        RENAMES.put("minecraft:wooden_button", "minecraft:oak_button");
    }

    public static Result map(String id, int meta, @Nullable CompoundTag tag) {
        if ("minecraft:spawn_egg".equals(id)) {
            String entity = spawnEggEntity(tag);
            if (entity != null) {
                return new Result(entity, -1, stripEntityTag(tag));
            }
            return new Result(id, meta, tag);
        }

        Flattening flattening = FLATTENING.get(id);
        if (flattening != null) {
            return new Result(flattening.apply(meta), -1, tag);
        }

        String renamed = RENAMES.get(id);
        if (renamed != null) {
            return new Result(renamed, -1, tag);
        }

        String mappedId = mapNamespace(id);
        if (!mappedId.equals(id)) {
            // 1.12 metadata has no direct equivalent for the ported Ancient Warfare items.
            return new Result(mappedId, -1, tag);
        }
        return new Result(id, meta, tag);
    }

    public static String mapId(String id, int meta, @Nullable CompoundTag tag) {
        return map(id, meta, tag).id();
    }

    /** Restores the few 1.12 subtype metadata values that the port stores as components. */
    public static void applyComponents(ItemStack stack, String originalId, int originalMeta) {
        if (originalMeta < 0) {
            return;
        }
        if ("ancientwarfarenpc:bard_instrument".equals(originalId)) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Math.min(3, originalMeta)));
        } else if ("ancientwarfarevehicle:spawner".equals(originalId)) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(originalMeta * 5));
        }
    }

    private static String mapNamespace(String id) {
        int separator = id.indexOf(':');
        if (separator < 0) {
            return id;
        }
        String namespace = id.substring(0, separator);
        if (namespace.startsWith("ancientwarfare")) {
            String candidate = "warhost:" + id.substring(separator + 1);
            ResourceLocation location = ResourceLocation.tryParse(candidate);
            // Items that the port has not registered keep their old id so the caller can fall
            // back to air instead of throwing for a missing warhost entry.
            if (location != null && BuiltInRegistries.ITEM.containsKey(location)) {
                return candidate;
            }
        }
        return id;
    }

    @Nullable
    private static String spawnEggEntity(@Nullable CompoundTag tag) {
        if (tag == null || !tag.contains("EntityTag")) {
            return null;
        }
        CompoundTag entityTag = tag.getCompound("EntityTag");
        String entityId = entityTag.getString("id");
        if (entityId.isEmpty()) {
            return null;
        }
        int separator = entityId.indexOf(':');
        String path = separator < 0 ? entityId : entityId.substring(separator + 1);
        return path.isEmpty() ? null : "minecraft:" + path + "_spawn_egg";
    }

    @Nullable
    private static CompoundTag stripEntityTag(@Nullable CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        CompoundTag copy = tag.copy();
        copy.remove("EntityTag");
        return copy.isEmpty() ? null : copy;
    }

    private static final class Flattening {
        private final String template;
        private final String[] values;
        private final String fallback;

        private Flattening(String template, String[] values, String fallback) {
            this.template = template;
            this.values = values;
            this.fallback = fallback;
        }

        private String apply(int meta) {
            if (values.length == 0) {
                return template;
            }
            String value = meta >= 0 && meta < values.length ? values[meta] : fallback;
            return template.contains("%s") ? String.format(template, value) : template;
        }
    }

    public record Result(String id, int meta, CompoundTag tag) {
    }

    private LegacyItemMapping() {
    }
}
