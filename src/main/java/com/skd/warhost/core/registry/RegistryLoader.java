package com.skd.warhost.core.registry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.Set;

/**
 * Data-pack driven registry loader. Files live in data/&lt;namespace&gt;/warhost/registry and are
 * resolved by file name or by the "type" member.
 */
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RegistryLoader {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Map<String, IRegistryDataParser> parsers = new HashMap<>();
    private static final Map<ResourceLocation, String> loadedRegistries = new HashMap<>();

    public static void registerParser(IRegistryDataParser parser) {
        parsers.put(parser.getName(), parser);
    }

    public static void load() {
        // Files are loaded by the reload listener below.
    }

    public static void reload(String type) {
        loadedRegistries.entrySet().removeIf(entry -> entry.getValue().equals(type));
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new Listener());
    }

    private static Optional<IRegistryDataParser> getParser(String fileName, JsonObject json) {
        String parserName = fileName;
        if (json.has("type")) {
            parserName = GsonHelper.getAsString(json, "type");
        }
        return Optional.ofNullable(parsers.get(parserName));
    }

    private static boolean isModLoaded(JsonObject json) {
        return !json.has("mod") || ModList.get().isLoaded(GsonHelper.getAsString(json, "mod"));
    }

    private static boolean isDisabled(JsonObject json) {
        return json.has("disabled") && GsonHelper.getAsBoolean(json, "disabled");
    }

    private static Set<String> getDependencies(JsonObject json) {
        Set<String> dependencies = new HashSet<>();
        if (json.has("load_after")) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "load_after")) {
                dependencies.add(element.getAsString());
            }
        }
        return dependencies;
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {
        private Listener() {
            super(GSON, "warhost/registry");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
            loadedRegistries.clear();
            List<Map.Entry<ResourceLocation, JsonElement>> pending = new ArrayList<>(files.entrySet());
            List<Map.Entry<ResourceLocation, JsonElement>> deferred = new ArrayList<>();

            while (!pending.isEmpty()) {
                deferred.clear();
                boolean progressed = false;
                for (Map.Entry<ResourceLocation, JsonElement> entry : pending) {
                    JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey().toString());
                    Set<String> dependencies = getDependencies(json);
                    if (!dependencies.isEmpty() && !dependencies.stream().allMatch(loadedRegistries::containsValue)) {
                        deferred.add(entry);
                        continue;
                    }
                    loadFile(entry.getKey(), json);
                    progressed = true;
                }
                if (!progressed) {
                    for (Map.Entry<ResourceLocation, JsonElement> entry : deferred) {
                        LOG.error("Non existent or circular load after dependencies in {}", entry.getKey());
                    }
                    break;
                }
                pending = new ArrayList<>(deferred);
            }
        }

        private void loadFile(ResourceLocation registryName, JsonObject json) {
            String fileName = registryName.getPath();
            String shortName = fileName.substring(fileName.lastIndexOf('/') + 1);
            Optional<IRegistryDataParser> parser = getParser(shortName, json);
            if (parser.isEmpty()) {
                LOG.error("No parser defined for file name {}", shortName);
                return;
            }
            if (loadedRegistries.containsKey(registryName)) {
                return;
            }
            loadedRegistries.put(registryName, parser.get().getName());
            if (isDisabled(json) || !isModLoaded(json)) {
                return;
            }
            try {
                parser.get().parse(json);
            } catch (JsonParseException e) {
                LOG.error("Parsing error loading registry {}", registryName, e);
            } catch (MissingResourceException e) {
                LOG.error(e.getMessage());
            }
        }
    }

    private RegistryLoader() {
    }
}
