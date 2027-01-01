package com.skd.warhost.structure.worldgen.stats;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.worldgen.BiomeSampler;
import com.skd.warhost.structure.worldgen.Territory;
import com.skd.warhost.structure.worldgen.TerritoryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Thread-safe port of the original world-gen statistics. The original per-template records are
 * kept, plus the pipeline counters needed to explain why no structure is being generated.
 */
public final class WorldGenStatistics {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SUMMARY_INTERVAL = 200;

    private WorldGenStatistics() {
    }

    private static final Map<String, TerritoryRecord> territories = new ConcurrentSkipListMap<>();
    private static final Map<String, StructureRecord> structures = new ConcurrentSkipListMap<>();
    private static volatile boolean collectWorldGenStats = true;

    private static final LongAdder ticketsProcessed = new LongAdder();
    private static final LongAdder ticketsDiscarded = new LongAdder();
    private static final LongAdder ticketsRetried = new LongAdder();
    private static final LongAdder territoriesFound = new LongAdder();
    private static final LongAdder territoriesMissing = new LongAdder();
    private static final LongAdder protectionRangeSkips = new LongAdder();
    private static final LongAdder rollsPassed = new LongAdder();
    private static final LongAdder targetYFailures = new LongAdder();
    private static final LongAdder noTemplateSelected = new LongAdder();
    private static final LongAdder structuresGenerated = new LongAdder();
    private static final LongAdder townsGenerated = new LongAdder();
    private static final Map<PlacementRejectionReason, LongAdder> placementRejections = new ConcurrentHashMap<>();
    private static final Map<ValidationRejectionReason, LongAdder> validationRejections = new ConcurrentHashMap<>();
    private static final AtomicLong nextSummaryAt = new AtomicLong(SUMMARY_INTERVAL);

    public static void startCollectingStatistics() {
        collectWorldGenStats = true;
    }

    public static void stopCollectingStatistics() {
        collectWorldGenStats = false;
    }

    public static void clearStatistics() {
        territories.clear();
        structures.clear();
        ticketsProcessed.reset();
        ticketsDiscarded.reset();
        ticketsRetried.reset();
        territoriesFound.reset();
        territoriesMissing.reset();
        protectionRangeSkips.reset();
        rollsPassed.reset();
        targetYFailures.reset();
        noTemplateSelected.reset();
        structuresGenerated.reset();
        townsGenerated.reset();
        placementRejections.clear();
        validationRejections.clear();
        nextSummaryAt.set(SUMMARY_INTERVAL);
    }

    public static Optional<StructureRecord> getStructure(String structureName) {
        return Optional.ofNullable(structures.get(structureName));
    }

    public static Optional<TerritoryRecord> getTerritory(String territoryName) {
        return Optional.ofNullable(territories.get(territoryName));
    }

    public static Collection<StructureRecord> getStructures() {
        return structures.values();
    }

    public static Collection<TerritoryRecord> getTerritories() {
        return territories.values();
    }

    public static void addTerritoryInfo(String territoryName, String biomeName, double clusterValue) {
        if (!collectWorldGenStats) {
            return;
        }
        TerritoryRecord territoryRecord = territories.computeIfAbsent(territoryName, TerritoryRecord::new);
        territoryRecord.addBiomeGen(biomeName);
        territoryRecord.addClusterValue(biomeName, (float) clusterValue);
        territoryRecord.incrementTimesGenerated();
    }

    public static void addStructurePlacementRejection(String structureName, PlacementRejectionReason placementRejectionReason) {
        placementRejections.computeIfAbsent(placementRejectionReason, reason -> new LongAdder()).increment();
        if (!collectWorldGenStats) {
            return;
        }
        getStructureRecord(structureName).addPlacementRejectionReason(placementRejectionReason);
    }

    public static void addStructureValidationRejection(String structureName, ValidationRejectionReason validationRejectionReason) {
        validationRejections.computeIfAbsent(validationRejectionReason, reason -> new LongAdder()).increment();
        if (!collectWorldGenStats) {
            return;
        }
        getStructureRecord(structureName).addValidationRejectionReason(validationRejectionReason);
    }

    public static void recordStructureConsideredInRandom(String structureName, int weight, int totalWeight,
            String biomeName, String territoryName) {
        if (!collectWorldGenStats) {
            return;
        }
        getStructureRecord(structureName).incrementTimesConsideredInRandom(biomeName, territoryName,
                totalWeight <= 0 || weight == 0 ? 0 : (float) weight / totalWeight);
    }

