package com.skd.warhost.gametest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.skd.warhost.structure.util.LegacyItemStacks;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dev-time, opt-in converter for the 1.12 Ancient Warfare loot tables used by templates. It only
 * runs as a GameTest when the WARHOST_GENERATE_LOOT=1 environment variable is set and writes the
 * 1.21 tables to build/generated_loot/ so they can be reviewed and copied into resources.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class LootTableGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-loot-generator");
    private static final String ENABLE_ENV = "WARHOST_GENERATE_LOOT";
    private static final String SOURCE_ROOT = "/assets/warhost/loot_tables/";
    private static final String MISSING_IDS = "build/missing_loot_ids.txt";
    private static final String OUTPUT_ROOT = "build/generated_loot/data/warhost/loot_table";
    private static final String ON_RANDOM_LOOT = "#minecraft:on_random_loot";

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void generateConvertedTables(GameTestHelper helper) {
        if (!"1".equals(System.getenv(ENABLE_ENV))) {
            helper.succeed();
            return;
        }
        try {
            run(helper.getLevel().registryAccess());
        } catch (Exception e) {
            LOGGER.error("Loot table generation failed", e);
            helper.fail("Loot table generation failed: " + e);
            return;
        }
        helper.succeed();
    }

    private static void run(HolderLookup.Provider registries) throws Exception {
        LegacyItemStacks.resetCounters();
        Map<String, JsonObject> sources = collectSources();
        if (sources.isEmpty()) {
            LOGGER.error("No 1.12 loot table sources were found; nothing generated");
            return;
        }
        DynamicOps<Tag> nbtOps = RegistryOps.create(NbtOps.INSTANCE, registries);
        DynamicOps<JsonElement> jsonOps = RegistryOps.create(JsonOps.INSTANCE, registries);
        Stats stats = new Stats();
        Path root = projectRoot().resolve(OUTPUT_ROOT);
        Files.createDirectories(root);
        var gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        for (Map.Entry<String, JsonObject> entry : sources.entrySet()) {
            String path = entry.getKey();
            JsonObject converted = convertTable(path, entry.getValue(), registries, nbtOps, jsonOps, stats);
            Path target = root.resolve(path + ".json");
            Files.createDirectories(target.getParent());
            Files.writeString(target, gson.toJson(converted) + System.lineSeparator(), StandardCharsets.UTF_8);
        }
        LOGGER.info("Loot table generation summary: output={}, tables={}, entries={}, droppedEntries={}, "
                        + "droppedPools={}, droppedByTable={}, droppedByNamespace={}, substitutedByNamespace={}, "
                        + "unconvertedConstructs={}",
                root.toAbsolutePath(), sources.size(), stats.entries, stats.droppedEntries, stats.droppedPools,
                stats.droppedByTable, stats.droppedByNamespace, LegacyItemStacks.getSubstitutedByNamespace(),
                stats.unconverted);
    }

    private static Map<String, JsonObject> collectSources() {
        Map<String, JsonObject> sources = new LinkedHashMap<>();
        Deque<String> queue = new ArrayDeque<>(initialPaths());
        while (!queue.isEmpty()) {
            String path = queue.removeFirst();
            if (sources.containsKey(path)) continue;
            JsonObject source = readSource(path);
            if (source == null) {
                LOGGER.warn("Missing 1.12 loot table source for {}", path);
                continue;
            }
            sources.put(path, source);
            for (String nested : nestedTables(source)) {
                if (nested.startsWith("ancientwarfare:") && !nested.contains("/compat/")) {
                    String nestedPath = nested.substring("ancientwarfare:".length());
                    if (!sources.containsKey(nestedPath)) queue.addLast(nestedPath);
                }
            }
        }
        return sources;
    }

    private static List<String> initialPaths() {
        List<String> paths = new ArrayList<>();
        Path file = projectRoot().resolve(MISSING_IDS);
        if (!Files.isRegularFile(file)) {
            LOGGER.error("Missing {}; cannot determine which tables to generate", file.toAbsolutePath());
            return paths;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String id = line.trim().split("\\s+")[0];
                if (!id.startsWith("ancientwarfare:")) continue;
                String path = id.substring("ancientwarfare:".length());
                if (path.startsWith("chests/compat/") || path.equals("chests/bap_village_farm_goose")) continue;
                paths.add(path);
            }
        } catch (Exception e) {
            LOGGER.error("Could not read {}", file.toAbsolutePath(), e);
        }
        return paths;
    }

    private static JsonObject readSource(String path) {
        String resource = SOURCE_ROOT + path + ".json";
        try (InputStream in = LootTableGenerator.class.getResourceAsStream(resource)) {
            if (in == null) return null;
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            LOGGER.warn("Could not parse 1.12 loot table {}", resource, e);
            return null;
        }
    }

    private static List<String> nestedTables(JsonObject source) {
        List<String> nested = new ArrayList<>();
        for (JsonElement poolElement : source.getAsJsonArray("pools")) {
            for (JsonElement entryElement : poolElement.getAsJsonObject().getAsJsonArray("entries")) {
                JsonObject entry = entryElement.getAsJsonObject();
                if ("loot_table".equals(entry.get("type").getAsString()) && entry.has("name")) {
                    nested.add(entry.get("name").getAsString());
                }
            }
        }
        return nested;
    }

    private static JsonObject convertTable(String path, JsonObject source, HolderLookup.Provider registries,
                                           DynamicOps<Tag> nbtOps, DynamicOps<JsonElement> jsonOps, Stats stats) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:chest");
        JsonArray pools = new JsonArray();
        for (JsonElement poolElement : source.getAsJsonArray("pools")) {
            JsonObject sourcePool = poolElement.getAsJsonObject();
            JsonArray entries = new JsonArray();
            for (JsonElement entryElement : sourcePool.getAsJsonArray("entries")) {
                JsonObject entry = convertEntry(path, entryElement.getAsJsonObject(), registries, nbtOps, jsonOps, stats);
                if (entry != null) entries.add(entry);
            }
            if (entries.isEmpty()) {
                stats.droppedPools++;
                continue;
            }
            JsonObject pool = new JsonObject();
            pool.add("rolls", numberProvider(sourcePool.get("rolls")));
            if (sourcePool.has("bonus_rolls")) {
                pool.add("bonus_rolls", numberProvider(sourcePool.get("bonus_rolls")));
            }
            if (sourcePool.has("name")) {
                pool.addProperty("name", sourcePool.get("name").getAsString());
            }
            pool.add("entries", entries);
            pools.add(pool);
        }
        table.add("pools", pools);
        return table;
    }

    private static JsonObject convertEntry(String path, JsonObject source, HolderLookup.Provider registries,
                                           DynamicOps<Tag> nbtOps, DynamicOps<JsonElement> jsonOps, Stats stats) {
        String type = source.get("type").getAsString();
        return switch (type) {
            case "item" -> convertItem(path, source, registries, nbtOps, jsonOps, stats);
            case "empty" -> simpleEntry("minecraft:empty", source, stats);
            case "loot_table" -> convertNestedEntry(source, stats);
            default -> {
                stats.unconverted.merge("entry:" + type, 1, Integer::sum);
                yield null;
            }
        };
    }

    private static JsonObject simpleEntry(String type, JsonObject source, Stats stats) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", type);
        copyWeight(source, entry);
        copyConditions(source, entry, stats);
        return entry;
    }

    private static JsonObject convertNestedEntry(JsonObject source, Stats stats) {
        ResourceLocation nested = ResourceLocation.tryParse(source.get("name").getAsString());
        if (nested == null) {
            stats.unconverted.merge("loot_table:unparseable", 1, Integer::sum);
            return null;
        }
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:loot_table");
        entry.addProperty("value", LootTableEquivalences.resolve(nested).toString());
        copyWeight(source, entry);
        copyConditions(source, entry, stats);
        return entry;
    }

    private static JsonObject convertItem(String path, JsonObject source, HolderLookup.Provider registries,
                                          DynamicOps<Tag> nbtOps, DynamicOps<JsonElement> jsonOps, Stats stats) {
        String name = source.get("name").getAsString();
        CompoundTag legacy = new CompoundTag();
        legacy.putString("id", name);
        legacy.putByte("Count", (byte) 1);
        int damage = -1;
        String nbt = chooseNbt(source);
        JsonArray functions = source.has("functions") ? source.getAsJsonArray("functions") : new JsonArray();
        for (JsonElement functionElement : functions) {
            JsonObject function = functionElement.getAsJsonObject();
            if ("set_data".equals(function.get("function").getAsString()) && function.has("data")) {
                damage = function.get("data").getAsInt();
            }
        }
        if (damage >= 0) legacy.putShort("Damage", (short) damage);
        if (nbt != null) {
            try {
                legacy.put("tag", TagParser.parseTag(nbt));
            } catch (Exception e) {
                stats.unconverted.merge("set_nbt:unparseable", 1, Integer::sum);
            }
        }
        var upgraded = LegacyItemStacks.upgradeStack(legacy, registries);
        if (upgraded.isEmpty()) {
            stats.droppedEntries++;
            stats.droppedByNamespace.merge(namespaceOf(name), 1, Integer::sum);
            stats.droppedByTable.merge(path, 1, Integer::sum);
            return null;
        }
        ResourceLocation itemId = ResourceLocation.tryParse(upgraded.get().getString("id"));
        if (itemId == null) {
            stats.droppedEntries++;
            stats.droppedByTable.merge(path, 1, Integer::sum);
            return null;
        }
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", itemId.toString());
        copyWeight(source, entry);
        JsonArray outFunctions = new JsonArray();
        JsonElement components = components(upgraded.get(), nbtOps, jsonOps, stats);
        if (components != null) {
            JsonObject setComponents = new JsonObject();
            setComponents.addProperty("function", "minecraft:set_components");
            setComponents.add("components", components);
            outFunctions.add(setComponents);
        }
        for (JsonElement functionElement : functions) {
            JsonObject converted = convertFunction(path, functionElement.getAsJsonObject(), registries, stats);
            if (converted != null) outFunctions.add(converted);
        }
        if (!outFunctions.isEmpty()) entry.add("functions", outFunctions);
        copyConditions(source, entry, stats);
        stats.entries++;
        return entry;
    }

    private static JsonElement components(CompoundTag upgraded, DynamicOps<Tag> nbtOps, DynamicOps<JsonElement> jsonOps,
                                          Stats stats) {
        var parsed = ItemStack.CODEC.parse(nbtOps, upgraded).result();
        if (parsed.isEmpty()) return null;
        DataComponentPatch patch = parsed.get().getComponentsPatch();
        if (patch.isEmpty()) return null;
        var encoded = DataComponentPatch.CODEC.encodeStart(jsonOps, patch).result();
        if (encoded.isEmpty()) {
            stats.unconverted.merge("components:encode", 1, Integer::sum);
            return null;
        }
        return encoded.get();
    }

    private static String chooseNbt(JsonObject source) {
        if (!source.has("functions")) return null;
        String fallback = null;
        for (JsonElement element : source.getAsJsonArray("functions")) {
            JsonObject function = element.getAsJsonObject();
            if (!"set_nbt".equals(function.get("function").getAsString()) || !function.has("tag")) continue;
            String tag = function.get("tag").getAsString();
            if (!function.has("conditions")) return tag;
            if (fallback == null) fallback = tag;
        }
        return fallback;
    }

    private static JsonObject convertFunction(String path, JsonObject source, HolderLookup.Provider registries, Stats stats) {
        String function = source.get("function").getAsString();
        JsonObject out = new JsonObject();
        switch (function) {
            case "set_count" -> {
                out.addProperty("function", "minecraft:set_count");
                out.add("count", numberProvider(source.get("count")));
            }
            case "set_damage" -> {
                out.addProperty("function", "minecraft:set_damage");
                out.add("damage", numberProvider(source.get("damage")));
            }
            case "enchant_with_levels" -> {
                out.addProperty("function", "minecraft:enchant_with_levels");
                out.add("levels", numberProvider(source.get("levels")));
                out.addProperty("options", ON_RANDOM_LOOT);
            }
            case "enchant_randomly" -> {
                JsonArray options = new JsonArray();
                if (source.has("enchantments")) {
                    for (JsonElement element : source.getAsJsonArray("enchantments")) {
                        ResourceLocation enchantment = enchantmentId(element.getAsString(), registries);
                        if (enchantment != null) options.add(enchantment.toString());
                        else stats.unconverted.merge("enchant_randomly:" + element.getAsString(), 1, Integer::sum);
                    }
                }
                out.addProperty("function", "minecraft:enchant_randomly");
                if (!options.isEmpty()) out.add("options", options);
            }
            case "looting_enchant" -> {
                out.addProperty("function", "minecraft:enchanted_count_increase");
                out.addProperty("enchantment", "minecraft:looting");
                out.add("count", numberProvider(source.get("count")));
            }
            case "set_attributes" -> {
                out.addProperty("function", "minecraft:set_attributes");
                out.add("modifiers", attributeModifiers(path, source, stats));
            }
            case "set_nbt", "set_data" -> {
                return null;
            }
            default -> {
                stats.unconverted.merge("function:" + function, 1, Integer::sum);
                return null;
            }
        }
        copyConditions(source, out, stats);
        return out;
    }

    private static JsonArray attributeModifiers(String path, JsonObject source, Stats stats) {
        JsonArray modifiers = new JsonArray();
        JsonArray sourceModifiers = source.has("modifiers") ? source.getAsJsonArray("modifiers") : new JsonArray();
        for (int i = 0; i < sourceModifiers.size(); i++) {
            JsonObject modifier = sourceModifiers.get(i).getAsJsonObject();
            JsonObject out = new JsonObject();
            out.addProperty("id", "warhost:loot/" + path.replace('/', '_') + "_" + i);
            out.addProperty("attribute", attributeId(modifier.get("attribute").getAsString()));
            out.addProperty("operation", operation(modifier.get("operation").getAsString()));
            out.add("amount", numberProvider(modifier.get("amount")));
            if (modifier.has("slot")) out.addProperty("slot", modifier.get("slot").getAsString());
            modifiers.add(out);
        }
        return modifiers;
    }

    private static String attributeId(String attribute) {
        if (attribute.contains(":")) return attribute;
        return "minecraft:" + snakeCase(attribute);
    }

    private static String snakeCase(String value) {
        StringBuilder result = new StringBuilder();
        for (char character : value.toCharArray()) {
            if (Character.isUpperCase(character)) {
                result.append('_').append(Character.toLowerCase(character));
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }

    private static String operation(String operation) {
        return switch (operation) {
            case "multiply_base" -> "add_multiplied_base";
            case "multiply_total" -> "add_multiplied_total";
            default -> "add_value";
        };
    }

    private static ResourceLocation enchantmentId(String raw, HolderLookup.Provider registries) {
        ResourceLocation id = ResourceLocation.tryParse(raw.contains(":") ? raw : "minecraft:" + raw);
        if (id == null) return null;
        return registries.lookupOrThrow(Registries.ENCHANTMENT)
                .get(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, id)).isPresent() ? id : null;
    }

    private static void copyWeight(JsonObject source, JsonObject target) {
        if (source.has("weight")) target.add("weight", source.get("weight").deepCopy());
    }

    private static void copyConditions(JsonObject source, JsonObject target, Stats stats) {
        if (!source.has("conditions")) return;
        JsonArray converted = new JsonArray();
        for (JsonElement element : source.getAsJsonArray("conditions")) {
            JsonObject condition = element.getAsJsonObject();
            String type = condition.has("condition") ? condition.get("condition").getAsString() : "unknown";
            if ("random_chance".equals(type)) {
                JsonObject out = new JsonObject();
                out.addProperty("condition", "minecraft:random_chance");
                out.add("chance", numberProvider(condition.get("chance")));
                converted.add(out);
            } else {
                stats.unconverted.merge("condition:" + type, 1, Integer::sum);
            }
        }
        if (!converted.isEmpty()) target.add("conditions", converted);
    }

    private static JsonElement numberProvider(JsonElement source) {
        if (source == null) return new com.google.gson.JsonPrimitive(1);
        if (source.isJsonPrimitive()) return source.deepCopy();
        JsonObject object = source.getAsJsonObject();
        JsonObject provider = new JsonObject();
        provider.addProperty("type", "minecraft:uniform");
        provider.add("min", object.get("min").deepCopy());
        provider.add("max", object.get("max").deepCopy());
        return provider;
    }

    private static String namespaceOf(String id) {
        int separator = id.indexOf(':');
        return separator < 0 ? "minecraft" : id.substring(0, separator);
    }

    private static Path projectRoot() {
        Path directory = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        for (int depth = 0; depth < 4 && directory != null; depth++) {
            if (Files.isRegularFile(directory.resolve(MISSING_IDS))) {
                return directory;
            }
            directory = directory.getParent();
        }
        return Path.of(System.getProperty("user.dir")).toAbsolutePath();
    }

    private static final class Stats {
        private int entries;
        private int droppedEntries;
        private int droppedPools;
        private final Map<String, Integer> droppedByTable = new TreeMap<>();
        private final Map<String, Integer> droppedByNamespace = new TreeMap<>();
        private final Map<String, Integer> unconverted = new TreeMap<>();
    }

    private LootTableGenerator() {
    }
}
