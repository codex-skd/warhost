package com.skd.warhost.core.init;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import com.skd.warhost.core.util.FileUtils;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import com.skd.warhost.core.platform.compat.Platform;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Chest loot injection. 1.12 loot tables were code-registered; 1.21 tables are data-driven, so
 * only the injection files under config/warhost/loot_inject are merged into existing tables.
 */
public final class AWCoreLoot {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Path> injectTables = new HashMap<>();
    private static final String INJECT_FOLDER = "inject";

    public static void init() {
        Path root = Platform.configDir().resolve("warhost/loot_inject");
        FileUtils.findFiles(root.toFile(), "", (base, file) -> {
            if (!file.toString().endsWith(".json")) {
                return;
            }
            String name = root.relativize(file).toString().replace('\\', '/');
            if (name.startsWith(INJECT_FOLDER + "/")) {
                name = name.substring(INJECT_FOLDER.length() + 1);
            }
            if (name.endsWith(".json")) {
                name = name.substring(0, name.length() - 5);
            }
            injectTables.put("chests/" + name, file);
        });
    }

    public static void registerEvents() {
        LootTableEvents.MODIFY.register(AWCoreLoot::lootLoad);
    }

    public static void lootLoad(ResourceKey<LootTable> key, LootTable.Builder tableBuilder,
            LootTableSource source, HolderLookup.Provider registries) {
        ResourceLocation name = key.location();
        String path = name.getPath();
        if (!injectTables.containsKey(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(injectTables.get(path))) {
            JsonElement element = GSON.fromJson(reader, JsonElement.class);
            if (element == null || !element.isJsonObject()) {
                return;
            }
            JsonObject json = element.getAsJsonObject();
            if (json.has("pools")) {
                JsonArray pools = GsonHelper.getAsJsonArray(json, "pools");
                RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
                for (JsonElement poolElement : pools) {
                    LootPool.CODEC.parse(ops, poolElement).result().ifPresent(tableBuilder::pool);
                }
            }
        } catch (IOException e) {
            LOG.error("Error reading loot table injection {}", name, e);
        }
    }

    private AWCoreLoot() {
    }
}
