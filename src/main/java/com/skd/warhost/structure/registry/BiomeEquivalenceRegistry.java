package com.skd.warhost.structure.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class BiomeEquivalenceRegistry {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RESOURCE = "/data/warhost/biome_equivalences_1_12.json";

    private static final Map<String, String> EQUIVALENCES = new HashMap<>();

    private BiomeEquivalenceRegistry() {
    }

    public static void load() {
        EQUIVALENCES.clear();
        try (InputStream in = BiomeEquivalenceRegistry.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                LOGGER.warn("Missing biome equivalences resource {}", RESOURCE);
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            readMap(root.getAsJsonObject("rename"));
            readMap(root.getAsJsonObject("foreign_substitutes"));
            readMap(root.getAsJsonObject("manual"));
        } catch (Exception e) {
            LOGGER.error("Failed to load biome equivalences", e);
        }
    }

    private static void readMap(JsonObject object) {
        if (object == null) {
            return;
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            EQUIVALENCES.put(entry.getKey(), entry.getValue().getAsString());
        }
    }

    public static String resolve(String oldId) {
        return oldId == null ? null : EQUIVALENCES.get(oldId);
    }

    public static String resolveOrSelf(String oldId) {
        if (oldId == null) {
            return null;
        }
        String mapped = EQUIVALENCES.get(oldId);
        return mapped == null ? oldId : mapped;
    }
}
