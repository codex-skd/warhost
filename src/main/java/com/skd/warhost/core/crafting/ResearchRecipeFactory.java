package com.skd.warhost.core.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.util.LegacyItemMapping;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Parses the 1.12 research recipe JSON format (pattern/key, ingredients list, ore dictionary and
 * item-count ingredient types) into the single 1.21 {@link ResearchRecipe} model.
 */
public class ResearchRecipeFactory {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Map<String, String> ORE_ITEMS = new HashMap<>();
    private static final Map<String, ResourceLocation> ORE_TAGS = new HashMap<>();
    private static final Map<String, Integer> ORE_COMPONENT_SUBTYPES = new HashMap<>();
    private static final Map<String, String> LEGACY_IDS = new HashMap<>();

    static {
        ORE_ITEMS.put("OBSIDIAN", "minecraft:obsidian");
        ORE_ITEMS.put("ENDERPEARL", "minecraft:ender_pearl");
        ORE_ITEMS.put("ENDEREYE", "minecraft:ender_eye");
        ORE_ITEMS.put("STRING", "minecraft:string");
        ORE_ITEMS.put("PAPER", "minecraft:paper");
        ORE_ITEMS.put("STICK", "minecraft:stick");
        ORE_ITEMS.put("STICKWOOD", "minecraft:stick");
        ORE_ITEMS.put("INGOTIRON", "minecraft:iron_ingot");
        ORE_ITEMS.put("INGOTSTEEL", "warhost:steel_ingot");
        ORE_ITEMS.put("INGOTGOLD", "minecraft:gold_ingot");
        ORE_ITEMS.put("INGOTCOPPER", "minecraft:copper_ingot");
        ORE_ITEMS.put("GEMDIAMOND", "minecraft:diamond");
        ORE_ITEMS.put("GEMEMERALD", "minecraft:emerald");
        ORE_ITEMS.put("DUSTREDSTONE", "minecraft:redstone");
        ORE_ITEMS.put("DUSTGLOWSTONE", "minecraft:glowstone_dust");
        ORE_ITEMS.put("SLIMEBALL", "minecraft:slime_ball");
        ORE_ITEMS.put("LEATHER", "minecraft:leather");
        ORE_ITEMS.put("CLAY", "minecraft:clay_ball");
        ORE_ITEMS.put("GLASS", "minecraft:glass");
        ORE_ITEMS.put("COAL", "minecraft:coal");
        ORE_ITEMS.put("NETHERSTAR", "minecraft:nether_star");
        ORE_ITEMS.put("BLAZEROD", "minecraft:blaze_rod");
        ORE_ITEMS.put("GUNPOWDER", "minecraft:gunpowder");
        ORE_ITEMS.put("FLINT", "minecraft:flint");
        ORE_ITEMS.put("FEATHER", "minecraft:feather");
        ORE_ITEMS.put("SUGARCANE", "minecraft:sugar_cane");
        ORE_ITEMS.put("WHEAT", "minecraft:wheat");
        ORE_ITEMS.put("EGG", "minecraft:egg");
        ORE_ITEMS.put("BONEMEAL", "minecraft:bone_meal");
        ORE_ITEMS.put("PLANKWOOD", "minecraft:oak_planks");
        ORE_ITEMS.put("LOGWOOD", "minecraft:oak_log");
        ORE_ITEMS.put("WOOL", "minecraft:white_wool");
        ORE_ITEMS.put("SAND", "minecraft:sand");
        ORE_ITEMS.put("GRAVEL", "minecraft:gravel");
        ORE_ITEMS.put("DIRT", "minecraft:dirt");
        ORE_ITEMS.put("STONE", "minecraft:stone");
        ORE_ITEMS.put("COBBLESTONE", "minecraft:cobblestone");
        ORE_ITEMS.put("IRONBLOCK", "minecraft:iron_block");
        ORE_ITEMS.put("GOLDBLOCK", "minecraft:gold_block");
        ORE_ITEMS.put("FOODBUNDLE", "warhost:food_bundle");
        ORE_ITEMS.put("CHEST", "minecraft:chest");
        ORE_ITEMS.put("WORKBENCH", "minecraft:crafting_table");
        ORE_ITEMS.put("PANEGLASS", "minecraft:glass_pane");
        ORE_ITEMS.put("FENCEWOOD", "minecraft:oak_fence");
        ORE_ITEMS.put("DYERED", "minecraft:red_dye");
        ORE_ITEMS.put("DYELIGHTGRAY", "minecraft:light_gray_dye");
        ORE_ITEMS.put("DYEGREEN", "minecraft:green_dye");
        ORE_ITEMS.put("DYEBLACK", "minecraft:black_dye");
        ORE_ITEMS.put("DYEGRAY", "minecraft:gray_dye");
        ORE_ITEMS.put("DYEBLUE", "minecraft:lapis_lazuli");
        ORE_ITEMS.put("CROPWHEAT", "minecraft:wheat");
        ORE_ITEMS.put("NETHERRACK", "minecraft:netherrack");
        ORE_ITEMS.put("TORCH", "minecraft:torch");

        ORE_TAGS.put("LOGWOOD", ResourceLocation.fromNamespaceAndPath("minecraft", "logs"));
        ORE_TAGS.put("PLANKWOOD", ResourceLocation.fromNamespaceAndPath("minecraft", "planks"));
        ORE_TAGS.put("FENCEWOOD", ResourceLocation.fromNamespaceAndPath("minecraft", "fences"));

        ORE_COMPONENT_SUBTYPES.put("GEARWOOD", 0);
        ORE_COMPONENT_SUBTYPES.put("GEARIRON", 1);
        ORE_COMPONENT_SUBTYPES.put("GEARSTEEL", 2);
        ORE_COMPONENT_SUBTYPES.put("BEARINGWOOD", 3);
        ORE_COMPONENT_SUBTYPES.put("BEARINGIRON", 4);
        ORE_COMPONENT_SUBTYPES.put("BEARINGSTEEL", 5);
        ORE_COMPONENT_SUBTYPES.put("SHAFTWOOD", 6);
        ORE_COMPONENT_SUBTYPES.put("SHAFTIRON", 7);
        ORE_COMPONENT_SUBTYPES.put("SHAFTSTEEL", 8);

        LEGACY_IDS.put("minecraft:stonebrick", "minecraft:stone_bricks");
        LEGACY_IDS.put("minecraft:planks", "minecraft:oak_planks");
        LEGACY_IDS.put("minecraft:log", "minecraft:oak_log");
        LEGACY_IDS.put("minecraft:log2", "minecraft:oak_log");
        LEGACY_IDS.put("minecraft:wool", "minecraft:white_wool");
        LEGACY_IDS.put("minecraft:carpet", "minecraft:white_carpet");
        LEGACY_IDS.put("minecraft:stained_hardened_clay", "minecraft:white_terracotta");
        LEGACY_IDS.put("minecraft:hardened_clay", "minecraft:terracotta");
        LEGACY_IDS.put("minecraft:snow_layer", "minecraft:snow");
        LEGACY_IDS.put("minecraft:waterlily", "minecraft:lily_pad");
        LEGACY_IDS.put("minecraft:reeds", "minecraft:sugar_cane");
        LEGACY_IDS.put("minecraft:web", "minecraft:cobweb");
        LEGACY_IDS.put("minecraft:brick_block", "minecraft:bricks");
        LEGACY_IDS.put("minecraft:netherbrick", "minecraft:nether_bricks");
        LEGACY_IDS.put("minecraft:wooden_pressure_plate", "minecraft:oak_pressure_plate");
        LEGACY_IDS.put("minecraft:wooden_slab", "minecraft:oak_slab");
        LEGACY_IDS.put("minecraft:wooden_stairs", "minecraft:oak_stairs");
        LEGACY_IDS.put("minecraft:wooden_door", "minecraft:oak_door");
        LEGACY_IDS.put("minecraft:wooden_button", "minecraft:oak_button");
    }

