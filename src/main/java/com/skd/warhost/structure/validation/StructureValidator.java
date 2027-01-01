package com.skd.warhost.structure.validation;

import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.WorldGenDetailedLogHelper;
import com.skd.warhost.structure.worldgen.stats.PlacementRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class StructureValidator {
    private static final int CLEAR_TREE_MAX_BORDER_DISTANCE = 10;

    private final StructureValidationType validationType;
    private boolean riverBiomeChecked = false;
    private boolean canSpawnInRiverBiome = false;

    private boolean survival;
    private boolean worldGenEnabled;
    private boolean unique;
    private boolean preserveBlocks;
    private boolean preventNaturalHostileSpawns;
    private boolean biomeWhiteList = true;
    private boolean dimensionWhiteList = true;
    private boolean blockSwap;
    private int selectionWeight = 1;
    private int clusterValue = 1;
    private int minDuplicateDistance = 1;
    private int maxLeveling;
    private int maxFill;
    private int borderSize;
    private int minGenerationHeight;
    private int maxGenerationHeight = 255;
    private int minGenerationDepth;
    private int maxGenerationDepth;
    private int minOverfill;
    private int minFlyingHeight;
    private int minWaterDepth;
    private int maxWaterDepth;
    private String territoryName = "";
    private String structureAuthor = "";
    private String biomeReplacement = "";
    private Set<String> biomeList = new HashSet<>();
    private Set<String> biomeGroupList = new HashSet<>();
    private ResourceKey<Level>[] acceptedDimensions = emptyDimensions();

    @SuppressWarnings("unchecked")
    private static ResourceKey<Level>[] emptyDimensions() {
        return new ResourceKey[0];
    }

    protected StructureValidator(StructureValidationType validationType) {
        this.validationType = validationType;
    }

    public final String getName() {
        return validationType.getName();
    }

    public final StructureValidationType getValidationType() {
        return validationType;
    }

    public static StructureValidator parseValidator(Map<String, String> validationData) {
        String typeName = "ground";
        if (validationData != null) {
            typeName = validationData.getOrDefault("type", "ground").toLowerCase(Locale.ROOT);
        }
        StructureValidator validator = StructureValidationType.fromName(typeName).createValidator();
        if (validationData != null) {
            validator.parseSettings(validationData);
        }
        // Defaulting templates to whitelist overworld if no dimension list was provided.
        if (validator.acceptedDimensions.length == 0) {
            validator.dimensionWhiteList = true;
            validator.acceptedDimensions = new ResourceKey[]{Level.OVERWORLD};
        }
        return validator;
    }

    private void parseSettings(Map<String, String> data) {
        survival = parseBool(data.get("survival"), survival);
        worldGenEnabled = parseBool(data.get("worldGenEnabled"), worldGenEnabled);
        unique = parseBool(data.get("unique"), unique);
        preserveBlocks = parseBool(data.get("preserveBlocks"), preserveBlocks);
        preventNaturalHostileSpawns = parseBool(data.get("preventNaturalHostileSpawns"), preventNaturalHostileSpawns);
        biomeWhiteList = parseBool(data.get("biomeWhiteList"), biomeWhiteList);
        dimensionWhiteList = parseBool(data.get("dimensionWhiteList"), dimensionWhiteList);
        blockSwap = parseBool(data.get("blockSwap"), blockSwap);
        selectionWeight = parseInt(data.get("selectionWeight"), selectionWeight);
        clusterValue = parseInt(data.get("clusterValue"), clusterValue);
        minDuplicateDistance = parseInt(data.get("minDuplicateDistance"), minDuplicateDistance);
        maxLeveling = parseInt(data.get("leveling"), maxLeveling);
        maxFill = parseInt(data.get("fill"), maxFill);
        borderSize = parseInt(data.get("border"), borderSize);
        minGenerationHeight = parseInt(data.get("minGenerationHeight"), minGenerationHeight);
        maxGenerationHeight = parseInt(data.get("maxGenerationHeight"), maxGenerationHeight);
        minGenerationDepth = parseInt(data.get("minGenDepth"), minGenerationDepth);
        maxGenerationDepth = parseInt(data.get("maxGenDepth"), maxGenerationDepth);
        minOverfill = parseInt(data.get("minOverfill"), minOverfill);
        minFlyingHeight = parseInt(data.get("minFlyingHeight"), minFlyingHeight);
        minWaterDepth = parseInt(data.get("minWaterDepth"), minWaterDepth);
        maxWaterDepth = parseInt(data.get("maxWaterDepth"), maxWaterDepth);
        territoryName = parseString(data.get("territoryName"), territoryName);
        structureAuthor = parseString(data.get("structureAuthor"), structureAuthor);
        biomeReplacement = parseString(data.get("biomeReplacement"), biomeReplacement);
        biomeList = parseStringSet(data.get("biomeList"));
        biomeGroupList = parseStringSet(data.get("biomeGroupList"));
        acceptedDimensions = parseDimensionSet(data.get("dimensionList"));
    }

    private static boolean parseBool(String value, boolean defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }

    private static int parseInt(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static String parseString(String value, String defaultValue) {
        return value == null ? defaultValue : value.trim();
    }

    private static Set<String> parseStringSet(String value) {
        if (value == null || value.isEmpty()) {
            return new HashSet<>();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<Level>[] parseDimensionSet(String value) {
        if (value == null || value.isEmpty()) {
            return emptyDimensions();
        }
        return (ResourceKey<Level>[]) Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .mapToInt(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return Integer.MIN_VALUE;
                    }
                })
                .filter(i -> i != Integer.MIN_VALUE)
                .mapToObj(StructureValidator::dimensionKey)
                .toArray(ResourceKey[]::new);
    }

    private static ResourceKey<Level> dimensionKey(int dim) {
        return switch (dim) {
            case -1 -> Level.NETHER;
            case 1 -> Level.END;
            default -> Level.OVERWORLD;
        };
    }

    public boolean isSurvival() {
        return survival;
    }

    public boolean isWorldGenEnabled() {
        return worldGenEnabled;
    }

    public boolean isUnique() {
        return unique;
    }

    public boolean isPreserveBlocks() {
        return preserveBlocks;
    }

    public boolean shouldPreventHostileSpawns() {
        return preventNaturalHostileSpawns;
    }

    public boolean isBiomeWhiteList() {
        return biomeWhiteList;
    }

    public boolean isDimensionWhiteList() {
        return dimensionWhiteList;
    }

    public boolean isBlockSwap() {
        return blockSwap;
    }

    public int getSelectionWeight() {
        return selectionWeight;
    }

    public int getClusterValue() {
        return clusterValue;
    }

    public int getMinDuplicateDistance() {
        return minDuplicateDistance;
    }

    public int getMaxLeveling() {
        return maxLeveling;
    }

    public int getMaxFill() {
        return maxFill;
    }

    public int getBorderSize() {
        return borderSize;
    }

    public int getMinGenerationHeight() {
        return minGenerationHeight;
    }

    public int getMaxGenerationHeight() {
        return maxGenerationHeight;
    }

    public int getMinGenerationDepth() {
        return minGenerationDepth;
    }

    public int getMaxGenerationDepth() {
        return maxGenerationDepth;
    }

    public int getMinOverfill() {
        return minOverfill;
    }

    public int getMinFlyingHeight() {
        return minFlyingHeight;
    }

    public int getMinWaterDepth() {
        return minWaterDepth;
    }

    public int getMaxWaterDepth() {
        return maxWaterDepth;
    }

    protected final void setMinWaterDepthProperty(int depth) {
        minWaterDepth = depth;
    }

    protected final void setMaxWaterDepthProperty(int depth) {
        maxWaterDepth = depth;
    }

    public String getTerritoryName() {
        return territoryName;
    }

    public String getStructureAuthor() {
        return structureAuthor;
    }

    public String getBiomeReplacement() {
        return biomeReplacement;
    }

    public Set<String> getBiomeList() {
        return biomeList;
    }

    public Set<String> getBiomeGroupList() {
        return biomeGroupList;
    }

    public ResourceKey<Level>[] getAcceptedDimensions() {
        return acceptedDimensions;
    }

    public final StructureValidator setDefaults(StructureTemplate template) {
        setDefaultSettings(template);
        return this;
    }

    protected void setDefaultSettings(StructureTemplate template) {
    }

    /*
     * Should this template be included for selection for generation? Only block placement is
     * checked here; dimension/biome/cluster value/etc have already been checked.
     */
    public abstract boolean shouldIncludeForSelection(Level level, int x, int y, int z, Direction face, StructureTemplate template);

    /*
     * If the template is selected, get the adjusted spawn Y level for the input position.
     */
    public int getAdjustedSpawnY(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb) {
        return y;
    }

    public abstract boolean validatePlacement(Level level, int x, int y, int z, Direction face, StructureTemplate template, StructureBB bb);

    public abstract void preGeneration(Level level, BlockPos pos, Direction face, StructureTemplate template, StructureBB bb);

    public void postGeneration(Level level, BlockPos origin, StructureBB bb, StructureTemplate template) {
    }

    /*
     * Called from the world-gen builder whenever a '0' rule is detected in the template.
     */
    public void handleClearAction(Level level, BlockPos pos, StructureTemplate template, StructureBB bb) {
        if (isPreserveBlocks()) {
            return;
        }

        BlockState state = ValidationHelper.getBlockState(level, pos);
        if (state == null || state.isAir()) {
            return;
        }
        if (ValidationHelper.isLog(state)) {
            TreeClearHelper.clearTree(level, pos,
                    bb.min.offset(-CLEAR_TREE_MAX_BORDER_DISTANCE, 0, -CLEAR_TREE_MAX_BORDER_DISTANCE),
                    bb.max.offset(CLEAR_TREE_MAX_BORDER_DISTANCE, 0, CLEAR_TREE_MAX_BORDER_DISTANCE));
            return;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
    }

    //*********************************************** UTILITY METHODS *************************************************//

    boolean validateBorderBlocks(Level level, StructureBB bb, int minY, int maxY, boolean skipWater) {
        int bx;
        int bz;
        int borderSize = getBorderSize();

        for (bx = bb.min.getX() - borderSize; bx <= bb.max.getX() + borderSize; bx++) {
            bz = bb.min.getZ() - borderSize;
            if (!validateBlockHeightTypeAndBiome(level, bx, bz, minY, maxY, skipWater)) {
                return false;
            }
            bz = bb.max.getZ() + borderSize;
            if (!validateBlockHeightTypeAndBiome(level, bx, bz, minY, maxY, skipWater)) {
                return false;
            }
        }
        for (bz = bb.min.getZ() - borderSize + 1; bz <= bb.max.getZ() + borderSize - 1; bz++) {
            bx = bb.min.getX() - borderSize;
            if (!validateBlockHeightTypeAndBiome(level, bx, bz, minY, maxY, skipWater)) {
                return false;
            }
            bx = bb.max.getX() + borderSize;
            if (!validateBlockHeightTypeAndBiome(level, bx, bz, minY, maxY, skipWater)) {
                return false;
            }
        }
        return true;
    }

    private boolean canSpawnInRiverBiome(Level level) {
        if (!riverBiomeChecked) {
            canSpawnInRiverBiome = false;
            if (isBiomeWhiteList()) {
                Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);
                for (String name : biomeList) {
                    ResourceLocation id = ResourceLocation.tryParse(name);
                    if (id == null) {
                        continue;
                    }
                    Optional<Holder.Reference<Biome>> biome = registry.getHolder(ResourceKey.create(Registries.BIOME, id));
                    if (biome.isPresent() && biome.get().is(BiomeTags.IS_RIVER)) {
                        canSpawnInRiverBiome = true;
                        break;
                    }
                }
            }
            riverBiomeChecked = true;
        }

        return canSpawnInRiverBiome;
    }

    /*
     * Validates both top block height and block type for the input position and settings.
     */
    boolean validateBlockHeightAndType(Level level, int x, int z, int min, int max, boolean skipWater, Predicate<BlockState> isValidState) {
        return validateBlockType(level, x, validateBlockHeight(level, x, z, min, max, skipWater), z, isValidState);
    }

    private boolean validateBlockHeightTypeAndBiome(Level level, int x, int z, int min, int max, boolean skipWater, Predicate<BlockState> isValidState) {
        if (!canSpawnInRiverBiome(level) && ValidationHelper.isRiverBiome(level, x, z)) {
            WorldGenDetailedLogHelper.log("Rejected for placement into river biome at {}", () -> new BlockPos(x, 1, z));
            return false;
        }

        return validateBlockHeightAndType(level, x, z, min, max, skipWater, isValidState);
    }

    boolean validateBlockHeightTypeAndBiome(Level level, int x, int z, int min, int max, boolean skipWater) {
        return validateBlockHeightTypeAndBiome(level, x, z, min, max, skipWater, AWStructureStatics::isValidTargetBlock);
    }

    /*
     * Validates top block height at X,Z is >= min and <= max (inclusive).
     * Returns topFoundY or -1 if not within range.
     */
    private int validateBlockHeight(Level level, int x, int z, int minimumAcceptableY, int maximumAcceptableY, boolean skipWater) {
        int topFilledY = ValidationHelper.getTargetY(level, x, z, skipWater);
        if (topFilledY == ValidationHelper.UNLOADED_Y || topFilledY < minimumAcceptableY || topFilledY > maximumAcceptableY) {
            WorldGenDetailedLogHelper.log("Rejected for leveling or depth test. foundY {} min {} max {} at: x {} y {} z {}",
                    () -> topFilledY, () -> minimumAcceptableY, () -> maximumAcceptableY, () -> x, () -> topFilledY, () -> z);
            return ValidationHelper.UNLOADED_Y;
        }
        return topFilledY;
    }

    /*
     * Validates the target block at x,y,z is one of the input valid blocks.
     */
    private boolean validateBlockType(Level level, int x, int y, int z, Predicate<BlockState> isValidState) {
        if (y == ValidationHelper.UNLOADED_Y || y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
            return false;
        }
        if (!ValidationHelper.isChunkLoaded(level, x, z)) {
            return false;
        }
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        if (!isValidState.test(state)) {
            WorldGenDetailedLogHelper.log("Rejected because of invalid target block \"{}\" at: x {} y {} z {} ",
                    () -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()), () -> x, () -> y, () -> z);
            return false;
        }
        return true;
    }

    /*
     * Returns the lowest acceptable Y level for a filled block for the input template and BB.
     */
    int getMinY(StructureTemplate template, StructureBB bb) {
        int minY = bb.min.getY() - getMaxFill() - 1;
        if (getBorderSize() > 0) {
            minY += template.getOffset().getY();
        }
        return minY;
    }

    /*
     * Returns the highest acceptable Y level for a filled block for the input template and BB.
     */
    int getMaxY(StructureTemplate template, StructureBB bb) {
        return bb.min.getY() + template.getOffset().getY() + getMaxLeveling();
    }

    private int getMaxFillY(StructureTemplate template, StructureBB bb) {
        return getMinY(template, bb) + getMaxFill();
    }

    private void borderLeveling(Level level, int x, int z, StructureTemplate template, StructureBB bb) {
        if (getMaxLeveling() <= 0) {
            return;
        }
        int topFilledY = ValidationHelper.getTargetY(level, x, z, true);
        if (topFilledY == ValidationHelper.UNLOADED_Y || topFilledY < level.getMinBuildHeight()) {
            return;
        }
        int step = com.skd.warhost.structure.worldgen.WorldStructureGenerator.getStepNumber(x, z, bb.min.getX(), bb.max.getX(), bb.min.getZ(), bb.max.getZ());
        int fillY = bb.min.getY() + template.getOffset().getY() + step;
        for (int y = fillY; y <= topFilledY; y++) {
            handleClearAction(level, new BlockPos(x, y, z), template, bb);
        }
        BlockState fillBlock = ValidationHelper.getTopBlockState(level, x, z);
        int y = fillY - 1;
        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight() || !ValidationHelper.isChunkLoaded(level, x, z)) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!state.isAir() && !ValidationHelper.isWaterMaterial(state) && !AWStructureStatics.isSkippable(state)) {
            level.setBlock(pos, fillBlock, 2);
        }
    }

    private void borderFill(Level level, int x, int z, StructureTemplate template, StructureBB bb) {
        if (getMaxFill() <= 0) {
            return;
        }
        if (!ValidationHelper.isChunkLoaded(level, x, z)) {
            return;
        }
        int maxFillY = getMaxFillY(template, bb);
        int step = com.skd.warhost.structure.worldgen.WorldStructureGenerator.getStepNumber(x, z, bb.min.getX(), bb.max.getX(), bb.min.getZ(), bb.max.getZ());
        maxFillY -= step;
        BlockState fillBlock = ValidationHelper.getTopBlockState(level, x, z);
        for (int y = Math.min(maxFillY, level.getMaxBuildHeight() - 1); y > level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (AWStructureStatics.isSkippable(state) || ValidationHelper.isWater(state)) {
                level.setBlock(pos, fillBlock, 2);
            }
        }
    }

    private void underFill(Level level, int x, int z, StructureBB bb) {
        int topFilledY = ValidationHelper.getTargetY(level, x, z, true);
        if (topFilledY == ValidationHelper.UNLOADED_Y || topFilledY < level.getMinBuildHeight()) {
            return;
        }
        BlockState fillBlock = ValidationHelper.getTopBlockState(level, x, z);
        for (int y = topFilledY; y <= bb.min.getY() - 1; y++) {
            level.setBlock(new BlockPos(x, y, z), fillBlock, 2);
        }
    }

    void prePlacementUnderfill(Level level, StructureBB bb) {
        int bx;
        int bz;
        for (bx = bb.min.getX(); bx <= bb.max.getX(); bx++) {
            for (bz = bb.min.getZ(); bz <= bb.max.getZ(); bz++) {
                underFill(level, bx, bz, bb);
            }
        }
    }

    void prePlacementBorder(Level level, StructureTemplate template, StructureBB bb) {
        int borderSize = getBorderSize();
        if (borderSize <= 0) {
            return;
        }
        int bx;
        int bz;
        for (bx = bb.min.getX() - borderSize; bx <= bb.max.getX() + borderSize; bx++) {
            for (bz = bb.max.getZ() + borderSize; bz > bb.max.getZ(); bz--) {
                borderLeveling(level, bx, bz, template, bb);
                borderFill(level, bx, bz, template, bb);
            }
            for (bz = bb.min.getZ() - borderSize; bz < bb.min.getZ(); bz++) {
                borderLeveling(level, bx, bz, template, bb);
                borderFill(level, bx, bz, template, bb);
            }
        }
        for (bz = bb.min.getZ(); bz <= bb.max.getZ(); bz++) {
            for (bx = bb.min.getX() - borderSize; bx < bb.min.getX(); bx++) {
                borderLeveling(level, bx, bz, template, bb);
                borderFill(level, bx, bz, template, bb);
            }
            for (bx = bb.max.getX() + borderSize; bx > bb.max.getX(); bx--) {
                borderLeveling(level, bx, bz, template, bb);
                borderFill(level, bx, bz, template, bb);
            }
        }
    }

    /*
     * Non-blocking chunk guard for validators; a missing neighbour is rejected with a counted reason.
     */
    boolean isValidationAreaLoaded(Level level, StructureBB bb, int border, String templateName) {
        if (!ValidationHelper.isAreaLoaded(level, bb.min.getX() - border, bb.min.getZ() - border, bb.max.getX() + border, bb.max.getZ() + border)) {
            WorldGenStatistics.addStructurePlacementRejection(templateName, PlacementRejectionReason.CHUNK_NOT_LOADED);
            return false;
        }
        return true;
    }
}
