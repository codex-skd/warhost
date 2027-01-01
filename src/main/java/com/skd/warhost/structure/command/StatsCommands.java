package com.skd.warhost.structure.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.worldgen.TerritoryManager;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import com.skd.warhost.core.platform.compat.Platform;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Port of the original {@code /awstructure stats} command tree.
 */
public final class StatsCommands {
    private static final Logger LOGGER = LogUtils.getLogger();

    private StatsCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("stats")
                .executes(ctx -> {
                    ctx.getSource().sendFailure(Component.translatable("command.aw.structure.stats.usage"));
                    return 0;
                })
                .then(Commands.literal("start")
                        .executes(ctx -> {
                            WorldGenStatistics.startCollectingStatistics();
                            sendToChat(ctx.getSource(), Component.translatable("command.aw.structure.stats.started"));
                            return 1;
                        }))
                .then(Commands.literal("stop")
                        .executes(ctx -> {
                            WorldGenStatistics.stopCollectingStatistics();
                            sendToChat(ctx.getSource(), Component.translatable("command.aw.structure.stats.stopped"));
                            return 1;
                        }))
                .then(Commands.literal("clear")
                        .executes(ctx -> {
                            WorldGenStatistics.clearStatistics();
                            sendToChat(ctx.getSource(), Component.translatable("command.aw.structure.stats.cleared"));
                            return 1;
                        }))
                .then(Commands.literal("structures")
                        .executes(ctx -> {
                            Path file = getStatsDirectory().resolve("structures.txt");
                            exportStructureStats(file);
                            sendToChat(ctx.getSource(), Component.translatable("command.aw.structure.stats.exported",
                                    file.toAbsolutePath().toString()));
                            return 1;
                        }))
                .then(Commands.literal("territories")
                        .executes(ctx -> {
                            Path file = getStatsDirectory().resolve("territories.txt");
                            exportTerritoryStats(file);
                            sendToChat(ctx.getSource(), Component.translatable("command.aw.structure.stats.exported",
                                    file.toAbsolutePath().toString()));
                            return 1;
                        }))
                .then(Commands.literal("structure")
                        .then(Commands.argument("structureName", StringArgumentType.string())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(StructureTemplateManager.getNames(), builder))
                                .executes(ctx -> {
                                    printStructureStats(ctx.getSource(),
                                            StringArgumentType.getString(ctx, "structureName"));
                                    return 1;
                                })))
                .then(Commands.literal("territory")
                        .then(Commands.argument("territoryName", StringArgumentType.string())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(TerritoryManager.getTerritoryNames(), builder))
                                .executes(ctx -> {
                                    printTerritoryStats(ctx.getSource(),
                                            StringArgumentType.getString(ctx, "territoryName"));
                                    return 1;
                                })));
    }

    private static Path getStatsDirectory() {
        return Platform.configDir().resolve("warhost").resolve("structures").resolve("stats");
    }

    private static void exportTerritoryStats(Path file) {
        List<String> rows = new ArrayList<>();
        for (WorldGenStatistics.TerritoryRecord territoryRecord : WorldGenStatistics.getTerritories().stream()
                .sorted((rec1, rec2) -> Integer.compare(rec2.getTimesGenerated(), rec1.getTimesGenerated())).collect(Collectors.toList())) {
            rows.addAll(getTerritoryReport(territoryRecord));
            rows.add("");
        }
        exportToFile(file, rows);
    }

    private static void exportStructureStats(Path file) {
        List<String> rows = new ArrayList<>();
        for (WorldGenStatistics.StructureRecord structureRecord : WorldGenStatistics.getStructures().stream()
                .sorted((rec1, rec2) -> Integer.compare(rec2.getTimesGenerated(), rec1.getTimesGenerated())).collect(Collectors.toList())) {
            rows.addAll(getStructureReport(structureRecord));
            rows.add("");
        }
        exportToFile(file, rows);
    }

    private static void exportToFile(Path file, List<String> rows) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, rows, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Error exporting file: {}", file.toAbsolutePath(), e);
        }
    }

    private static void printTerritoryStats(CommandSourceStack source, String territoryName) {
        Optional<WorldGenStatistics.TerritoryRecord> territory = WorldGenStatistics.getTerritory(territoryName);
        if (territory.isPresent()) {
            getTerritoryReport(territory.get()).forEach(row -> sendToChat(source, Component.literal(row)));
        } else {
            sendToChat(source, Component.translatable("command.aw.structure.stats.no_territory", territoryName));
        }
    }

    private static void printStructureStats(CommandSourceStack source, String structureName) {
        Optional<WorldGenStatistics.StructureRecord> structure = WorldGenStatistics.getStructure(structureName);
        if (structure.isPresent()) {
            getStructureReport(structure.get()).forEach(row -> sendToChat(source, Component.literal(row)));
        } else {
            sendToChat(source, Component.translatable("command.aw.structure.stats.no_structure", structureName));
        }
    }

    private static List<String> getStructureReport(WorldGenStatistics.StructureRecord structureRecord) {
        String header = "Worldgen statistics for \"" + structureRecord.getName() + "\"";
        List<String> rows = new ArrayList<>();
        rows.add(repeat('-', header.length() + 1));
        rows.add(header);
        rows.add(repeat('-', header.length() + 1));
        rows.add("Number of times generated: " + structureRecord.getTimesGenerated());
        rows.add("Number of times considered in random: " + structureRecord.getTimesConsideredInRandom());
        rows.addAll(getCollectionStats("Biome generation chances:", structureRecord.getBiomeChances(), entry ->
                String.format("%1$4s x %2$s | average chance: %3$.1f%%", entry.getValue().getNumberOfGenerations(), entry.getKey(), entry.getValue().getAverageChance() * 100)
        ));
        rows.addAll(getCollectionStats("Generated in biomes: ", structureRecord.getBiomeGenerations()));
        rows.addAll(getCollectionStats("Territory generation chances:", structureRecord.getTerritoryChances(), entry ->
                String.format("%1$4s x %2$s | average chance: %3$.1f%%", entry.getValue().getNumberOfGenerations(), entry.getKey(), entry.getValue().getAverageChance() * 100)
        ));
        rows.addAll(getCollectionStats("Generated in territories: ", structureRecord.getTerritoryGenerations()));
        rows.addAll(getCollectionStats("Failed template validation for reasons: ", structureRecord.getValidationRejectionReasons()));
        rows.addAll(getCollectionStats("Failed placement in world for reasons: ", structureRecord.getPlacementRejectionReasons()));
        return rows;
    }

    private static List<String> getTerritoryReport(WorldGenStatistics.TerritoryRecord territoryRecord) {
        String header = "Worldgen statistics for territory \"" + territoryRecord.getName() + "\"";
        List<String> rows = new ArrayList<>();
        rows.add(repeat('-', header.length() + 1));
        rows.add(header);
        rows.add(repeat('-', header.length() + 1));
        rows.add("Biomes generates in / expands into: " + TerritoryManager.getTerritoryBiomes(territoryRecord.getName())
                .map(biomes -> biomes.stream().map(Object::toString).collect(Collectors.joining(","))).orElse(""));
        rows.add("Number of times generated: " + territoryRecord.getTimesGenerated());
        rows.add(String.format("Average territory cluster value: %.1f", territoryRecord.getAverageClusterValue()));
        rows.addAll(getCollectionStats("Generated in biomes: ", territoryRecord.getBiomeGenerations(),
                entry -> String.format("%1$4s x %2$s | average cluster value: %3$.1f | chance to start generating in biome: %4$.1f%%", entry.getValue(), entry.getKey(),
                        territoryRecord.getAverageBiomeClusterValue(entry.getKey()),
                        TerritoryManager.getTerritoryChanceInBiome(territoryRecord.getName(), entry.getKey()) * 100)
        ));
        return rows;
    }

    private static <T> List<String> getCollectionStats(String header, Map<T, Integer> collection) {
        return getCollectionStats(header, collection, entry -> String.format("%1$4s x %2$s", entry.getValue(), entry.getKey()));
    }

    private static <K, V> List<String> getCollectionStats(String header, Map<K, V> collection, Function<Map.Entry<K, V>, String> getEntryStat) {
        List<String> ret = new ArrayList<>();
        ret.add(header);
        for (Map.Entry<K, V> entry : collection.entrySet()) {
            ret.add(getEntryStat.apply(entry));
        }
        return ret;
    }

    private static String repeat(char character, int count) {
        return String.valueOf(character).repeat(Math.max(0, count));
    }

    private static void sendToChat(CommandSourceStack source, Component message) {
        source.sendSuccess(() -> message, false);
    }
}