    public static void addStructureGeneratedInfo(String structureName, Level level, BlockPos pos) {
        structuresGenerated.increment();
        if (!collectWorldGenStats) {
            return;
        }
        StructureRecord structureRecord = getStructureRecord(structureName);
        structureRecord.incrementTimesGenerated();
        if (level instanceof ServerLevel serverLevel) {
            String biomeName = String.valueOf(BiomeSampler.getSurfaceBiomeId(serverLevel, pos));
            structureRecord.addBiomeGen(biomeName);
            TerritoryManager.getTerritory(pos.getX() >> 4, pos.getZ() >> 4, serverLevel)
                    .map(Territory::getTerritoryName)
                    .ifPresent(structureRecord::addTerritoryGen);
        }
    }

    public static void recordChunkTicketProcessed() {
        ticketsProcessed.increment();
        maybeLogSummary();
    }

    public static void recordChunkTicketRetried() {
        ticketsRetried.increment();
    }

    public static void recordChunkTicketDiscarded() {
        ticketsDiscarded.increment();
    }

    public static void recordTerritoryFound() {
        territoriesFound.increment();
    }

    public static void recordTerritoryMissing() {
        territoriesMissing.increment();
    }

    public static void recordProtectionRangeSkip() {
        protectionRangeSkips.increment();
    }

    public static void recordRollPassed() {
        rollsPassed.increment();
    }

    public static void recordTargetYFailure() {
        targetYFailures.increment();
    }

    public static void recordNoTemplateSelected() {
        noTemplateSelected.increment();
    }

    public static void recordTownGenerated(String townName, ServerLevel level, BlockPos pos) {
        townsGenerated.increment();
    }

    public static long getTownsGenerated() {
        return townsGenerated.sum();
    }

    private static void maybeLogSummary() {
        long processed = ticketsProcessed.sum();
        long next = nextSummaryAt.get();
        if (processed >= next && nextSummaryAt.compareAndSet(next, next + SUMMARY_INTERVAL)) {
            logSummary("World-gen tickets");
        }
    }

    /** One extra line on shutdown so tests with fewer than 200 tickets still get a verdict. */
    public static void logFinalSummary() {
        logSummary("World-gen final tickets");
    }

    private static void logSummary(String label) {
        LOGGER.info(label + ": processed={}, retried={}, discarded={}, territoryFound={}, noTerritory={}, "
                        + "protectionSkips={}, rollPassed={}, targetYFailures={}, noTemplateSelected={}, generated={}, towns={}, "
                        + "placement={}, validation={}",
                ticketsProcessed.sum(), ticketsRetried.sum(), ticketsDiscarded.sum(), territoriesFound.sum(),
                territoriesMissing.sum(), protectionRangeSkips.sum(), rollsPassed.sum(), targetYFailures.sum(),
                noTemplateSelected.sum(), structuresGenerated.sum(), townsGenerated.sum(),
                formatPlacementRejections(), formatValidationRejections());
    }

