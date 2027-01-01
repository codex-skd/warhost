package com.skd.warhost.structure.tile;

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
 * Lazy, read-only view of the approved 1.12 entity substitute table. Entries whose target is not a
 * registered entity type are ignored by the resolver, which keeps the AW2 fallback behaviour.
 */
public final class EntityEquivalences {
    public static final String REMOVE = "remove";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RESOURCE = "/data/warhost/entity_equivalences_1_12.json";

    private static volatile Map<ResourceLocation, String> substitutes = Map.of();
    private static volatile boolean loaded;

    private EntityEquivalences() {
    }

    @Nullable
    public static String substitute(ResourceLocation id) {
        return table().get(id);
    }

    public static boolean hasEntry(ResourceLocation id) {
        return table().containsKey(id);
    }

    private static Map<ResourceLocation, String> table() {
        if (!loaded) {
            synchronized (EntityEquivalences.class) {
                if (!loaded) {
                    substitutes = load();
                    loaded = true;
                }
            }
        }
        return substitutes;
    }

    private static Map<ResourceLocation, String> load() {
        try (InputStream in = EntityEquivalences.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                LOGGER.warn("Missing entity equivalences resource {}, using AW2 entity fallback", RESOURCE);
                return Map.of();
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            JsonObject entries = root.getAsJsonObject("substitute");
            if (entries == null) {
                LOGGER.warn("Entity equivalences resource {} has no substitute table, using AW2 entity fallback", RESOURCE);
                return Map.of();
            }
            Map<ResourceLocation, String> result = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
                JsonElement value = entry.getValue();
                if (id == null || !value.isJsonPrimitive()) {
                    LOGGER.warn("Ignoring malformed entity equivalence entry {} = {}", entry.getKey(), value);
                    continue;
                }
                result.put(id, value.getAsString());
            }
            return Map.copyOf(result);
        } catch (Exception e) {
            LOGGER.warn("Could not load entity equivalences from {}, using AW2 entity fallback", RESOURCE, e);
            return Map.of();
        }
    }
}
