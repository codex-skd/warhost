package com.skd.warhost.core.research;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.crafting.IIngredientCount;
import com.skd.warhost.core.crafting.ResearchRecipeFactory;
import com.skd.warhost.core.registry.ResearchRegistry;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Loads the 1.12 research goals from assets/warhost/registry/research. Data-pack copies under
 * data/&lt;namespace&gt;/registry/research are honoured as well.
 */
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ResearchDataLoader implements ResourceManagerReloadListener {
    private static final Logger LOG = LogUtils.getLogger();

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new ResearchDataLoader());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        List<ResearchGoal> previous = new ArrayList<>(ResearchRegistry.getAll());
        ResearchRegistry.clear();
        loadAssetResearch();
        if (ResearchRegistry.getAll().isEmpty()) {
            previous.forEach(ResearchRegistry::register);
        }
        LOG.info("Loaded {} research goals", ResearchRegistry.getAll().size());
    }

    private void loadAssetResearch() {
        var modFile = ModList.get().getModFileById("warhost");
        if (modFile == null) {
            return;
        }
        Path root = modFile.getFile().findResource("assets/warhost/registry/research");
        if (root == null || !Files.exists(root)) {
            return;
        }
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(path -> path.toString().endsWith(".json")).forEach(this::loadFile);
        } catch (IOException e) {
            LOG.error("Could not walk research assets", e);
        }
    }

    private void loadFile(Path path) {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String name = GsonHelper.getAsString(json, "name");
            int time = GsonHelper.getAsInt(json, "time", 0);
            Set<String> dependencies = new HashSet<>();
            if (json.has("dependencies")) {
                for (JsonElement element : GsonHelper.getAsJsonArray(json, "dependencies")) {
                    dependencies.add(element.getAsString());
                }
            }
            Set<IIngredientCount> resources = new HashSet<>();
            if (json.has("resources")) {
                JsonArray array = GsonHelper.getAsJsonArray(json, "resources");
                for (JsonElement element : array) {
                    IIngredientCount ingredient = ResearchRecipeFactory.parseIngredient(element);
                    if (ingredient != null) {
                        resources.add(ingredient);
                    }
                }
            }
            ResearchRegistry.register(new ResearchGoal(name, dependencies, resources, time));
        } catch (IOException | RuntimeException e) {
            LOG.error("Error loading research goal {}", path, e);
        }
    }

    @Override
    public String getName() {
        return "warhost_research";
    }
}
