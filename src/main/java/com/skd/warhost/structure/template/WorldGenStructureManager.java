package com.skd.warhost.structure.template;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.registry.BiomeEquivalenceRegistry;
import com.skd.warhost.structure.registry.BiomeGroupRegistry;
import com.skd.warhost.structure.registry.TerritorySettingRegistry;
import com.skd.warhost.structure.util.CollectionUtils;
import com.skd.warhost.structure.validation.StructureValidator;
import com.skd.warhost.structure.worldgen.BiomeSampler;
import com.skd.warhost.structure.worldgen.Territory;
import com.skd.warhost.structure.worldgen.TerritoryManager;
import com.skd.warhost.structure.worldgen.WorldGenDetailedLogHelper;
import com.skd.warhost.structure.worldgen.stats.ValidationRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.StringJoiner;

public class WorldGenStructureManager {
    public static final String GENERIC_TERRITORY_NAME = "generic";
    private static final Logger LOGGER = LogUtils.getLogger();

    private final HashMap<String, Set<StructureTemplate>> templatesByBiome = new HashMap<>();
    private final HashMap<String, Set<StructureTemplate>> templatesByTerritoryName = new HashMap<>();
    private int registeredWorldGenTemplates;

    /*
     * cached list objects, used for temp searching, as to not allocate new lists for every chunk-generated....
     */
    private final List<StructureEntry> searchCache = new ArrayList<>();
    private final List<StructureTemplate> trimmedPotentialStructures = new ArrayList<>();
    private final HashMap<String, Integer> distancesFound = new HashMap<>();

    public static final WorldGenStructureManager INSTANCE = new WorldGenStructureManager();

    private WorldGenStructureManager() {
    }

    public void clearCachedTemplates() {
        templatesByBiome.clear();
        templatesByTerritoryName.clear();
        registeredWorldGenTemplates = 0;
    }

    public void loadBiomeList(HolderLookup.RegistryLookup<Biome> biomes) {
        templatesByBiome.clear();
        biomes.listElementIds().forEach(key -> templatesByBiome.put(key.location().toString(), new HashSet<>()));
    }

    public void registerWorldGenStructure(StructureTemplate template) {
        StructureValidator validation = template.getValidationSettings();
        Set<String> biomes = resolveBiomes(validation.getBiomeList());
        Set<String> biomeGroupBiomes = new HashSet<>();
        validation.getBiomeGroupList().forEach(biomeGroup -> BiomeGroupRegistry.getGroupBiomes(biomeGroup)
                .forEach(biome -> biomeGroupBiomes.add(BiomeEquivalenceRegistry.resolveOrSelf(biome))));

        String territoryName = validation.getTerritoryName();
        if (territoryName.isEmpty()) {
            territoryName = GENERIC_TERRITORY_NAME;
        }
        Set<StructureTemplate> templates = templatesByTerritoryName.getOrDefault(territoryName, new HashSet<>());
        templates.add(template);
        templatesByTerritoryName.put(territoryName, templates);

        if (validation.isBiomeWhiteList()) {
            whitelistBiomes(template, biomes, biomeGroupBiomes, territoryName);
        } else {
            blacklistBiomes(template, biomes, biomeGroupBiomes, territoryName);
        }
        registeredWorldGenTemplates++;
        boolean hasBiomeRestriction = !biomes.isEmpty() || !validation.getBiomeGroupList().isEmpty();
        if (hasBiomeRestriction && templatesByBiome.values().stream().noneMatch(registered -> registered.contains(template))) {
            LOGGER.warn("World-gen template \"{}\" was not registered in any existing biome (biomes={}, groups={}); "
                            + "it can never be selected.", template.name, biomes, validation.getBiomeGroupList());
        }
    }

    public int getRegisteredWorldGenTemplateCount() {
        return registeredWorldGenTemplates;
    }

    public int getRegisteredBiomeCount() {
        return (int) templatesByBiome.values().stream().filter(registered -> !registered.isEmpty()).count();
    }

    public int getRegisteredTerritoryNameCount() {
        return templatesByTerritoryName.size();
    }

    public void logRegistrationSummary() {
        LOGGER.info("World-gen ready: {} enabled templates registered across {} biomes and {} territory names "
                        + "(spawn protection radius {} blocks)",
                getRegisteredWorldGenTemplateCount(), getRegisteredBiomeCount(), getRegisteredTerritoryNameCount(),
                AWStructureStatics.spawnProtectionRange());
    }