    private final Map<String, IIngredientCount> constants = new HashMap<>();

    /** Loads the "_constants.json" table: named ingredients referenced as "#NAME" by recipes. */
    public void loadConstants(JsonArray constantsJson) {
        for (JsonElement element : constantsJson) {
            JsonObject constant = GsonHelper.convertToJsonObject(element, "constant");
            String name = GsonHelper.getAsString(constant, "name");
            IIngredientCount ingredient = parseIngredient(GsonHelper.getAsJsonObject(constant, "ingredient"), constants);
            if (ingredient != null) {
                constants.put(name, ingredient);
            }
        }
    }

    public ResearchRecipe parse(ResourceLocation id, JsonObject json) {
        String type = GsonHelper.getAsString(json, "type", "");
        if (type.endsWith("shapeless_research_recipe")) {
            return parseShapeless(json);
        }
        if (type.endsWith("research_recipe")) {
            return parseShaped(json);
        }
        return null;
    }

    public ResearchRecipe parseShapeless(JsonObject json) {
        String research = GsonHelper.getAsString(json, "research", "");
        JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
        List<Ingredient> ingredients = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (JsonElement element : array) {
            IIngredientCount ingredient = parseIngredient(element, constants);
            if (ingredient == null) {
                return null;
            }
            ingredients.add(ingredient.getIngredient());
            counts.add(ingredient.getCount());
        }
        ItemStack result = parseResult(json);
        if (result.isEmpty()) {
            return null;
        }
        return new ShapelessResearchRecipe(research, ingredients, counts, result);
    }

