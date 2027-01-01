package com.skd.warhost.structure.town;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.StringJoiner;

public final class TownTemplate {
    private static final Logger LOGGER = LogUtils.getLogger();
    /**
     * Typo spellings that shipped in the original town templates. The intended template exists
     * under the corrected name in the same pack, so resolve it instead of dropping the entry.
     */
    private static final HashMap<String, String> TEMPLATE_NAME_ALIASES = new HashMap<>();

    static {
        TEMPLATE_NAME_ALIASES.put("EmpireCityGenWatchCommandersTower", "EmpireCityGenWatchCommanderTower");
        TEMPLATE_NAME_ALIASES.put("EmpireCityWallBallstaeWallTower", "EmpireCityWallBallistaeWallTower");
        TEMPLATE_NAME_ALIASES.put("EmpireTownStockBarn", "EmpireTownGenStockBarn");
        TEMPLATE_NAME_ALIASES.put("NoggTownGenRuinedHouse", "NoggRuinedHouse");
        TEMPLATE_NAME_ALIASES.put("NorskaTownGenCraftsmanGlasWorker", "NorskaTownGenCraftsmanGlassWorker");
        TEMPLATE_NAME_ALIASES.put("SmingolTownGenLargeInvasionForce", "NoggTownGenSmingolLargeInvasionForce");
    }

    private String townTypeName = "";

    private boolean biomeWhiteList = false;
    private List<String> biomeList = new ArrayList<>();

    private boolean dimensionWhiteList;
    private List<Integer> dimensionList = new ArrayList<>();

    private int minSize = 3;
    private int maxSize = 9;

    private int selectionWeight = 0;

    private int clusterValue = 0;

    private int townBlockSize = 0;
    private int townPlotSize = 0;
    private int townBuildingWidthExpansion = 0;

    private List<BlockState> roadFillBlocks = new ArrayList<>();

    private int wallStyle = 0;
    private int wallSize = 0;

    private int exteriorSize = 0;
    private int exteriorPlotSize = 0;

    private int interiorEmtpyPlotChance = 0;

    private float randomVillagersPerChunk = 0;

    private final HashMap<Integer, TownWallEntry> wallsByID = new HashMap<>();
    private final HashMap<Integer, int[]> wallPatterns = new HashMap<>();

    private int cornersTotalWeight;
    private final List<TownWallEntry> cornerWalls = new ArrayList<>();

    private int gatesCenterTotalWeight;
    private final List<TownWallEntry> gateCenterWalls = new ArrayList<>();

    private int gatesLeftTotalWeight;
    private final List<TownWallEntry> gateLeftWalls = new ArrayList<>();

    private int gatesRightTotalWeight;
    private final List<TownWallEntry> gateRightWalls = new ArrayList<>();

    private int wallTotalWeights;
    private final List<TownWallEntry> walls = new ArrayList<>();

    private TownStructureEntry lamp;
    private final List<TownStructureEntry> uniqueStructureEntries = new ArrayList<>();
    private final List<TownStructureEntry> mainStructureEntries = new ArrayList<>();
    private final List<TownStructureEntry> houseStructureEntries = new ArrayList<>();
    private final List<TownStructureEntry> cosmeticStructureEntries = new ArrayList<>();
    private final List<TownStructureEntry> exteriorStructureEntries = new ArrayList<>();
    private boolean preventNaturalHostileSpawns = false;
    private ResourceLocation biomeReplacement = null;
    private String territoryName = "";

    public void setTownTypeName(String townTypeName) {
        this.townTypeName = townTypeName;
    }

    public String getTownTypeName() {
        return townTypeName;
    }

    public boolean isBiomeWhiteList() {
        return biomeWhiteList;
    }

    public void setBiomeWhiteList(boolean biomeWhiteList) {
        this.biomeWhiteList = biomeWhiteList;
    }

    public List<String> getBiomeList() {
        return biomeList;
    }

    public void setBiomeList(List<String> biomes) {
        this.biomeList = biomes;
    }

    public boolean isDimensionWhiteList() {
        return dimensionWhiteList;
    }

    public void setDimensionWhiteList(boolean dimensionWhiteList) {
        this.dimensionWhiteList = dimensionWhiteList;
    }

    public List<Integer> getDimensionList() {
        return dimensionList;
    }

    public void setDimensionList(List<Integer> dimensions) {
        this.dimensionList = dimensions;
    }

    public List<TownStructureEntry> getUniqueStructureEntries() {
        return uniqueStructureEntries;
    }

    public List<TownStructureEntry> getMainStructureEntries() {
        return mainStructureEntries;
    }

    public List<TownStructureEntry> getHouseStructureEntries() {
        return houseStructureEntries;
    }

    public List<TownStructureEntry> getExteriorStructureEntries() {
        return exteriorStructureEntries;
    }

    public List<TownStructureEntry> getCosmeticEntries() {
        return cosmeticStructureEntries;
    }

