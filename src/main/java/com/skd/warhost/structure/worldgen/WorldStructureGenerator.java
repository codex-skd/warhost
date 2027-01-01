package com.skd.warhost.structure.worldgen;

import com.skd.warhost.structure.template.build.StructureBuilderWorldGen;
import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.registry.TerritorySettingRegistry;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.WorldGenStructureManager;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.stats.PlacementRejectionReason;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.level.ChunkEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Random;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldStructureGenerator {

    public static final WorldStructureGenerator INSTANCE = new WorldStructureGenerator();
    public static final Direction[] HORIZONTALS = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};

    private static final int MAX_DISTANCE_WITHIN_CLUSTER = 150;

    private final Random rng;
    private boolean debugTerritoryBorders = false;

    private WorldStructureGenerator() {
        rng = new Random();
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.isNewChunk()) {
            return;
        }
        if (!AWStructureStatics.enableWorldGen() || !AWStructureStatics.enableStructureGeneration()) {
            return;
        }
        ChunkPos pos = event.getChunk().getPos();
        // ChunkEvent.Load can fire before the chunk reaches ChunkStatus.FULL, so do not touch the
        // level here. The territory/probability check and the placement run from the server tick queue.
        WorldGenTickHandler.INSTANCE.addChunkForGeneration(level, pos.x, pos.z);
    }

    public void generate(ServerLevel level, int chunkX, int chunkZ) {
        Optional<Territory> maybeTerritory = TerritoryManager.getTerritory(chunkX, chunkZ, level);
        if (maybeTerritory.isEmpty()) {
            WorldGenStatistics.recordTerritoryMissing();
            return;
        }
        Territory territory = maybeTerritory.get();
        WorldGenStatistics.recordTerritoryFound();
        if (debugTerritoryBorders) {
            generateTerritoryBorders(chunkX, chunkZ, level, territory.getTerritoryId());
        }
        BlockPos spawn = level.getSharedSpawnPos();
        // 1.12 BlockPos.distanceSq(double,double,double) measures from the block center.
        double dx = (double) chunkX * 16 - (spawn.getX() + 0.5D);
        double dz = (double) chunkZ * 16 - (spawn.getZ() + 0.5D);
        double distSq = dx * dx + dz * dz;
        if (AWStructureStatics.withinProtectionRange(distSq)) {
            WorldGenStatistics.recordProtectionRangeSkip();
            return;
        }
        if (rng.nextFloat() < (AWStructureStatics.randomGenerationChance()
                * TerritorySettingRegistry.getTerritorySettings(territory.getTerritoryName()).getStructureGenerationChanceMultiplier())) {
            WorldGenStatistics.recordRollPassed();
            generateAt(chunkX, chunkZ, level);
        }
    }

    void generateAt(int chunkX, int chunkZ, ServerLevel level) {
        long t1 = System.currentTimeMillis();
        long seed = (((long) chunkX) << 32) | (((long) chunkZ) & 0xffffffffL);
        rng.setSeed(seed);
        int x = chunkX * 16 + rng.nextInt(16);
        int z = chunkZ * 16 + rng.nextInt(16);
        // The tick queue only reaches this point for a ChunkStatus.FULL chunk, so getBlockState
        // below cannot trigger a synchronous chunk load.
        int targetY = getTargetY(level, x, z, false);
        if (targetY < 0) {
            WorldGenStatistics.recordTargetYFailure();
            WorldGenDetailedLogHelper.log("No target Y found for structure placement at {}, {}", () -> x, () -> z);
            return;
        }
        int y = targetY + 1;

        TerritoryManager.getTerritory(chunkX, chunkZ, level).ifPresent(territory -> {
            Direction face = HORIZONTALS[rng.nextInt(4)];
            level.getProfiler().push("AWTemplateSelection");
            Optional<StructureTemplate> t = WorldGenStructureManager.INSTANCE.selectTemplateForGeneration(level, rng, x, y, z, face, territory);
            level.getProfiler().pop();
            WorldGenDetailedLogHelper.log("Template selection took: {} ms.", () -> System.currentTimeMillis() - t1);
            if (t.isEmpty()) {
                WorldGenStatistics.recordNoTemplateSelected();
                return;
            }
            StructureTemplate template = t.get();
            StructureMap map = StructureMap.get(level);

            level.getProfiler().push("AWTemplateGeneration");
            if (attemptStructureGenerationAt(level, new BlockPos(x, y, z), face, template, map)) {
                territory.addClusterValue(template.getValidationSettings().getClusterValue());
                WorldGenDetailedLogHelper.log("Generated structure: {} at {}, {}, {}, time: {}ms", () -> template.name, () -> x, () -> y, () -> z, () -> System.currentTimeMillis() - t1);
            }
            level.getProfiler().pop();
        });
    }

    private void generateTerritoryBorders(int chunkX, int chunkZ, ServerLevel level, String territoryId) {
        ITerritoryData territoryData = TerritoryData.get(level);
        if (territoryData.isDifferentTerritory(territoryId, chunkX - 1, chunkZ)) {
            for (int z = chunkZ * 16 + 1; z < (chunkZ * 16 + 15); z++) {
                int x = chunkX * 16 + 1;
                level.setBlock(new BlockPos(x, WorldStructureGenerator.getTargetY(level, x, z, false), z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
            }
        }

        if (territoryData.isDifferentTerritory(territoryId, chunkX + 1, chunkZ)) {
            for (int z = chunkZ * 16 + 1; z < (chunkZ * 16 + 15); z++) {
                int x = chunkX * 16 + 14;
                level.setBlock(new BlockPos(x, WorldStructureGenerator.getTargetY(level, x, z, false), z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
            }
        }

        if (territoryData.isDifferentTerritory(territoryId, chunkX, chunkZ - 1)) {
            for (int x = chunkX * 16 + 1; x < (chunkX * 16 + 15); x++) {
                int z = chunkZ * 16 + 1;
                level.setBlock(new BlockPos(x, WorldStructureGenerator.getTargetY(level, x, z, false), z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
            }
        }

        if (territoryData.isDifferentTerritory(territoryId, chunkX, chunkZ + 1)) {
            for (int x = chunkX * 16 + 1; x < (chunkX * 16 + 15); x++) {
                int z = chunkZ * 16 + 14;
                level.setBlock(new BlockPos(x, WorldStructureGenerator.getTargetY(level, x, z, false), z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
            }
        }
    }

    public static int getTargetY(Level level, int x, int z, boolean skipWater) {
        return getTargetY(level, x, z, skipWater, level.getMaxBuildHeight());
    }

    public static int getTargetY(Level level, int x, int z, boolean skipWater, int startAtY) {
        int minY = level.getMinBuildHeight();
        for (int y = Math.min(startAtY, level.getMaxBuildHeight() - 1); y >= minY; y--) {
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (AWStructureStatics.isSkippable(state) || skipWater && state.is(Blocks.WATER)) {
                continue;
            }
            return y;
        }
        return -1;
    }

    public static void sprinkleSnow(Level level, StructureBB bb, int border) {
        BlockPos p1 = bb.min.offset(-border, 0, -border);
        BlockPos p2 = bb.max.offset(border, 0, border);
        for (int x = p1.getX(); x <= p2.getX(); x++) {
            for (int z = p1.getZ(); z <= p2.getZ(); z++) {
                int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 1, z)).getY() - 1;
                BlockPos pos = new BlockPos(x, y, z);
                if (p2.getY() >= y && y > level.getMinBuildHeight()
                        && level.getBiome(pos.above()).value().shouldSnow(level, pos.above())) {
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.isFaceSturdy(level, pos, Direction.UP)) {
                        level.setBlock(pos.above(), Blocks.SNOW.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    public static int getStepNumber(int x, int z, int minX, int maxX, int minZ, int maxZ) {
        int steps = 0;
        if (x < minX - 1) {
            steps += (minX - 1) - x;
        } else if (x > maxX + 1) {
            steps += x - (maxX + 1);
        }
        if (z < minZ - 1) {
            steps += (minZ - 1) - z;
        } else if (z > maxZ + 1) {
            steps += z - (maxZ + 1);
        }
        return steps;
    }

    private boolean attemptStructureGenerationAt(ServerLevel level, BlockPos pos, Direction face, StructureTemplate template, StructureMap map) {
        long t1 = System.currentTimeMillis();
        int prevY = pos.getY();
        StructureBB bb = new StructureBB(pos, face, template.getSize(), template.getOffset());
        int y = template.getValidationSettings().getAdjustedSpawnY(level, pos.getX(), pos.getY(), pos.getZ(), face, template, bb);
        pos = new BlockPos(pos.getX(), y, pos.getZ());
        bb.min = bb.min.offset(0, y - prevY, 0);
        bb.max = bb.max.offset(0, y - prevY, 0);
        int xs = bb.getXSize();
        int zs = bb.getZSize();
        int size = ((Math.max(xs, zs)) / 16) + 3;
        if (!checkOtherStructureCrossAndCloseness(level, pos, map, bb, size, template.getValidationSettings().getBorderSize())) {
            WorldGenStatistics.addStructurePlacementRejection(template.name, PlacementRejectionReason.STRUCTURE_BB_OVERLAP);
            WorldGenDetailedLogHelper.log("Structure \"{}\" failed placement, because its bounding box {} intersects an existing structure", () -> template.name, () -> bb);
            return false;
        }

        TownMap townMap = TownMap.get(level);
        if (townMap.intersectsWithTown(bb)) {
            WorldGenStatistics.addStructurePlacementRejection(template.name, PlacementRejectionReason.TOWN_BB_OVERLAP);
            WorldGenDetailedLogHelper.log("Structure \"{}\" failed placement, because its bounding box {} intersects an existing town", () -> template.name, () -> bb);
            return false;
        }
        if (template.getValidationSettings().validatePlacement(level, pos.getX(), pos.getY(), pos.getZ(), face, template, bb)) {
            WorldGenStatistics.addStructureGeneratedInfo(template.name, level, pos);
            WorldGenDetailedLogHelper.log("Validation took: {} ms", () -> System.currentTimeMillis() - t1);
            generateStructureAt(level, pos, face, template, map);
            return true;
        }
        return false;
    }

    private boolean checkOtherStructureCrossAndCloseness(ServerLevel level, BlockPos pos, StructureMap map, StructureBB bb, int size, int borderSize) {
        Collection<StructureEntry> bbCheckList = map.getEntriesNear(level, pos.getX(), pos.getZ(), size, true, new ArrayList<>());
        double maxDistance = 0;
        StructureBB bbWithBorder = new StructureBB(bb.min, bb.max).expand(borderSize, 0, borderSize);
        for (StructureEntry entry : bbCheckList) {
            if (bbWithBorder.intersects(entry.getBB())) {
                return false;
            }
            double distance = bb.getDistanceTo(entry.getBB());
            if (distance < MAX_DISTANCE_WITHIN_CLUSTER && distance > maxDistance) {
                maxDistance = distance;
            }
        }
        return !(maxDistance > 30 && level.getRandom().nextFloat() * (MAX_DISTANCE_WITHIN_CLUSTER - maxDistance) > 30);
    }

    private void generateStructureAt(ServerLevel level, BlockPos pos, Direction face, StructureTemplate template, StructureMap map) {
        map.setGeneratedAt(level, pos.getX(), pos.getZ(), new StructureEntry(pos.getX(), pos.getY(), pos.getZ(), face, template), template.getValidationSettings().isUnique());
        WorldGenTickHandler.INSTANCE.addStructureForGeneration(new StructureBuilderWorldGen(level, template, face, pos));
    }
}
