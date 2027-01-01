package com.skd.warhost.core.init;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import com.skd.warhost.core.util.FileUtils;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.LootTableLoadEvent;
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
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AWCoreLoot {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Path> injectTables = new HashMap<>();
    private static final String INJECT_FOLDER = "inject";

    public static void init() {
        Path root = FMLPaths.CONFIGDIR.get().resolve("warhost/loot_inject");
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

    @SubscribeEvent
    public static void lootLoad(LootTableLoadEvent event) {
        String path = event.getName().getPath();
        if (!injectTables.containsKey(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(injectTables.get(path))) {
            JsonElement element = GSON.fromJson(reader, JsonElement.class);
            if (element == null || !element.isJsonObject()) {
                return;
            }
            JsonObject json = element.getAsJsonObject();
            LootTable table = event.getTable();
            if (json.has("pools")) {
                JsonArray pools = GsonHelper.getAsJsonArray(json, "pools");
                net.minecraft.server.MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
                RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE,
                        server != null ? server.registryAccess() : net.minecraft.core.RegistryAccess.EMPTY);
                for (JsonElement poolElement : pools) {
                    LootPool.CODEC.parse(ops, poolElement).result().ifPresent(table::addPool);
                }
            }
        } catch (IOException e) {
            LOG.error("Error reading loot table injection {}", event.getName(), e);
        }
    }

    private AWCoreLoot() {
    }
}