    public int getMinSize() {
        return minSize;
    }

    public void setMinSize(int minSize) {
        this.minSize = minSize;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public void setTownBuildingWidthExpansion(int townBuildingWidthExpansion) {
        this.townBuildingWidthExpansion = townBuildingWidthExpansion;
    }

    public int getTownBuildingWidthExpansion() {
        return townBuildingWidthExpansion;
    }

    public int getSelectionWeight() {
        return selectionWeight;
    }

    public void setSelectionWeight(int selectionWeight) {
        this.selectionWeight = selectionWeight;
    }

    public int getClusterValue() {
        return clusterValue;
    }

    public void setClusterValue(int clusterValue) {
        this.clusterValue = clusterValue;
    }

    public Optional<TownStructureEntry> getLamp() {
        return Optional.ofNullable(lamp);
    }

    public void setLamp(TownStructureEntry lamp) {
        this.lamp = lamp;
    }

    public int getExteriorSize() {
        return exteriorSize;
    }

    public void setExteriorSize(int exteriorSize) {
        this.exteriorSize = exteriorSize;
    }

    public void setExteriorPlotSize(int exteriorPlotSize) {
        this.exteriorPlotSize = exteriorPlotSize;
    }

    public int getInteriorEmtpyPlotChance() {
        return interiorEmtpyPlotChance;
    }

    public void setInteriorEmtpyPlotChance(int interiorEmtpyPlotChance) {
        this.interiorEmtpyPlotChance = interiorEmtpyPlotChance;
    }

    public int[] getWallPattern(int size) {
        return wallPatterns.get(size);
    }

    public int getWallStyle() {
        return wallStyle;
    }

    public int getWallSize() {
        return wallSize;
    }

    public void setWallStyle(int wallStyle) {
        this.wallStyle = wallStyle;
    }

    public void setWallSize(int wallSize) {
        this.wallSize = wallSize;
    }

    public void addWallPattern(int size, int[] pattern) {
        wallPatterns.put(size, pattern);
    }

    public void addWall(TownWallEntry e) {
        wallsByID.put(e.id, e);
        if (e.typeName.equalsIgnoreCase("wall")) {
            walls.add(e);
            wallTotalWeights += e.weight;
        } else if (e.typeName.equalsIgnoreCase("corner")) {
            cornerWalls.add(e);
            cornersTotalWeight += e.weight;
        } else if (e.typeName.equalsIgnoreCase("gate")) {
            gateCenterWalls.add(e);
            gatesCenterTotalWeight += e.weight;
        } else if (e.typeName.equalsIgnoreCase("lgate")) {
            gateLeftWalls.add(e);
            gatesLeftTotalWeight += e.weight;
        } else if (e.typeName.equalsIgnoreCase("rgate")) {
            gateRightWalls.add(e);
            gatesRightTotalWeight += e.weight;
        }
    }

    public int getTownBlockSize() {
        return townBlockSize;
    }

    public int getTownPlotSize() {
        return townPlotSize;
    }

    public void setTownBlockSize(int townBlockSize) {
        this.townBlockSize = townBlockSize;
    }

    public void setTownPlotSize(int townPlotSize) {
        this.townPlotSize = townPlotSize;
    }

    public float getRandomVillagersPerChunk() {
        return randomVillagersPerChunk;
    }

    public void setRandomVillagersPerChunk(float randomVillagersPerChunk) {
        this.randomVillagersPerChunk = randomVillagersPerChunk;
    }

    public TownWallEntry getWall(int id) {
        return wallsByID.get(id);
    }

    public String getRandomWeightedWall(Random rng) {
        return getRandomWeightedWallPiece(rng, walls, wallTotalWeights);
    }

    public String getRandomWeightedCorner(Random rng) {
        return getRandomWeightedWallPiece(rng, cornerWalls, cornersTotalWeight);
    }

    public String getRandomWeightedGate(Random rng) {
        return getRandomWeightedWallPiece(rng, gateCenterWalls, gatesCenterTotalWeight);
    }

    public String getRandomWeightedGateLeft(Random rng) {
        return getRandomWeightedWallPiece(rng, gateLeftWalls, gatesLeftTotalWeight);
    }

    public String getRandomWeightedGateRight(Random rng) {
        return getRandomWeightedWallPiece(rng, gateRightWalls, gatesRightTotalWeight);
    }

    private static String getRandomWeightedWallPiece(Random rng, List<TownWallEntry> list, int totalWeight) {
        int roll = rng.nextInt(totalWeight);
        for (TownWallEntry e : list) {
            roll -= e.weight;
            if (roll < 0) {
                return e.templateName;
            }
        }
        throw new IllegalArgumentException("Getting random wall from empty list of walls. Such list shouldn't have been loaded at all.");
    }

    public void validateStructureEntries() {
        validateStructureList(uniqueStructureEntries);
        validateStructureList(mainStructureEntries);
        validateStructureList(houseStructureEntries);
        validateStructureList(cosmeticStructureEntries);
        validateStructureList(exteriorStructureEntries);
        Optional<TownStructureEntry> e = getLamp();
        if (e.isPresent()) {
            String resolved = resolveTemplateName(e.get().templateName);
            if (resolved == null) {
                LOGGER.warn("Lamp template {} is not present in the template pack", e.get().templateName);
            } else {
                e.get().templateName = resolved;
            }
        }
        wallTotalWeights = validateWallList(walls, wallTotalWeights);
        cornersTotalWeight = validateWallList(cornerWalls, cornersTotalWeight);
        gatesCenterTotalWeight = validateWallList(gateCenterWalls, gatesCenterTotalWeight);
        gatesLeftTotalWeight = validateWallList(gateLeftWalls, gatesLeftTotalWeight);
        gatesRightTotalWeight = validateWallList(gateRightWalls, gatesRightTotalWeight);
    }

    private void validateStructureList(Collection<TownStructureEntry> entries) {
        Iterator<TownStructureEntry> it = entries.iterator();
        TownStructureEntry e;
        while (it.hasNext() && (e = it.next()) != null) {
            String resolved = resolveTemplateName(e.templateName);
            if (resolved == null) {
                LOGGER.warn("Structure template {} for town {} is not present in the original template pack",
                        e.templateName, townTypeName);
                it.remove();
            } else {
                e.templateName = resolved;
            }
        }
    }

    private int validateWallList(Collection<TownWallEntry> entries, int originalWeight) {
        Iterator<TownWallEntry> it = entries.iterator();
        TownWallEntry e;
        while (it.hasNext() && (e = it.next()) != null) {
            String resolved = resolveTemplateName(e.templateName);
            if (resolved == null) {
                LOGGER.warn("Structure template {} for town {} is not present in the original template pack",
                        e.templateName, townTypeName);
                it.remove();
                originalWeight -= e.weight;
            } else {
                e.templateName = resolved;
            }
        }
        return originalWeight;
    }

    private static String resolveTemplateName(String name) {
        if (StructureTemplateManager.get(name) != null) {
            return name;
        }
        String alias = TEMPLATE_NAME_ALIASES.get(name);
        if (alias != null && StructureTemplateManager.get(alias) != null) {
            return alias;
        }
        return null;
    }

    public boolean isValid() {
        List<String> missingWallTypes = new ArrayList<>();
        if (wallStyle > 0 && cornerWalls.isEmpty()) {
            missingWallTypes.add("corner");
        }
        if (wallStyle > 1) {
            if (walls.isEmpty()) {
                missingWallTypes.add("wall");
            }
            if (gateCenterWalls.isEmpty()) {
                missingWallTypes.add("gate");
            }
            if (gateLeftWalls.isEmpty()) {
                missingWallTypes.add("lgate");
            }
            if (gateRightWalls.isEmpty()) {
                missingWallTypes.add("rgate");
            }
        }

        if (!missingWallTypes.isEmpty()) {
            StringJoiner missingTypes = new StringJoiner(", ");
            missingWallTypes.forEach(missingTypes::add);
            LOGGER.error("Town template of: {} is missing {} wall types for specified wall style of: {}", townTypeName, missingTypes, wallStyle);
            return false;
        }

        return townTypeName != null && !townTypeName.isEmpty();
    }

    public List<BlockState> getRoadFillBlocks() {
        return roadFillBlocks;
    }

    public void addRoadFillBlock(BlockState state) {
        roadFillBlocks.add(state);
    }

    public void setPreventNaturalHostileSpawns(boolean preventNaturalHostileSpawns) {
        this.preventNaturalHostileSpawns = preventNaturalHostileSpawns;
    }

    public boolean shouldPreventNaturalHostileSpawns() {
        return preventNaturalHostileSpawns;
    }

    public void setBiomeReplacement(ResourceLocation biomeReplacement) {
        this.biomeReplacement = biomeReplacement;
    }

    public Optional<ResourceLocation> getBiomeReplacement() {
        return Optional.ofNullable(biomeReplacement);
    }

    public void setTerritoryName(String territoryName) {
        this.territoryName = territoryName.trim();
    }

    public String getTerritoryName() {
        return territoryName;
    }

    public static final class TownStructureEntry {
        String templateName;
        int min;

        public TownStructureEntry(String name, int min) {
            this.templateName = name;
            this.min = min;
        }

        @Override
        public String toString() {
            return "[Town Structure: " + templateName + " :: " + min + "]";
        }
    }

    public static final class TownWallEntry {
        String templateName;
        private String typeName;
        private int weight;
        private int id;

        public TownWallEntry(String name, String type, int id, int weight) {
            this.templateName = name;
            this.typeName = type;
            this.id = id;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "[Town Wall: " + typeName + " :: " + id + " :: " + templateName + "]";
        }
    }

}