    private Set<String> resolveBiomes(Set<String> biomes) {
        Set<String> resolved = new HashSet<>();
        for (String biome : biomes) {
            resolved.add(BiomeEquivalenceRegistry.resolveOrSelf(biome));
        }
        return resolved;
    }

    private void whitelistBiomes(StructureTemplate template, Set<String> biomes, Set<String> biomeGroupBiomes, String territoryName) {
        addTemplateToBiomes(template, biomeGroupBiomes, b -> true, territoryName);
        addTemplateToBiomes(template, biomes, b -> biomeGroupBiomes.isEmpty() || biomeGroupBiomes.contains(b), territoryName);
    }

    private void addTemplateToBiomes(StructureTemplate template, Set<String> biomeGroupBiomes, java.util.function.Predicate<String> checkBiome, String territoryName) {
        for (String biomeName : biomeGroupBiomes) {
            if (templatesByBiome.containsKey(biomeName) && checkBiome.test(biomeName)) {
                addBiomeTemplate(template, territoryName, biomeName);
            } else if (!templatesByBiome.containsKey(biomeName)) {
                WorldGenDetailedLogHelper.log("Could not locate biome: {} while registering template: {} for world generation.",
                        () -> biomeName, () -> template.name);
            }
        }
    }

    private void addBiomeTemplate(StructureTemplate template, String territoryName, String biomeName) {
        Set<StructureTemplate> templates = templatesByBiome.get(biomeName);
        if (templates != null) {
            templates.add(template);
            TerritoryManager.addTerritoryInBiome(territoryName, biomeName);
        }
    }

    private void blacklistBiomes(StructureTemplate template, Set<String> biomes, Set<String> biomeGroupBiomes, String territoryName) {
        Set<String> biomesBaseList = biomeGroupBiomes.isEmpty() ? templatesByBiome.keySet() : biomeGroupBiomes;
        for (String biome : biomesBaseList) {
            if (!biomes.isEmpty() && biomes.contains(biome)) {
                continue;
            }
            if (templatesByBiome.containsKey(biome)) {
                addBiomeTemplate(template, territoryName, biome);
            }
        }
    }

    public Optional<StructureTemplate> selectTemplateForGeneration(ServerLevel world, Random rng, int x, int y, int z, Direction face, Territory territory) {
        searchCache.clear();
        trimmedPotentialStructures.clear();
        distancesFound.clear();
        StructureMap map = StructureMap.get(world);

        ResourceLocation biomeId = BiomeSampler.getSurfaceBiomeId(world, new BlockPos(x, 1, z));
        String biomeName = biomeId == null ? "" : biomeId.toString();
        Set<StructureTemplate> potentialStructures = new HashSet<>();
        getTerritoryTemplates(territory.getTerritoryName()).ifPresent(potentialStructures::addAll);
        getTerritoryTemplates(GENERIC_TERRITORY_NAME).ifPresent(potentialStructures::addAll);
        Set<StructureTemplate> biomeTemplates = templatesByBiome.getOrDefault(biomeName, Collections.emptySet());
        potentialStructures.removeIf(t -> !biomeTemplates.contains(t));
        if (potentialStructures.isEmpty()) {
            WorldGenDetailedLogHelper.log("No potential structures for biome \"{}\" and territory \"{}\"",
                    () -> biomeName, territory::getTerritoryName);
            return Optional.empty();
        }

        int remainingValueCache = territory.getRemainingClusterValue();

        WorldGenDetailedLogHelper.log("Selecting template at x {} z {} in biome \"{}\" and territory \"{}\" with remaining cluster value of {}",
                () -> x, () -> z, () -> biomeName, territory::getTerritoryName, territory::getRemainingClusterValue);

        int duplicateSearchDistance = 0;
        for (StructureTemplate template : potentialStructures) {
            duplicateSearchDistance = Math.max(duplicateSearchDistance, template.getValidationSettings().getMinDuplicateDistance());
        }

        Collection<StructureEntry> duplicateSearchEntries = map.getEntriesNear(world, x, z, duplicateSearchDistance / 16, false, searchCache);
        for (StructureEntry entry : duplicateSearchEntries) {
            int mx = entry.getBB().getCenterX() - x;
            int mz = entry.getBB().getCenterZ() - z;
            int foundDistance = (int) Mth.sqrt((float) mx * mx + mz * mz);
            if (distancesFound.containsKey(entry.getName())) {
                int dist = distancesFound.get(entry.getName());
                if (foundDistance < dist) {
                    distancesFound.put(entry.getName(), foundDistance);
                }
            } else {
                distancesFound.put(entry.getName(), foundDistance);
            }
        }

        ResourceKey<Level> dim = world.dimension();
        for (StructureTemplate template : potentialStructures)//loop through initial structures, only adding to 2nd list those which meet biome, unique, value, and minDuplicate distance settings
        {
            if (validateTemplate(world, x, y, z, face, map, remainingValueCache, dim, template)) {
                trimmedPotentialStructures.add(template);
            }
        }
        if (trimmedPotentialStructures.isEmpty()) {
            WorldGenDetailedLogHelper.log("All candidate structures were rejected for biome \"{}\" and territory \"{}\"",
                    () -> biomeName, territory::getTerritoryName);
            return Optional.empty();
        }
        StructureTemplate toReturn = CollectionUtils.getWeightedRandomElement(rng, trimmedPotentialStructures, e -> getStructureWeight(x, y, z, territory, e),
                (totalWeight, selected) -> {
                    WorldGenDetailedLogHelper.log("Out of total of {} structures with weight total of {} structure \"{}\" with weight {} was selected",
                            trimmedPotentialStructures::size, () -> totalWeight, () -> selected == null ? "" : selected.name,
                            () -> selected == null ? "" : getStructureWeight(x, y, z, territory, selected));
                    WorldGenDetailedLogHelper.log("Following structures and weights were considered: \n {}",
                            () -> {
                                StringJoiner joiner = new StringJoiner(", ");
                                trimmedPotentialStructures.forEach(structure -> joiner.add(structure.name + ":" + getStructureWeight(x, y, z, territory, structure)));
                                return joiner.toString();
                            });
                    trimmedPotentialStructures.forEach(structure -> WorldGenStatistics.recordStructureConsideredInRandom(
                            structure.name, getStructureWeight(x, y, z, territory, structure), totalWeight,
                            biomeName, territory.getTerritoryName()));
                }
        ).orElse(null);
        distancesFound.clear();
        trimmedPotentialStructures.clear();
        return Optional.ofNullable(toReturn);
    }

