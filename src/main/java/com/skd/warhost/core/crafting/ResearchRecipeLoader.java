package com.skd.warhost.core.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Loads the 1.12 research recipes that ship under assets/warhost/research_recipes, plus any
 * data/warhost/recipe entries using the research recipe types added in 1.21.
 */
@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ResearchRecipeLoader implements ResourceManagerReloadListener {
    private static final Logger LOG = LogUtils.getLogger();

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new ResearchRecipeLoader());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        AWCraftingManager.clearRecipes();
        ResearchRecipeFactory factory = new ResearchRecipeFactory();
        loadDataPackRecipes(resourceManager, factory);
        loadAssetRecipes(factory);
        LOG.info("Loaded {} research recipes", AWCraftingManager.getRecipes().size());
    }

    private void loadDataPackRecipes(ResourceManager resourceManager, ResearchRecipeFactory factory) {
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("recipe",
                location -> location.getNamespace().equals("warhost"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                parseAndAdd(entry.getKey(), json, factory);
            } catch (IOException | RuntimeException e) {
                LOG.error("Error loading research recipe {}", entry.getKey(), e);
            }
        }
    }

    private void loadAssetRecipes(ResearchRecipeFactory factory) {
        var modFile = ModList.get().getModFileById("warhost");
        if (modFile == null) {
            return;
        }
        Path root = modFile.getFile().findResource("assets/warhost/research_recipes");
        if (root == null || !Files.exists(root)) {
            return;
        }
        Path constantsFile = root.resolve("_constants.json");
        if (Files.exists(constantsFile)) {
            readConstants(constantsFile, factory);
        }
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(path -> path.toString().endsWith(".json"))
                    .filter(path -> !path.getFileName().toString().startsWith("_"))
                    .forEach(path -> {
                        String relative = root.relativize(path).toString().replace('\\', '/');
                        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("warhost",
                                relative.substring(0, relative.length() - ".json".length()));
                        try (BufferedReader reader = Files.newBufferedReader(path)) {
                            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                            ResearchRecipe recipe = factory.parse(id, json);
                            if (recipe != null) {
                                AWCraftingManager.addResearchRecipe(id, recipe);
                            }
                        } catch (IOException | RuntimeException e) {
                            LOG.error("Error loading research recipe {} from assets", id, e);
                        }
                    });
        } catch (IOException e) {
            LOG.error("Could not walk research recipe assets", e);
        }
    }

    private void readConstants(Path file, ResearchRecipeFactory factory) {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            var constants = JsonParser.parseReader(reader);
            if (constants.isJsonArray()) {
                factory.loadConstants(constants.getAsJsonArray());
            }
        } catch (IOException | RuntimeException e) {
            LOG.error("Error loading research recipe constants {}", file, e);
        }
    }

    private void parseAndAdd(ResourceLocation id, JsonObject json, ResearchRecipeFactory factory) {
        String type = json.has("type") ? json.get("type").getAsString() : "";
        if (!type.endsWith("research_recipe")) {
            return;
        }
        ResearchRecipe recipe = factory.parse(id, json);
        if (recipe != null) {
            AWCraftingManager.addResearchRecipe(id, recipe);
        }
    }

    @Override
    public String getName() {
        return "warhost_research_recipes";
    }
}
