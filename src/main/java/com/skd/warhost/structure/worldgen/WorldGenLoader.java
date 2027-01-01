package com.skd.warhost.structure.worldgen;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.registry.BiomeEquivalenceRegistry;
import com.skd.warhost.structure.registry.BiomeGroupRegistry;
import com.skd.warhost.structure.registry.TerritorySettingRegistry;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.WorldGenStructureManager;
import com.skd.warhost.structure.town.TownTemplate;
import com.skd.warhost.structure.town.TownTemplateManager;
import com.skd.warhost.structure.town.TownTemplateParser;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldGenLoader {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();
        WorldGenTickHandler.setServer(server);
        reloadTemplates(server);
    }

    /**
     * Reloads all structure and town templates, preferring the classpath pack and falling back to
     * the server resource manager. Used at server start and by {@code awstructure reload}.
     */
    public static int reloadTemplates(MinecraftServer server) {
        // The templates live under assets/ on the classpath; the server data-pack manager does not
        // normally expose them. Try the classpath pack first and fall back to any data-pack copy.
        int loadedFromClasspath;
        try {
            loadedFromClasspath = WorldGenRegistryLoader.reload(server);
        } catch (Exception e) {
            LOGGER.error("Could not load the classpath structure pack", e);
            loadedFromClasspath = 0;
        }
        if (loadedFromClasspath > 0) {
            return loadedFromClasspath;
        }
        LOGGER.warn("No classpath templates found, trying the server resource manager");
        TerritorySettingRegistry.load();
        BiomeEquivalenceRegistry.load();
        BiomeGroupRegistry.load();
        TerritoryManager.clearTerritoryCache();
        WorldGenStructureManager.INSTANCE.clearCachedTemplates();
        TownTemplateManager.INSTANCE.removeAll();
        WorldGenStructureManager.INSTANCE.loadBiomeList(server.registryAccess().lookupOrThrow(Registries.BIOME));
        if (!loadTemplates(server)) {
            LOGGER.error("No structure templates could be loaded from either source; no Warhost structures or towns will generate. This should be reported as a bug.");
        }
        return loadedFromClasspath;
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        WorldGenTickHandler.INSTANCE.finalTick();
        WorldGenStatistics.logFinalSummary();
        WorldGenTickHandler.setServer(null);
    }

    private static boolean loadTemplates(MinecraftServer server) {
        Map<ResourceLocation, Resource> resources = server.getResourceManager().listResources("template",
                id -> (id.getPath().endsWith(".aws") || id.getPath().endsWith(".awt"))
                        && "warhost".equals(id.getNamespace()));
        int loaded = 0;
        int worldGen = 0;
        int failed = 0;
        int skipped = 0;
        List<TownTemplate> townTemplates = new ArrayList<>();
        StructureTemplateManager.clear();
        TownTemplateManager.INSTANCE.removeAll();
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation id = entry.getKey();
            try (InputStream in = entry.getValue().open()) {
                if (id.getPath().endsWith(".awt")) {
                    TownTemplateParser.parseTemplate(readLines(in)).ifPresentOrElse(townTemplates::add,
                            () -> LOGGER.warn("Skipping malformed town template {}", id));
                    continue;
                }
                StructureTemplate template = TemplateLoader.load(in, id.toString());
                if (!isUsableTemplate(template)) {
                    skipped++;
                    continue;
                }
                if (StructureTemplateManager.get(template.name) != null) {
                    skipped++;
                    continue;
                }
                StructureTemplateManager.register(template);
                loaded++;
                if (template.getValidationSettings().isWorldGenEnabled()) {
                    WorldGenStructureManager.INSTANCE.registerWorldGenStructure(template);
                    worldGen++;
                }
            } catch (Exception e) {
                failed++;
                LOGGER.warn("Failed to load template {}: {}", id, e.toString());
            }
        }
        int loadedTowns = registerTownTemplates(server, townTemplates);
        LOGGER.info("Loaded {} templates ({} world-gen, {} towns, {} skipped, {} failed) for world generation", loaded, worldGen, loadedTowns, skipped, failed);
        WorldGenStructureManager.INSTANCE.logRegistrationSummary();
        return loaded > 0;
    }

    private static List<String> readLines(InputStream in) throws Exception {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.ISO_8859_1))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("#")) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

    private static int registerTownTemplates(MinecraftServer server, List<TownTemplate> townTemplates) {
        int loaded = 0;
        var biomes = server.registryAccess().lookupOrThrow(Registries.BIOME);
        for (TownTemplate template : townTemplates) {
            if (TownTemplateManager.INSTANCE.getTemplate(template.getTownTypeName()).isPresent()) {
                continue;
            }
            template.validateStructureEntries();
            if (!template.isValid()) {
                LOGGER.warn("Skipping invalid town template {}", template.getTownTypeName());
                continue;
            }
            TownTemplateManager.INSTANCE.loadTemplate(template);
            registerTerritoryBiomes(template, biomes);
            loaded++;
        }
        return loaded;
    }

    private static void registerTerritoryBiomes(TownTemplate template,
            net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.level.biome.Biome> biomes) {
        if (template.isBiomeWhiteList()) {
            template.getBiomeList().forEach(biomeName -> TerritoryManager.addTerritoryInBiome(template.getTerritoryName(), biomeName));
            return;
        }
        Set<String> resolvedBlacklist = new TreeSet<>();
        template.getBiomeList().forEach(biomeName -> resolvedBlacklist.add(BiomeEquivalenceRegistry.resolveOrSelf(biomeName)));
        biomes.listElementIds().forEach(key -> {
            String biomeName = key.location().toString();
            if (!resolvedBlacklist.contains(biomeName)) {
                TerritoryManager.addTerritoryInBiome(template.getTerritoryName(), biomeName);
            }
        });
    }

    private static boolean isUsableTemplate(StructureTemplate template) {
        return template != null
                && template.name != null && !template.name.isEmpty()
                && template.getTemplateData() != null
                && template.sizeX > 0 && template.sizeY > 0 && template.sizeZ > 0;
    }

    private WorldGenLoader() {
    }
}