    public ResearchRecipe parseShaped(JsonObject json) {
        String research = GsonHelper.getAsString(json, "research", "");
        JsonArray pattern = GsonHelper.getAsJsonArray(json, "pattern");
        JsonObject key = GsonHelper.getAsJsonObject(json, "key");
        int width = 0;
        for (JsonElement row : pattern) {
            width = Math.max(width, row.getAsString().length());
        }
        int height = pattern.size();
        List<Ingredient> ingredients = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            String row = pattern.get(y).getAsString();
            for (int x = 0; x < width; x++) {
                char symbol = x < row.length() ? row.charAt(x) : ' ';
                if (symbol == ' ') {
                    ingredients.add(Ingredient.EMPTY);
                    counts.add(1);
                    continue;
                }
                JsonElement value = key.get(String.valueOf(symbol));
                IIngredientCount ingredient = value == null ? null : parseIngredient(value, constants);
                if (ingredient == null) {
                    return null;
                }
                ingredients.add(ingredient.getIngredient());
                counts.add(ingredient.getCount());
            }
        }
        ItemStack result = parseResult(json);
        if (result.isEmpty()) {
            return null;
        }
        return new ShapedResearchRecipe(research, result, ingredients, counts, width, height);
    }

    private ItemStack parseResult(JsonObject json) {
        JsonObject result = GsonHelper.getAsJsonObject(json, "result");
        String id = GsonHelper.getAsString(result, "item", GsonHelper.getAsString(result, "id", ""));
        int count = GsonHelper.getAsInt(result, "count", 1);
        Item item = resolveItem(id);
        if (item == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(item, Math.max(1, count));
        if (GsonHelper.isValidNode(result, "nbt")) {
            try {
                CompoundTag tag = TagParser.parseTag(GsonHelper.getAsString(result, "nbt"));
                CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
            } catch (Exception e) {
                LOG.error("Error reading research recipe result nbt {}", result.get("nbt"));
            }
        }
        LegacyItemMapping.applyComponents(stack, id, -1);
        return stack;
    }

    public static IIngredientCount parseIngredient(JsonElement element) {
        return parseIngredient(element, null);
    }

    private static IIngredientCount parseIngredient(JsonElement element, Map<String, IIngredientCount> constants) {
        if (element.isJsonPrimitive()) {
            return parseId(element.getAsString(), 1, constants);
        }
        JsonObject json = element.getAsJsonObject();
        int count = GsonHelper.getAsInt(json, "count", 1);
        String type = GsonHelper.getAsString(json, "type", "");
        if (type.endsWith("ore_dict_count")) {
            String ore = GsonHelper.getAsString(json, "ore");
            IIngredientCount ingredient = oreIngredient(ore, count);
            return ingredient == null ? null : ingredient;
        }
        String itemId = GsonHelper.getAsString(json, "item", "");
        if (itemId.isEmpty()) {
            if (json.has("ore")) {
                return oreIngredient(GsonHelper.getAsString(json, "ore"), count);
            }
            String tag = GsonHelper.getAsString(json, "tag", "");
            if (!tag.isEmpty()) {
                return tagIngredient(tag, count);
            }
            return null;
        }
        if (type.endsWith("item_nbt_relaxed")) {
            Item item = resolveItem(itemId);
            return item == null ? null : new IngredientNBTRelaxed(new ItemStack(item, count));
        }
        IIngredientCount ingredient = parseId(itemId, count, constants);
        if (ingredient != null && type.endsWith("item_count")) {
            return new IngredientCount(ingredient.getIngredient(), count);
        }
        return ingredient;
    }

    private static IIngredientCount parseId(String id, int count, Map<String, IIngredientCount> constants) {
        if (id.startsWith("#")) {
            String constantName = id.substring(1);
            if (constants != null) {
                IIngredientCount constant = constants.get(constantName);
                if (constant != null) {
                    return new IngredientCount(constant.getIngredient(), count);
                }
            }
            return oreIngredient(constantName, count);
        }
        Item item = resolveItem(id);
        return item == null ? null : new IngredientCount(Ingredient.of(item), count);
    }

    private static IIngredientCount oreIngredient(String ore, int count) {
        String key = ore.toUpperCase(Locale.ROOT);
        Integer subtype = ORE_COMPONENT_SUBTYPES.get(key);
        if (subtype != null) {
            IIngredientCount component = componentIngredient(subtype, count);
            if (component != null) {
                return component;
            }
        }
        String direct = ORE_ITEMS.get(key);
        Item item = direct == null ? null : resolveItem(direct);
        ResourceLocation tagLocation = ORE_TAGS.get(key);
        TagKey<Item> tag = tagLocation != null
                ? TagKey.create(Registries.ITEM, tagLocation)
                : IngredientOreCount.oreTag(ore);
        List<Ingredient.Value> values = new ArrayList<>();
        if (item != null) {
            values.add(new Ingredient.ItemValue(new ItemStack(item)));
        }
        values.add(new Ingredient.TagValue(tag));
        Ingredient ingredient = Ingredient.fromValues(values.stream());
        return new IngredientCount(ingredient, count);
    }

    private static IIngredientCount componentIngredient(int subtype, int count) {
        Item item = resolveItem("warhost:component");
        if (item == null) {
            return null;
        }
        ItemStack stack = new ItemStack(item);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("subtype", subtype));
        return new IngredientCount(Ingredient.of(stack), count);
    }

    private static IIngredientCount tagIngredient(String tag, int count) {
        ResourceLocation location = ResourceLocation.tryParse(tag.contains(":") ? tag : "c:" + tag);
        if (location == null) {
            return null;
        }
        Ingredient ingredient = Ingredient.of(TagKey.create(Registries.ITEM, location));
        return new IngredientCount(ingredient, count);
    }

    public static Item resolveItem(String id) {
        String mapped = mapId(id);
        if (mapped == null) {
            return null;
        }
        ResourceLocation location = ResourceLocation.tryParse(mapped);
        if (location == null) {
            return null;
        }
        Optional<Item> item = BuiltInRegistries.ITEM.getOptional(location);
        return item.orElse(null);
    }

    private static String mapId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String mapped = LEGACY_IDS.getOrDefault(id, id);
        if (!mapped.contains(":")) {
            mapped = "minecraft:" + mapped;
        }
        return LegacyItemMapping.mapId(mapped, -1, null);
    }

    public static void validate(JsonObject json) {
        if (!json.has("result")) {
            throw new JsonParseException("Research recipe is missing a result");
        }
    }
}
