package com.skd.warhost.structure.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Lazy, read-only view of the approved 1.12 loot table substitute table. Only template placement
 * resolves ids, so already placed containers keep whatever table they were saved with.
 */
public final class LootTableEquivalences {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RESOURCE = "/data/warhost/loot_table_equivalences_1_12.json";
    private static final String EMPTY_ID = "minecraft:";

    private static volatile Map<ResourceLocation, ResourceLocation> substitutes = Map.of();
    private static volatile boolean loaded;

    private LootTableEquivalences() {
    }

    public static ResourceLocation resolve(@Nullable ResourceLocation legacy) {
        if (legacy == null) return null;
        ResourceLocation substitute = table().get(legacy);
        return substitute != null ? substitute : legacy;
    }

    public static boolean hasEntry(ResourceLocation id) {
        return table().containsKey(id);
    }

    public static Map<ResourceLocation, ResourceLocation> entries() {
        return table();
    }

    public static boolean isEmptyId(@Nullable String id) {
        return id == null || id.trim().isEmpty() || EMPTY_ID.equals(id.trim());
    }

    private static Map<ResourceLocation, ResourceLocation> table() {
        if (!loaded) {
            synchronized (LootTableEquivalences.class) {
                if (!loaded) {
                    substitutes = load();
                    loaded = true;
                }
            }
        }
        return substitutes;
    }

    private static Map<ResourceLocation, ResourceLocation> load() {
        try (InputStream in = LootTableEquivalences.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                LOGGER.warn("Missing loot table equivalences resource {}, using 1.12 ids unchanged", RESOURCE);
                return Map.of();
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            JsonObject entries = root.getAsJsonObject("substitute");
            if (entries == null) {
                LOGGER.warn("Loot table equivalences resource {} has no substitute table, using 1.12 ids unchanged", RESOURCE);
                return Map.of();
            }
            Map<ResourceLocation, ResourceLocation> result = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
                JsonElement value = entry.getValue();
                ResourceLocation substitute = value.isJsonPrimitive() ? ResourceLocation.tryParse(value.getAsString()) : null;
                if (id == null || substitute == null) {
                    LOGGER.warn("Ignoring malformed loot table equivalence entry {} = {}", entry.getKey(), value);
                    continue;
                }
                result.put(id, substitute);
            }
            return Map.copyOf(result);
        } catch (Exception e) {
            LOGGER.warn("Could not load loot table equivalences from {}, using 1.12 ids unchanged", RESOURCE, e);
            return Map.of();
        }
    }
}
