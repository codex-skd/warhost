package com.skd.warhost.structure.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class BiomeGroupRegistry {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] RESOURCES = {
            "/assets/warhost/registry/structure/biome_groups.json"
    };

    private static final Map<String, Set<String>> GROUPS = new HashMap<>();

    private BiomeGroupRegistry() {
    }

    public static void load() {
        GROUPS.clear();
        for (String resource : RESOURCES) {
            try (InputStream in = BiomeGroupRegistry.class.getResourceAsStream(resource)) {
                if (in == null) {
                    continue;
                }
                JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                JsonObject groups = root.getAsJsonObject("biome_groups");
                if (groups == null) {
                    continue;
                }
                for (Map.Entry<String, JsonElement> entry : groups.entrySet()) {
                    Set<String> biomes = new HashSet<>();
                    JsonArray array = entry.getValue().getAsJsonArray();
                    for (JsonElement element : array) {
                        biomes.add(BiomeEquivalenceRegistry.resolveOrSelf(element.getAsString()));
                    }
                    GROUPS.computeIfAbsent(entry.getKey().toLowerCase(Locale.ROOT), k -> new HashSet<>()).addAll(biomes);
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load biome groups from {}", resource, e);
            }
        }
    }

    public static Set<String> getGroupBiomes(String group) {
        return GROUPS.getOrDefault(group.toLowerCase(Locale.ROOT), Collections.emptySet());
    }
}