    private int getStructureWeight(int x, int y, int z, Territory territory, StructureTemplate e) {
        boolean bigStructure = e.getValidationSettings().getClusterValue() > 50;
        int weight = e.getValidationSettings().getSelectionWeight();
        if (bigStructure) {
            return Math.max(0, (int) (weight - ((territory.getTerritoryCenter().distToCenterSqr(x, y, z) /
                    TerritorySettingRegistry.getMaxTerritoryCenterDistanceSq(territory.getTerritoryName())) * weight)));
        }
        return weight;
    }

    private boolean validateTemplate(ServerLevel world, int x, int y, int z, Direction face, StructureMap map, int remainingValueCache, ResourceKey<Level> dim, StructureTemplate template) {
        StructureValidator settings = template.getValidationSettings();
        boolean dimensionMatch = !settings.isDimensionWhiteList();
        for (ResourceKey<Level> dimTest : settings.getAcceptedDimensions()) {
            if (dimTest.equals(dim)) {
                dimensionMatch = !dimensionMatch;
                break;
            }
        }
        if (!dimensionMatch) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.WRONG_DIMENSION);
            WorldGenDetailedLogHelper.log("Structure \"{}\" is defined for different dimension", () -> template.name);
            return false;
        }
        if (settings.isUnique() && map.isGeneratedUnique(template.name)) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.UNIQUE_ALREADY_GENERATED);
            WorldGenDetailedLogHelper.log("Unique structure \"{}\" already generated", () -> template.name);
            return false;
        }
        if (settings.getClusterValue() > remainingValueCache) {
            WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.TOO_HIGH_CLUSTER_VALUE);
            WorldGenDetailedLogHelper.log("Structure \"{}\" has too high cluster value {}", () -> template.name, () -> template.getValidationSettings().getClusterValue());
            return false;
        }
        if (distancesFound.containsKey(template.name)) {
            int dist = distancesFound.get(template.name);
            if (dist < settings.getMinDuplicateDistance()) {
                WorldGenStatistics.addStructureValidationRejection(template.name, ValidationRejectionReason.DUPLICATE_IN_RANGE);
                WorldGenDetailedLogHelper.log("Structure \"{}\" has duplicate {} blocks away", () -> template.name, () -> dist);
                return false;
            }
        }
        return settings.shouldIncludeForSelection(world, x, y, z, face, template);
    }

    public Optional<Set<StructureTemplate>> getTerritoryTemplates(String territoryName) {
        return Optional.ofNullable(templatesByTerritoryName.get(territoryName));
    }
}