    private static String formatPlacementRejections() {
        StringBuilder builder = new StringBuilder("{");
        PlacementRejectionReason[] values = PlacementRejectionReason.values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(values[i]).append('=')
                    .append(placementRejections.getOrDefault(values[i], new LongAdder()).sum());
        }
        return builder.append('}').toString();
    }

    private static String formatValidationRejections() {
        StringBuilder builder = new StringBuilder("{");
        ValidationRejectionReason[] values = ValidationRejectionReason.values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(values[i]).append('=')
                    .append(validationRejections.getOrDefault(values[i], new LongAdder()).sum());
        }
        return builder.append('}').toString();
    }

    private static StructureRecord getStructureRecord(String structureName) {
        return structures.computeIfAbsent(structureName, StructureRecord::new);
    }

    private static void incrementMapKey(Map<String, Integer> map, String key) {
        map.merge(key, 1, Integer::sum);
    }

    public static class TerritoryRecord {
        private final String name;
        private int timesGenerated;
        private final Map<String, Integer> biomeGenerations = new TreeMap<>();
        private final Map<String, Float> biomeTotalClusterValues = new TreeMap<>();
        private float totalClusterValue;

        TerritoryRecord(String name) {
            this.name = name;
        }

        synchronized void addBiomeGen(String biomeName) {
            incrementMapKey(biomeGenerations, biomeName);
        }

        synchronized void incrementTimesGenerated() {
            timesGenerated++;
        }

        synchronized void addClusterValue(String biomeName, float clusterValue) {
            biomeTotalClusterValues.merge(biomeName, clusterValue, Float::sum);
            totalClusterValue += clusterValue;
        }

        public synchronized String getName() {
            return name;
        }

        public synchronized int getTimesGenerated() {
            return timesGenerated;
        }

        public synchronized Map<String, Integer> getBiomeGenerations() {
            return Collections.unmodifiableMap(new TreeMap<>(biomeGenerations));
        }

        public synchronized float getAverageBiomeClusterValue(String biomeName) {
            Integer generations = biomeGenerations.get(biomeName);
            if (generations == null || generations == 0) {
                return 0;
            }
            return biomeTotalClusterValues.getOrDefault(biomeName, 0f) / generations;
        }

        public synchronized float getAverageClusterValue() {
            return timesGenerated == 0 ? 0 : totalClusterValue / timesGenerated;
        }
    }

    public static class StructureRecord {
        private final String name;
        private int timesGenerated;
        private int timesConsideredInRandom;
        private float totalChance;

        private final Map<String, Integer> biomeGenerations = new TreeMap<>();
        private final Map<String, GenerationChance> biomeChances = new TreeMap<>();
        private final Map<String, Integer> territoryGenerations = new TreeMap<>();
        private final Map<String, GenerationChance> territoryChances = new TreeMap<>();
        private final Map<ValidationRejectionReason, Integer> validationRejectionReasons = new TreeMap<>();
        private final Map<PlacementRejectionReason, Integer> placementRejectionReasons = new TreeMap<>();

        StructureRecord(String structureName) {
            name = structureName;
        }

        synchronized void incrementTimesGenerated() {
            timesGenerated++;
        }

        synchronized void incrementTimesConsideredInRandom(String biomeName, String territoryName, float chance) {
            timesConsideredInRandom++;
            totalChance += chance;
            biomeChances.computeIfAbsent(biomeName, key -> new GenerationChance()).addChance(chance);
            territoryChances.computeIfAbsent(territoryName, key -> new GenerationChance()).addChance(chance);
        }

        synchronized void addBiomeGen(String biomeName) {
            incrementMapKey(biomeGenerations, biomeName);
        }

        synchronized void addTerritoryGen(String territoryName) {
            incrementMapKey(territoryGenerations, territoryName);
        }

        synchronized void addValidationRejectionReason(ValidationRejectionReason validationRejectionReason) {
            validationRejectionReasons.merge(validationRejectionReason, 1, Integer::sum);
        }

        synchronized void addPlacementRejectionReason(PlacementRejectionReason placementRejectionReason) {
            placementRejectionReasons.merge(placementRejectionReason, 1, Integer::sum);
        }

        public synchronized String getName() {
            return name;
        }

        public synchronized int getTimesGenerated() {
            return timesGenerated;
        }

        public synchronized int getTimesConsideredInRandom() {
            return timesConsideredInRandom;
        }

        public synchronized float getAverageChance() {
            return timesConsideredInRandom == 0 ? 0 : totalChance / timesConsideredInRandom;
        }

        public synchronized Map<String, Integer> getBiomeGenerations() {
            return Collections.unmodifiableMap(new TreeMap<>(biomeGenerations));
        }

        public synchronized Map<String, GenerationChance> getBiomeChances() {
            return Collections.unmodifiableMap(new TreeMap<>(biomeChances));
        }

        public synchronized Map<String, Integer> getTerritoryGenerations() {
            return Collections.unmodifiableMap(new TreeMap<>(territoryGenerations));
        }

        public synchronized Map<String, GenerationChance> getTerritoryChances() {
            return Collections.unmodifiableMap(new TreeMap<>(territoryChances));
        }

        public synchronized Map<ValidationRejectionReason, Integer> getValidationRejectionReasons() {
            return Collections.unmodifiableMap(new TreeMap<>(validationRejectionReasons));
        }

        public synchronized Map<PlacementRejectionReason, Integer> getPlacementRejectionReasons() {
            return Collections.unmodifiableMap(new TreeMap<>(placementRejectionReasons));
        }

        public static class GenerationChance {
            private float totalChance;
            private int numberOfGenerations;

            synchronized GenerationChance addChance(float chance) {
                totalChance += chance;
                numberOfGenerations++;
                return this;
            }

            public synchronized int getNumberOfGenerations() {
                return numberOfGenerations;
            }

            public synchronized float getAverageChance() {
                return numberOfGenerations == 0 ? 0 : totalChance / numberOfGenerations;
            }
        }
    }
}
