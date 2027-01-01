package com.skd.warhost.structure.town;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.town.TownTemplate.TownStructureEntry;
import com.skd.warhost.structure.town.TownTemplate.TownWallEntry;
import com.skd.warhost.core.platform.compat.Platform;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class TownTemplateParser {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TownTemplateParser() {
    }

    public static Optional<TownTemplate> parseTemplate(List<String> lines) {
        TownTemplate template = new TownTemplate();
        Iterator<String> it = lines.iterator();
        String line;

        try {
            while (it.hasNext() && (line = it.next()) != null) {
                line = line.toLowerCase(Locale.ENGLISH);
                if (line.startsWith("header:")) {
                    if (!parseHeader(it, template)) {
                        return Optional.empty();
                    }
                } else if (line.startsWith("walls:")) {
                    parseWalls(it, template);
                } else if (line.startsWith("wallpatterns:")) {
                    parseWallPatterns(it, template);
                } else if (line.startsWith("uniquestructures:")) {
                    parseUniqueStructures(it, template);
                } else if (line.startsWith("mainstructures:")) {
                    parseMainStructures(it, template);
                } else if (line.startsWith("housestructures:")) {
                    parseHouseStructures(it, template);
                } else if (line.startsWith("cosmeticstructures:")) {
                    parseCosmetics(it, template);
                } else if (line.startsWith("exteriorstructures:")) {
                    parseExteriorStructures(it, template);
                }
            }
        } catch (RuntimeException e) {
            LOGGER.error("Malformed town template", e);
            return Optional.empty();
        }
        if (template.isValid()) {
            return Optional.of(template);
        }
        return Optional.empty();
    }

    private static boolean parseHeader(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            String[] variableAndValue = line.split("=");
            String variableName = variableAndValue[0].toLowerCase(Locale.ENGLISH);
            if (variableName.startsWith(":endheader")) {
                break;
            } else if (variableName.equals("mods") && variableAndValue.length > 1) {
                if (!areModsLoaded(variableAndValue[1].split(","))) {
                    return false;
                }
            } else if (variableAndValue.length > 1) {
                applyHeaderValue(variableName, variableAndValue[1], template);
            }
        }
        if (template.getRoadFillBlocks().isEmpty()) {
            template.addRoadFillBlock(Blocks.GRAVEL.defaultBlockState());
        }
        return true;
    }

    private static boolean areModsLoaded(String[] mods) {
        for (String mod : mods) {
            String id = mod.trim();
            if (!id.isEmpty() && !"minecraft".equals(id) && !Platform.isModLoaded(id)) {
                return false;
            }
        }
        return true;
    }

    private static void applyHeaderValue(String name, String value, TownTemplate template) {
        switch (name) {
            case "name" -> template.setTownTypeName(value);
            case "minsize" -> template.setMinSize(parseInt(value));
            case "maxsize" -> template.setMaxSize(parseInt(value));
            case "buildingexpansion" -> template.setTownBuildingWidthExpansion(parseInt(value));
            case "selectionweight" -> template.setSelectionWeight(parseInt(value));
            case "clustervalue" -> template.setClusterValue(parseInt(value));
            case "townblocksize" -> template.setTownBlockSize(parseInt(value));
            case "townplotsize" -> template.setTownPlotSize(parseInt(value));
            case "wallstyle" -> template.setWallStyle(parseInt(value));
            case "wallsize" -> template.setWallSize(parseInt(value));
            case "exteriorsize" -> template.setExteriorSize(parseInt(value));
            case "exteriorplotsize" -> template.setExteriorPlotSize(parseInt(value));
            case "interioremptyplotchance" -> template.setInteriorEmtpyPlotChance(parseInt(value));
            case "randomvillagersperchunk" -> template.setRandomVillagersPerChunk(parseFloat(value));
            case "preventnaturalhostilespawns" -> template.setPreventNaturalHostileSpawns(Boolean.parseBoolean(value));
            case "roadblocks" -> parseRoadBlocks(value, template);
            case "biomewhitelist" -> template.setBiomeWhiteList(Boolean.parseBoolean(value));
            case "biomelist" -> template.setBiomeList(parseBiomeList(value));
            case "dimensionwhitelist" -> template.setDimensionWhiteList(Boolean.parseBoolean(value));
            case "dimensionlist" -> template.setDimensionList(parseDimensionList(value));
            case "lamp" -> {
                // Undead town templates use lamp=0 to mean "no lamp".
                if (!"0".equals(value.trim())) {
                    template.setLamp(new TownStructureEntry(value, 1));
                }
            }
            case "biomereplacement" -> {
                ResourceLocation biomeReplacement = ResourceLocation.tryParse(value);
                if (biomeReplacement != null) {
                    template.setBiomeReplacement(biomeReplacement);
                }
            }
            case "territoryname" -> template.setTerritoryName(value);
            default -> {
                // Unknown header entries are ignored, matching the original parser.
            }
        }
    }

    private static void parseRoadBlocks(String value, TownTemplate template) {
        String[] roadFillBlocks = value.split("\\|");
        for (String roadFillBlock : roadFillBlocks) {
            try {
                JsonElement element = JsonParser.parseString(roadFillBlock);
                if (element.isJsonPrimitive()) {
                    template.addRoadFillBlock(BlockStateConverter.convert(element.getAsString(), 0));
                } else {
                    JsonObject state = element.getAsJsonObject();
                    if (!state.has("name")) {
                        continue;
                    }
                    Map<String, String> properties = new java.util.HashMap<>();
                    if (state.has("properties")) {
                        for (Map.Entry<String, JsonElement> property : state.getAsJsonObject("properties").entrySet()) {
                            properties.put(property.getKey(), property.getValue().getAsString());
                        }
                    }
                    template.addRoadFillBlock(BlockStateConverter.convert(state.get("name").getAsString(), properties));
                }
            } catch (RuntimeException e) {
                LOGGER.error("Error parsing roadBlock JSON \"{}\": ", roadFillBlock, e);
            }
        }
    }

    private static void parseUniqueStructures(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":enduniquestructures")) {
                break;
            } else {
                template.getUniqueStructureEntries().add(parseStructureName(line));
            }
        }
    }

    private static void parseMainStructures(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endmainstructures")) {
                break;
            } else {
                template.getMainStructureEntries().add(parseStructureName(line));
            }
        }
    }

    private static void parseHouseStructures(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endhousestructures")) {
                break;
            } else {
                template.getHouseStructureEntries().add(parseStructureWeight(line));
            }
        }
    }

    private static void parseCosmetics(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endcosmeticstructures")) {
                break;
            } else {
                template.getCosmeticEntries().add(parseStructureWeight(line));
            }
        }
    }

    private static void parseExteriorStructures(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endexteriorstructures")) {
                break;
            } else {
                template.getExteriorStructureEntries().add(parseStructureWeight(line));
            }
        }
    }

    private static void parseWalls(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endwalls")) {
                break;
            } else {
                template.addWall(parseWall(line));
            }
        }
    }

    private static void parseWallPatterns(Iterator<String> it, TownTemplate template) {
        String line;
        while (it.hasNext() && (line = it.next()) != null) {
            if (line.toLowerCase(Locale.ENGLISH).startsWith(":endwallpaterns")) {
                break;
            } else {
                String[] bits = line.split(":", -1);
                int size = parseInt(bits[0]);
                template.addWallPattern(size, parseWallPattern(bits[1]));
            }
        }
    }

    private static List<String> parseBiomeList(String line) {
        String[] bits = line.split(",", -1);
        if (bits.length <= 0) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        for (String bit : bits) {
            names.add(bit.toLowerCase(Locale.ENGLISH));
        }
        return names;
    }

    private static List<Integer> parseDimensionList(String line) {
        String[] bits = line.split(",", -1);
        if (bits.length <= 0) {
            return Collections.emptyList();
        }
        List<Integer> dims = new ArrayList<>();
        for (String bit : bits) {
            dims.add(parseInt(bit.toLowerCase(Locale.ENGLISH)));
        }
        return dims;
    }

    private static TownStructureEntry parseStructureName(String line) {
        String[] bits = line.split(":", -1);
        return new TownStructureEntry(bits[0], 0);
    }

    private static TownStructureEntry parseStructureWeight(String line) {
        String[] bits = line.split(":", -1);
        return new TownStructureEntry(bits[0], bits.length > 1 ? parseInt(bits[1]) : 0);
    }

    private static TownWallEntry parseWall(String line) {
        String[] bits = line.split(":", -1);
        return new TownWallEntry(bits[0], bits[1], parseInt(bits[2]), parseInt(bits[3]));
    }

    private static int[] parseWallPattern(String line) {
        String[] bits = line.split("-", -1);
        int[] pattern = new int[bits.length];
        for (int i = 0; i < bits.length; i++) {
            pattern[i] = parseInt(bits[i]);
        }
        return pattern;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static float parseFloat(String value) {
        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
