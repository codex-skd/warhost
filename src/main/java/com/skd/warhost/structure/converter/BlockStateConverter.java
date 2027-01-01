package com.skd.warhost.structure.converter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.block.ChairVariant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BlockStateConverter {
    /**
     * Why a conversion had to fall back to air. Kept separate so that mods which are not ported yet
     * remain visible in the logs instead of silently blending into unknown ids.
     */
    public enum AirFallback {
        UNKNOWN,
        FOREIGN,
        PORT_PENDING
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String EQUIVALENCES_RESOURCE = "/data/warhost/block_equivalences_1_12.json";
    private static final Pattern RULE_BLOCK_NAME = Pattern.compile("blockName\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern RULE_PROPERTIES = Pattern.compile("properties\\s*:\\s*\\{([^}]*)\\}");
    private static final Pattern PROPERTY_ENTRY = Pattern.compile("([A-Za-z0-9_]+)\\s*:\\s*\"?([A-Za-z0-9_.-]+)\"?");
    private static final Pattern RULE_BED_COLOR = Pattern.compile("bedColor\\s*:\\s*(-?\\d+)");
    private static final String[] DYE_COLORS = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
            "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };
    private static final String[] MUSHROOM_FACES = {"up", "down", "north", "south", "east", "west"};

    private static final Map<String, String> LEGACY_SUBSTITUTIONS = new HashMap<>();
    private static final String[] LEGACY_AIR_PATTERNS = {"wizardry:*", "zawa:*"};
    // Pam's HarvestCraft crops share the vanilla wheat stages but 1.12 crops stop at age 3.
    private static final Set<String> HARVESTCRAFT_CROPS = Set.of(
            "harvestcraft:pamcorncrop", "harvestcraft:pambeancrop", "harvestcraft:pamlettucecrop",
            "harvestcraft:pambarleycrop", "harvestcraft:pamcabbagecrop", "harvestcraft:pamoatscrop",
            "harvestcraft:pamonioncrop", "harvestcraft:pampeascrop", "harvestcraft:pamryecrop");

    private static final Map<AirFallback, Map<String, AtomicLong>> AIR_FALLBACKS = new EnumMap<>(AirFallback.class);
    private static final Map<AirFallback, Map<String, AtomicLong>> AIR_FALLBACK_BLOCKS = new EnumMap<>(AirFallback.class);

    private static volatile Equivalences equivalences;
    private static volatile boolean equivalencesLoaded;

    static {
        // Dungeon Tactics item ids that were placed as blocks in 1.12 still need a vanilla stand-in.
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_knife", "minecraft:iron_sword");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_cutlass", "minecraft:iron_sword");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_glaive", "minecraft:iron_sword");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_battleaxe", "minecraft:iron_axe");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_hammer", "minecraft:iron_axe");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:iron_shield", "minecraft:shield");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:stone_shield", "minecraft:shield");
        LEGACY_SUBSTITUTIONS.put("dungeontactics:fire_starter", "minecraft:flint_and_steel");
        for (AirFallback reason : AirFallback.values()) {
            AIR_FALLBACKS.put(reason, new ConcurrentHashMap<>());
            AIR_FALLBACK_BLOCKS.put(reason, new ConcurrentHashMap<>());
        }
    }

    public static BlockState convert(String blockName, int meta) {
        return convert(blockName, (Map<String, String>) null);
    }

    public static BlockState convert(String blockName, Map<String, String> properties) {
        return convertInternal(blockName, properties, -1);
    }

    public static BlockState convertFromRuleData(String ruleData) {
        if (ruleData == null) return Blocks.AIR.defaultBlockState();
        String blockName = "";
        Matcher nameMatcher = RULE_BLOCK_NAME.matcher(ruleData);
        if (nameMatcher.find()) blockName = nameMatcher.group(1);

        Map<String, String> properties = new HashMap<>();
        Matcher propertiesMatcher = RULE_PROPERTIES.matcher(ruleData);
        if (propertiesMatcher.find()) {
            Matcher propertyMatcher = PROPERTY_ENTRY.matcher(propertiesMatcher.group(1));
            while (propertyMatcher.find()) {
                properties.put(propertyMatcher.group(1), propertyMatcher.group(2));
            }
        }

        int bedColor = -1;
        Matcher bedMatcher = RULE_BED_COLOR.matcher(ruleData);
        if (bedMatcher.find()) {
            try {
                bedColor = Integer.parseInt(bedMatcher.group(1));
            } catch (NumberFormatException ignored) {
                bedColor = -1;
            }
        }
        return convertInternal(blockName, properties, bedColor);
    }

    private static BlockState convertInternal(String blockName, Map<String, String> properties, int bedColor) {
        Equivalences eq = equivalences();
        Map<String, String> props = properties == null ? new HashMap<>() : new HashMap<>(properties);
        String name = blockName == null ? "" : blockName.trim();

        // The Ancient Warfare chair is now a Warhost-owned two-block chair. Handle it before the
        // foreign namespace lookup, otherwise ancientwarfarestructure:* would fall to port_pending.
        boolean ownChair = "ancientwarfarestructure:chair".equals(name);
        if (ownChair) {
            name = "warhost:chair";
            // visible=true is the seat (LOWER); visible=false is the backrest (UPPER).
            props.put("half", "false".equals(props.remove("visible")) ? "upper" : "lower");
            if (!isHorizontalFacing(props.get("facing"))) props.put("facing", "north");
            if (ChairVariant.byName(props.get("variant")) == null) props.put("variant", "oak");
        }
        name = applyHarvestcraftCropFixes(name, props);
        String namespace = namespaceOf(name);

        // Comforts is optional: keep its hammocks/sleeping bags by id when the mod is installed and
        // fall through to the regular foreign fallback (air) when it is not. 1.12 silver became
        // light_gray in 1.13+.
        boolean comfortsMapped = false;
        String comfortsTarget = comfortsBedTarget(name);
        if (comfortsTarget != null && isRegisteredBlock(comfortsTarget)) {
            name = comfortsTarget;
            namespace = "comforts";
            comfortsMapped = true;
        }

        boolean resolvedToOwn = false;
        boolean foreignSubstitute = false;
        if (eq != null && !"minecraft".equals(namespace) && !ownChair && !comfortsMapped
                && !eq.isKeptPortPending(name)) {
            String mapped = eq.mapToOwnNamespace(name);
            if (mapped != null && isRegisteredBlock(mapped)) {
                name = mapped;
                namespace = "warhost";
                resolvedToOwn = true;
            }
        }

        // Foreign ids are resolved before the registry lookup: substitute, port_pending or air.
        if (!"minecraft".equals(namespace) && !ownChair && !resolvedToOwn && !comfortsMapped) {
            String substituted = eq != null ? eq.findSubstitute(name) : null;
            if (substituted == null) substituted = LEGACY_SUBSTITUTIONS.get(name);
            if (substituted != null) {
                name = substituted;
                foreignSubstitute = true;
            } else if (eq != null && eq.isPortPending(name)) {
                recordAirFallback(AirFallback.PORT_PENDING, namespace, name);
                return Blocks.AIR.defaultBlockState();
            } else if ((eq != null && eq.isForeignAir(name)) || matchesAny(name, LEGACY_AIR_PATTERNS)) {
                recordAirFallback(AirFallback.FOREIGN, namespace, name);
                return Blocks.AIR.defaultBlockState();
            } else {
                // Unlisted foreign ids are not portable; remove them instead of guessing a block.
                recordAirFallback(AirFallback.FOREIGN, namespace, name);
                return Blocks.AIR.defaultBlockState();
            }
        } else {
            String substituted = LEGACY_SUBSTITUTIONS.get(name);
            if (substituted != null) name = substituted;
        }

        name = applyLegacyStateFixes(name, props);

        if (eq != null) {
            String renamed = eq.rename.get(name);
            if (renamed != null) name = renamed;
        }

        if (bedColor >= 0) {
            name = bedName(bedColor);
        } else if (isMushroomBlock(name)) {
            name = applyMushroomBlock(name, props);
        }

        if (eq != null) {
            name = applyVariantRule(eq, name, props);
        }

        ResourceLocation rl = ResourceLocation.tryParse(name);
        if (rl == null) {
            recordAirFallback(AirFallback.UNKNOWN, namespace, name);
            return Blocks.AIR.defaultBlockState();
        }
        Block block = BuiltInRegistries.BLOCK.get(rl);
        if (block == Blocks.AIR && !"minecraft:air".equals(name)) {
            // A foreign id whose substitute target is not installed is still a foreign fallback.
            recordAirFallback(foreignSubstitute ? AirFallback.FOREIGN : AirFallback.UNKNOWN,
                    rl.getNamespace(), name);
            return Blocks.AIR.defaultBlockState();
        }

        BlockState state = applyProperties(block.defaultBlockState(), props);
        if (rl.getPath().endsWith("_leaves")) {
            // Converted leaves must not decay away inside a freshly built structure.
            state = forceProperty(state, "persistent", "true");
        }
        return state;
    }

    /**
     * Applies as many 1.12 properties as the 1.21 target actually understands. Unknown names and
     * invalid values are ignored individually so one stale property cannot discard the whole state.
     */
    private static BlockState applyProperties(BlockState state, Map<String, String> properties) {
        BlockState result = state;
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            Property<?> property = findProperty(result, entry.getKey());
            // 1.12 slabs store top/bottom in "half", 1.21 uses "type". A rule that already set
            // "type" (e.g. double slabs) must not be overridden by the stale "half" key.
            if (property == null && "half".equals(entry.getKey()) && !properties.containsKey("type")) {
                property = findProperty(result, "type");
            }
            if (property == null) continue;
            BlockState applied = applyProperty(result, property, entry.getValue());
            if (applied != null) result = applied;
        }
        return result;
    }

    private static String applyVariantRule(Equivalences eq, String name, Map<String, String> props) {
        ByRule rule = eq.by.get(name);
        if (rule == null) rule = eq.byMap.get(name);
        if (rule == null) return name;

        String value = props.get(rule.property);
        if (value == null) return name;

        // Quartz pillars are encoded as a separate axis value in 1.12, not as a block variant.
        if (rule.axisMap != null && rule.axisTarget != null) {
            String axis = rule.axisMap.get(value);
            if (axis != null) {
                props.remove(rule.property);
                props.remove("axis");
                props.put("axis", axis);
                return rule.axisTarget;
            }
        }

        String mappedValue = rule.colorMap ? eq.colorMap.getOrDefault(value, value) : value;
        String target;
        if (rule.map != null) {
            target = rule.map.get(value);
            if (target == null) return name;
        } else if (rule.template != null) {
            target = rule.template.replace("{v}", mappedValue);
        } else {
            return name;
        }
        props.remove(rule.property);

        boolean seamless = "true".equalsIgnoreCase(props.get("seamless"));
        if (seamless && rule.seamlessMap != null) {
            String fullBlock = rule.seamlessMap.get(value);
            if (fullBlock != null) {
                props.remove("seamless");
                props.remove("half");
                return fullBlock;
            }
        }
        props.remove("seamless");

        if (rule.halfToType) {
            String half = props.remove("half");
            if ("top".equals(half) || "bottom".equals(half)) props.put("type", half);
        }
        if (rule.set != null) props.putAll(rule.set);
        return target;
    }

    /**
     * 1.12 Pam's crops stop at age 3 while vanilla wheat uses seven stages, and Pam's dragonfruit uses
     * the same 0..3 range as the sweet berry bush. Rescale before the id is substituted so the target
     * block receives a valid age.
     */
    private static String applyHarvestcraftCropFixes(String name, Map<String, String> props) {
        String age = props.get("age");
        if (age == null) return name;
        try {
            int legacyAge = Integer.parseInt(age);
            if (HARVESTCRAFT_CROPS.contains(name)) {
                int clamped = Math.max(0, Math.min(3, legacyAge));
                props.put("age", Integer.toString(Math.round(clamped * 7.0F / 3.0F)));
            } else if ("harvestcraft:pamdragonfruit".equals(name)) {
                props.put("age", Integer.toString(Math.max(0, Math.min(3, legacyAge))));
            }
        } catch (NumberFormatException ignored) {
            // Leave the original value; applyProperties will drop it if the target does not accept it.
        }
        return name;
    }

    private static boolean isMushroomBlock(String name) {
        return "minecraft:brown_mushroom_block".equals(name) || "minecraft:red_mushroom_block".equals(name);
    }

    /**
     * 1.12 wall torches are the same block as floor torches, and lit_furnace lost its lit flag when
     * renamed. The equivalences JSON only maps one property value to one id, so these two state fixes
     * live here next to the other legacy special cases.
     */
    private static String applyLegacyStateFixes(String name, Map<String, String> props) {
        boolean torch = "minecraft:torch".equals(name);
        boolean soulTorch = "minecraft:soul_torch".equals(name);
        boolean redstoneTorch = "minecraft:redstone_torch".equals(name);
        boolean unlitTorch = "minecraft:unlit_redstone_torch".equals(name);
        if (torch || soulTorch || redstoneTorch || unlitTorch) {
            String facing = props.get("facing");
            boolean wall = "north".equals(facing) || "south".equals(facing)
                    || "east".equals(facing) || "west".equals(facing);
            if (wall) {
                // The 1.12 and 1.21 facing values both point away from the wall, so keep the value.
                name = redstoneTorch || unlitTorch ? "minecraft:redstone_wall_torch"
                        : soulTorch ? "minecraft:soul_wall_torch" : "minecraft:wall_torch";
            } else {
                // facing=up (or missing) is the floor variant, which has no facing property.
                props.remove("facing");
                name = redstoneTorch || unlitTorch ? "minecraft:redstone_torch"
                        : soulTorch ? "minecraft:soul_torch" : "minecraft:torch";
            }
            if (unlitTorch) props.put("lit", "false");
            return name;
        }
        if ("minecraft:lit_furnace".equals(name)) {
            props.put("lit", "true");
            return "minecraft:furnace";
        }
        if ("minecraft:daylight_detector_inverted".equals(name)) {
            props.put("inverted", "true");
            return "minecraft:daylight_detector";
        }
        if ("minecraft:lit_redstone_ore".equals(name)) {
            props.put("lit", "true");
            return "minecraft:redstone_ore";
        }
        if ("minecraft:powered_repeater".equals(name)) {
            props.put("powered", "true");
            return "minecraft:repeater";
        }
        if ("waystones:waystone".equals(name)) {
            String base = props.remove("base");
            if (base != null) {
                props.put("half", "true".equals(base) ? "lower" : "upper");
            }
            return name;
        }
        if (name.startsWith("minecraft:") && (name.endsWith("_skull") || name.endsWith("_head"))) {
            // 1.12 stores wall and floor skulls as one block with facing=north/south/east/west/up.
            // 1.21 splits them into <type>_wall_skull (with facing) and <type>_skull (with rotation).
            String facing = props.get("facing");
            if (isHorizontalFacing(facing)) {
                String suffix = name.endsWith("_skull") ? "_skull" : "_head";
                String wall = name.substring(0, name.length() - suffix.length()) + "_wall" + suffix;
                if (isRegisteredBlock(wall)) {
                    name = wall;
                }
            } else {
                props.remove("facing");
            }
        }
        if (name.endsWith("_wall")) {
            // 1.12 stored wall connections as booleans; 1.21 uses WallSide (none/low/tall). Without
            // neighbour context "low" is the safe connected value.
            for (String side : new String[]{"north", "south", "east", "west"}) {
                String value = props.get(side);
                if ("true".equals(value)) {
                    props.put(side, "low");
                } else if ("false".equals(value)) {
                    props.put(side, "none");
                }
            }
        }
        return name;
    }

    /**
     * 1.12 mushroom blocks stored the six faces as one compass variant. 1.21 stores six booleans, so
     * map the variant to faces: stems become mushroom_stem, all_outside is every face, compass
     * variants are the up face plus the named sides and center is only the up face.
     */
    private static String applyMushroomBlock(String name, Map<String, String> props) {
        String variant = props.remove("variant");
        if (variant == null) variant = "all_outside";

        for (String face : MUSHROOM_FACES) props.put(face, "false");
        if ("stem".equals(variant) || "all_stem".equals(variant)) {
            for (String face : MUSHROOM_FACES) props.put(face, "true");
            return "minecraft:mushroom_stem";
        }
        if ("all_outside".equals(variant)) {
            for (String face : MUSHROOM_FACES) props.put(face, "true");
            return name;
        }
        props.put("up", "true");
        if ("center".equals(variant)) return name;
        for (String side : variant.split("_")) {
            if (props.containsKey(side)) props.put(side, "true");
        }
        return name;
    }

    /**
     * Returns the 1.21.1 Comforts id for a 1.12 hammock/sleeping bag, or null for any other block.
     * The color suffix is kept as-is except for silver, which became light_gray in 1.13+.
     */
    private static String comfortsBedTarget(String name) {
        String prefix;
        if (name.startsWith("comforts:hammock_")) {
            prefix = "comforts:hammock_";
        } else if (name.startsWith("comforts:sleeping_bag_")) {
            prefix = "comforts:sleeping_bag_";
        } else {
            return null;
        }
        String color = name.substring(prefix.length());
        if ("silver".equals(color)) color = "light_gray";
        return prefix + color;
    }

    private static String bedName(int bedColor) {
        if (bedColor < 0 || bedColor >= DYE_COLORS.length) return "minecraft:red_bed";
        return "minecraft:" + DYE_COLORS[bedColor] + "_bed";
    }

    private static Property<?> findProperty(BlockState state, String name) {
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals(name)) return property;
        }
        return null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState applyProperty(BlockState state, Property property, String value) {
        Optional<?> parsed = property.getValue(value);
        if (parsed.isEmpty()) return null;
        return state.setValue(property, (Comparable) parsed.get());
    }

    private static BlockState forceProperty(BlockState state, String name, String value) {
        Property<?> property = findProperty(state, name);
        if (property == null) return state;
        BlockState applied = applyProperty(state, property, value);
        return applied == null ? state : applied;
    }

    private static String namespaceOf(String name) {
        ResourceLocation rl = ResourceLocation.tryParse(name);
        return rl == null ? "unknown" : rl.getNamespace();
    }

    private static boolean isRegisteredBlock(String name) {
        ResourceLocation rl = ResourceLocation.tryParse(name);
        return rl != null && BuiltInRegistries.BLOCK.containsKey(rl);
    }

    private static boolean matchesAny(String name, String[] patterns) {
        for (String pattern : patterns) {
            if (matchesPattern(name, pattern)) return true;
        }
        return false;
    }

    private static boolean matchesPattern(String name, String pattern) {
        if (pattern == null) return false;
        if (pattern.endsWith("*")) {
            return name.startsWith(pattern.substring(0, pattern.length() - 1));
        }
        return name.equals(pattern);
    }

    private static boolean isHorizontalFacing(String value) {
        return "north".equals(value) || "south".equals(value)
                || "east".equals(value) || "west".equals(value);
    }

    // ------------------------------------------------------------------
    // Air fallback counters
    // ------------------------------------------------------------------

    private static void recordAirFallback(AirFallback reason, String namespace, String blockName) {
        Map<String, AtomicLong> counts = AIR_FALLBACKS.get(reason);
        if (counts != null) {
            counts.computeIfAbsent(namespace, key -> new AtomicLong()).incrementAndGet();
        }
        Map<String, AtomicLong> blocks = AIR_FALLBACK_BLOCKS.get(reason);
        if (blocks != null && blockName != null && !blockName.isEmpty()) {
            blocks.computeIfAbsent(blockName, key -> new AtomicLong()).incrementAndGet();
        }
    }

    /** Returns a snapshot of the fallback counts for one reason, keyed by namespace. */
    public static Map<String, Long> getAirFallbackCounts(AirFallback reason) {
        Map<String, Long> snapshot = new TreeMap<>();
        Map<String, AtomicLong> counts = AIR_FALLBACKS.get(reason);
        if (counts != null) {
            for (Map.Entry<String, AtomicLong> entry : counts.entrySet()) {
                snapshot.put(entry.getKey(), entry.getValue().get());
            }
        }
        return snapshot;
    }

    /** Returns a snapshot of the fallback counts for one reason, keyed by source block name. */
    public static Map<String, Long> getAirFallbackBlockCounts(AirFallback reason) {
        Map<String, Long> snapshot = new TreeMap<>();
        Map<String, AtomicLong> counts = AIR_FALLBACK_BLOCKS.get(reason);
        if (counts != null) {
            for (Map.Entry<String, AtomicLong> entry : counts.entrySet()) {
                snapshot.put(entry.getKey(), entry.getValue().get());
            }
        }
        return snapshot;
    }

    public static long getAirFallbackCount(AirFallback reason, String namespace) {
        Map<String, AtomicLong> counts = AIR_FALLBACKS.get(reason);
        if (counts == null) return 0L;
        AtomicLong count = counts.get(namespace);
        return count == null ? 0L : count.get();
    }

    public static void resetAirFallbackCounts() {
        for (Map<String, AtomicLong> counts : AIR_FALLBACKS.values()) {
            counts.clear();
        }
        for (Map<String, AtomicLong> counts : AIR_FALLBACK_BLOCKS.values()) {
            counts.clear();
        }
    }

    /** Debug summary emitted once at the end of a template build. */
    public static void logAirFallbackSummary() {
        StringBuilder summary = new StringBuilder();
        for (AirFallback reason : AirFallback.values()) {
            Map<String, Long> counts = getAirFallbackCounts(reason);
            if (counts.isEmpty()) continue;
            if (summary.length() > 0) summary.append("; ");
            summary.append(reason.name().toLowerCase()).append('=').append(counts);
        }
        if (summary.length() > 0) {
            LOGGER.debug("Block conversions that fell back to air: {}", summary);
        }
    }

    // ------------------------------------------------------------------
    // Equivalence JSON
    // ------------------------------------------------------------------

    private static Equivalences equivalences() {
        if (!equivalencesLoaded) {
            synchronized (BlockStateConverter.class) {
                if (!equivalencesLoaded) {
                    equivalences = loadEquivalences();
                    equivalencesLoaded = true;
                }
            }
        }
        return equivalences;
    }

    private static Equivalences loadEquivalences() {
        try (InputStream in = BlockStateConverter.class.getResourceAsStream(EQUIVALENCES_RESOURCE)) {
            if (in == null) {
                LOGGER.warn("Missing block equivalences resource {}, using plain registry conversion", EQUIVALENCES_RESOURCE);
                return null;
            }
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            return Equivalences.parse(root.getAsJsonObject());
        } catch (Exception e) {
            LOGGER.warn("Could not load block equivalences from {}, using plain registry conversion", EQUIVALENCES_RESOURCE, e);
            return null;
        }
    }

    private static final class Equivalences {
        private final Map<String, String> colorMap = new HashMap<>();
        private final Map<String, String> rename = new HashMap<>();
        private final Map<String, ByRule> by = new HashMap<>();
        private final Map<String, ByRule> byMap = new HashMap<>();
        private final Map<String, String> substitutes = new HashMap<>();
        private final Map<String, String> namespaceMapping = new HashMap<>();
        private final Set<String> keepPortPending = new HashSet<>();
        private final String[] airPatterns;
        private final String[] portPendingPatterns;

        private Equivalences(String[] airPatterns, String[] portPendingPatterns) {
            this.airPatterns = airPatterns;
            this.portPendingPatterns = portPendingPatterns;
        }

        private static Equivalences parse(JsonObject root) {
            JsonObject foreign = root.has("foreign_mods") ? root.getAsJsonObject("foreign_mods") : new JsonObject();
            String[] air = readStringArray(foreign.getAsJsonArray("air"));
            String[] portPending = readStringArray(foreign.getAsJsonArray("port_pending"));
            Equivalences eq = new Equivalences(air, portPending);

            readStringMap(foreign.getAsJsonObject("namespace_mapping"), eq.namespaceMapping);
            for (String id : readStringArray(foreign.getAsJsonArray("keep_port_pending"))) {
                eq.keepPortPending.add(id);
            }
            readStringMap(root.getAsJsonObject("color_map"), eq.colorMap);
            readStringMap(root.getAsJsonObject("rename"), eq.rename);

            parseByRules(root.getAsJsonObject("by"), eq.by);
            parseByRules(root.getAsJsonObject("by_map"), eq.byMap);

            JsonObject substitute = foreign.getAsJsonObject("substitute");
            if (substitute != null) {
                for (Map.Entry<String, JsonElement> entry : substitute.entrySet()) {
                    String target = entry.getValue().getAsString();
                    // Entries that only point at code (e.g. the Dungeon Tactics items) are not block ids.
                    if (ResourceLocation.tryParse(target) != null) {
                        eq.substitutes.put(entry.getKey(), target);
                    }
                }
            }
            return eq;
        }

        private static void parseByRules(JsonObject object, Map<String, ByRule> target) {
            if (object == null) return;
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                if (entry.getValue().isJsonObject()) {
                    target.put(entry.getKey(), ByRule.parse(entry.getValue().getAsJsonObject()));
                }
            }
        }

        private String findSubstitute(String name) {
            String exact = substitutes.get(name);
            if (exact != null) return exact;
            for (Map.Entry<String, String> entry : substitutes.entrySet()) {
                if (matchesPattern(name, entry.getKey())) return entry.getValue();
            }
            return null;
        }

        private boolean isForeignAir(String name) {
            return matchesAny(name, airPatterns);
        }

        private boolean isPortPending(String name) {
            return matchesAny(name, portPendingPatterns);
        }

        private String mapToOwnNamespace(String name) {
            String source = namespaceOf(name);
            String target = namespaceMapping.get(source);
            if (target == null) return null;
            return target + ":" + name.substring(source.length() + 1);
        }

        private boolean isKeptPortPending(String name) {
            return keepPortPending.contains(name);
        }
    }

    private static final class ByRule {
        private final String property;
        private final String template;
        private final boolean colorMap;
        private final boolean halfToType;
        private final Map<String, String> map;
        private final Map<String, String> set;
        private final Map<String, String> seamlessMap;
        private final Map<String, String> axisMap;
        private final String axisTarget;

        private ByRule(String property, String template, boolean colorMap, boolean halfToType,
                       Map<String, String> map, Map<String, String> set, Map<String, String> seamlessMap,
                       Map<String, String> axisMap, String axisTarget) {
            this.property = property;
            this.template = template;
            this.colorMap = colorMap;
            this.halfToType = halfToType;
            this.map = map;
            this.set = set;
            this.seamlessMap = seamlessMap;
            this.axisMap = axisMap;
            this.axisTarget = axisTarget;
        }

        private static ByRule parse(JsonObject object) {
            String property = object.has("property") ? object.get("property").getAsString() : "variant";
            String template = object.has("template") ? object.get("template").getAsString() : null;
            boolean colorMap = object.has("color_map") && object.get("color_map").getAsBoolean();
            boolean halfToType = object.has("half_to_type") && object.get("half_to_type").getAsBoolean();

            Map<String, String> map = new HashMap<>();
            readStringMap(object.getAsJsonObject("map"), map);
            Map<String, String> set = new HashMap<>();
            readStringMap(object.getAsJsonObject("set"), set);
            Map<String, String> seamlessMap = new HashMap<>();
            readStringMap(object.getAsJsonObject("seamless_map"), seamlessMap);
            Map<String, String> axisMap = new HashMap<>();
            readStringMap(object.getAsJsonObject("axis_map"), axisMap);
            String axisTarget = object.has("axis_target") ? object.get("axis_target").getAsString() : null;

            return new ByRule(property, template, colorMap, halfToType,
                    map.isEmpty() ? null : map,
                    set.isEmpty() ? null : set,
                    seamlessMap.isEmpty() ? null : seamlessMap,
                    axisMap.isEmpty() ? null : axisMap,
                    axisTarget);
        }
    }

    private static void readStringMap(JsonObject object, Map<String, String> target) {
        if (object == null) return;
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getValue().isJsonPrimitive()) {
                target.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
    }

    private static String[] readStringArray(JsonArray array) {
        if (array == null) return new String[0];
        String[] values = new String[array.size()];
        for (int i = 0; i < array.size(); i++) {
            values[i] = array.get(i).getAsString();
        }
        return values;
    }

    private BlockStateConverter() {
    }
}
