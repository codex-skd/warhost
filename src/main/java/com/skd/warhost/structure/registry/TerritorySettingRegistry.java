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

public final class TerritorySettingRegistry {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RESOURCE = "/data/warhost/registry/territory_settings.json";

    private static TerritorySettings defaultSettings = new TerritorySettings(11, 1f, 1f, 1f);
    private static final Map<String, TerritorySettings> TERRITORY_SETTINGS = new HashMap<>();

    private TerritorySettingRegistry() {
    }

    public static void load() {
        TERRITORY_SETTINGS.clear();
        try (InputStream in = TerritorySettingRegistry.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                LOGGER.warn("Missing territory settings resource {}", RESOURCE);
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            defaultSettings = parseSettings(root.getAsJsonObject("defaults"), defaultSettings);
            JsonObject territories = root.getAsJsonObject("territories");
            if (territories != null) {
                for (Map.Entry<String, JsonElement> entry : territories.entrySet()) {
                    TERRITORY_SETTINGS.put(entry.getKey(), parseSettings(entry.getValue().getAsJsonObject(), defaultSettings));
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load territory settings", e);
        }
    }

    private static TerritorySettings parseSettings(JsonObject json, TerritorySettings defaults) {
        if (json == null) {
            return defaults;
        }
        int maxRadius = json.has("max_radius_in_chunks") ? json.get("max_radius_in_chunks").getAsInt() : defaults.getMaxRadiusInChunks();
        float clusterMultiplier = json.has("per_chunk_cluster_value_multiplier") ? json.get("per_chunk_cluster_value_multiplier").getAsFloat() : defaults.getPerChunkClusterValueMultiplier();
        float chanceMultiplier = json.has("structure_generation_chance_multiplier") ? json.get("structure_generation_chance_multiplier").getAsFloat() : defaults.getStructureGenerationChanceMultiplier();
        float weightMultiplier = json.has("territory_weight_multiplier") ? json.get("territory_weight_multiplier").getAsFloat() : defaults.getTerritoryWeightMultiplier();
        return new TerritorySettings(maxRadius, clusterMultiplier, chanceMultiplier, weightMultiplier);
    }

    public static TerritorySettings getTerritorySettings(String territoryName) {
        return TERRITORY_SETTINGS.getOrDefault(territoryName, defaultSettings);
    }

    public static double getMaxTerritoryCenterDistanceSq(String territoryName) {
        int radius = getTerritorySettings(territoryName).getMaxRadiusInChunks();
        return Math.pow((double) radius * 16, 2);
    }

    public static final class TerritorySettings {
        private final int maxRadiusInChunks;
        private final float perChunkClusterValueMultiplier;
        private final float structureGenerationChanceMultiplier;
        private final float territoryWeightMultiplier;

        private TerritorySettings(int maxRadiusInChunks, float perChunkClusterValueMultiplier,
                float structureGenerationChanceMultiplier, float territoryWeightMultiplier) {
            this.maxRadiusInChunks = maxRadiusInChunks;
            this.perChunkClusterValueMultiplier = perChunkClusterValueMultiplier;
            this.structureGenerationChanceMultiplier = structureGenerationChanceMultiplier;
            this.territoryWeightMultiplier = territoryWeightMultiplier;
        }

        public int getMaxRadiusInChunks() {
            return maxRadiusInChunks;
        }

        public float getPerChunkClusterValueMultiplier() {
            return perChunkClusterValueMultiplier;
        }

        public float getStructureGenerationChanceMultiplier() {
            return structureGenerationChanceMultiplier;
        }

        public float getTerritoryWeightMultiplier() {
            return territoryWeightMultiplier;
        }
    }
}
