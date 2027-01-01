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
import com.skd.warhost.structure.worldgen.TerritoryManager;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Template enumerator for the packaged structure packs, reading them through the mod file API so
 * it works both in the dev environment and from an installed JAR. {@link WorldGenLoader} invokes it
 * once at server start; this class must not subscribe to the event bus to avoid loading twice.
 */
public final class WorldGenRegistryLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] TEMPLATE_ROOTS = {
            "/assets/warhost/template"
    };

    private WorldGenRegistryLoader() {
    }

    public static int onServerStarting(ServerStartingEvent event) {
        return reload(event.getServer());
    }

    /**
     * Reloads the packaged structure/town templates. Shared by the server-start hook and the
     * {@code awstructure reload} command.
     */
    public static int reload(net.minecraft.server.MinecraftServer server) {
        TerritorySettingRegistry.load();
        BiomeEquivalenceRegistry.load();
        BiomeGroupRegistry.load();

        TerritoryManager.clearTerritoryCache();
        StructureTemplateManager.clear();
        TownTemplateManager.INSTANCE.removeAll();
        WorldGenStructureManager.INSTANCE.clearCachedTemplates();
        WorldGenStructureManager.INSTANCE.loadBiomeList(server.registryAccess().lookupOrThrow(Registries.BIOME));

        List<String> resources = new ArrayList<>();
        for (String root : TEMPLATE_ROOTS) {
            try {
                resources.addAll(listTemplates(root));
            } catch (Exception e) {
                LOGGER.warn("Could not enumerate templates under {}", root, e);
            }
        }
        resources.sort(Comparator.naturalOrder());

        List<TownTemplate> townTemplates = new ArrayList<>();
        int parsed = 0;
        int failed = 0;
        int skipped = 0;
        for (String resource : resources) {
            try (InputStream in = WorldGenRegistryLoader.class.getResourceAsStream(resource)) {
                if (in == null) {
                    failed++;
                    LOGGER.warn("Template resource disappeared: {}", resource);
                    continue;
                }
                if (resource.endsWith(".awt")) {
                    TownTemplateParser.parseTemplate(readLines(in)).ifPresentOrElse(townTemplates::add,
                            () -> LOGGER.warn("Skipping malformed town template {}", resource));
                    continue;
                }
                StructureTemplate template = TemplateLoader.load(in, resource);
                if (!isUsableTemplate(template)) {
                    skipped++;
                    LOGGER.debug("Skipping empty or headerless template {}", resource);
                    continue;
                }
                // The same template name may appear twice in the pack; keep the first one.
                if (StructureTemplateManager.get(template.name) != null) {
                    skipped++;
                    continue;
                }
                StructureTemplateManager.register(template);
                if (template.getValidationSettings().isWorldGenEnabled()) {
                    WorldGenStructureManager.INSTANCE.registerWorldGenStructure(template);
                }
                parsed++;
            } catch (Exception e) {
                failed++;
                LOGGER.warn("Failed to load template {}: {}", resource, e.toString());
            }
        }
        int loadedTowns = registerTownTemplates(server, townTemplates);
        LOGGER.info("Warhost world-gen templates loaded: parsed={}, towns={}, skipped={}, failed={}", parsed, loadedTowns, skipped, failed);
        WorldGenStructureManager.INSTANCE.logRegistrationSummary();
        return parsed;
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

    private static int registerTownTemplates(net.minecraft.server.MinecraftServer server, List<TownTemplate> townTemplates) {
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

    private static void registerTerritoryBiomes(TownTemplate template, net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.level.biome.Biome> biomes) {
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

    static List<String> listTemplates(String root) throws Exception {
        Set<String> resources = new TreeSet<>();
        String relative = root.startsWith("/") ? root.substring(1) : root;
        String[] segments = relative.split("/");

        Path base = ModList.get().getModFileById("warhost").getFile().findResource(segments);
        if (Files.isDirectory(base)) {
            collectDirectory(base, root, resources);
        }

        return new ArrayList<>(resources);
    }

    private static void collectDirectory(Path base, String root, Set<String> resources) throws Exception {
        try (Stream<Path> paths = Files.walk(base)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> isTemplateFile(path.getFileName().toString()))
                    .forEach(path -> resources.add(root + "/" + base.relativize(path).toString().replace('\\', '/')));
        }
    }

    private static boolean isTemplateFile(String name) {
        return name.endsWith(".aws") || name.endsWith(".awt");
    }
}
