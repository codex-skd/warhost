package com.skd.warhost.structure.town;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.registry.BiomeEquivalenceRegistry;
import com.skd.warhost.structure.worldgen.BiomeSampler;
import com.skd.warhost.structure.worldgen.Territory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class TownTemplateManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final TownTemplateManager INSTANCE = new TownTemplateManager();

    private final HashMap<String, TownTemplate> templates;
    private final List<TownTemplate> searchCache;

    private TownTemplateManager() {
        templates = new HashMap<>();
        searchCache = new ArrayList<>();
    }

    public void loadTemplate(TownTemplate template) {
        templates.put(template.getTownTypeName(), template);
    }

    public Optional<TownTemplate> getTemplate(String name) {
        return Optional.ofNullable(templates.get(name));
    }

    public Collection<TownTemplate> getTemplates() {
        return templates.values();
    }

    List<TownTemplate> getTemplatesValidAtPosition(ServerLevel world, int x, int z) {
        ResourceLocation biomeId = BiomeSampler.getSurfaceBiomeId(world, new net.minecraft.core.BlockPos(x, 1, z));
        if (biomeId == null) {
            LOGGER.debug("Biome at {}:{} isn't registered, town biome validation cannot run", x, z);
            return Collections.emptyList();
        }
        String biomeName = biomeId.toString();
        int dimension = StructureMap.getDimensionId(world);
        return templates.values().stream()
                .filter(t -> isDimensionValid(dimension, t) && isBiomeValid(biomeName, t))
                .collect(Collectors.toList());
    }

    Optional<TownTemplate> selectTemplateFittingArea(ServerLevel world, TownBoundingArea area, List<TownTemplate> templates, Territory territory) {
        TownTemplate selection = null;
        int width = area.getChunkWidth();
        int length = area.getChunkLength();

        int min = Math.min(width, length);
        int templateMinimumSize;

        int totalWeight = 0;
        for (TownTemplate t : templates) {
            templateMinimumSize = t.getMinSize();
            if (min >= templateMinimumSize && isCorrectTerritory(territory.getTerritoryName(), t) && territory.getRemainingClusterValue() > t.getClusterValue()) {
                searchCache.add(t);
                totalWeight += t.getSelectionWeight();
            }
        }
        if (!searchCache.isEmpty() && totalWeight > 0) {
            totalWeight = world.getRandom().nextInt(totalWeight);
            for (TownTemplate t : searchCache) {
                totalWeight -= t.getSelectionWeight();
                if (totalWeight < 0) {
                    selection = t;
                    break;
                }
            }
        }
        searchCache.clear();
        return Optional.ofNullable(selection);
    }

    private boolean isCorrectTerritory(String territoryName, TownTemplate t) {
        return t.getTerritoryName().equals(territoryName) || t.getTerritoryName().isEmpty();
    }

    private boolean isBiomeValid(String biome, TownTemplate t) {
        Set<String> resolvedBiomes = new HashSet<>();
        for (String templateBiome : t.getBiomeList()) {
            resolvedBiomes.add(BiomeEquivalenceRegistry.resolveOrSelf(templateBiome));
        }
        boolean contains = resolvedBiomes.contains(biome);
        boolean wl = t.isBiomeWhiteList();
        return (wl && contains) || (!wl && !contains);
    }

    private boolean isDimensionValid(int dimension, TownTemplate t) {
        return t.getDimensionList().contains(dimension) == t.isDimensionWhiteList();
    }

    public void removeAll() {
        templates.clear();
    }
}
