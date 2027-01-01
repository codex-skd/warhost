package com.skd.warhost.structure.town;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.town.TownTemplate.TownStructureEntry;
import com.skd.warhost.structure.worldgen.WorldGenTickHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TownGenerator {

    public final TownTemplate template;
    public final ServerLevel world;
    public final Random rng;
    public final PseudoNonRepeatingIntRandom nonRepeatingRng;
    final StructureBB maximalBounds;
    final StructureBB exteriorBounds;
    final StructureBB wallsBounds;
    final StructureBB townBounds;
    final TownPartQuadrant[] quadrants = new TownPartQuadrant[4];
    final TownPartQuadrant[] externalQuadrants = new TownPartQuadrant[8];
    final List<StructureTemplate> uniqueTemplatesToGenerate = new ArrayList<>();
    final List<StructureTemplate> mainTemplatesToGenerate = new ArrayList<>();
    final List<StructureTemplate> houseTemplatesToGenerate = new ArrayList<>();
    final List<StructureTemplate> cosmeticTemplatesToGenerate = new ArrayList<>();
    final List<StructureTemplate> exteriorTemplatesToGenerate = new ArrayList<>();
    final List<BlockPos> structureDoors = new ArrayList<>();

    TownGenerator(ServerLevel world, TownBoundingArea area, TownTemplate template) {
        this.world = world;
        this.template = template;
        long seed = (area.getCenterX() << 16) | area.getCenterZ();
        rng = new Random(seed);
        nonRepeatingRng = new PseudoNonRepeatingIntRandom(seed);

        int y1 = Math.max(area.getSurfaceY() + 1, world.getMinBuildHeight());
        int y2 = Math.min(y1 + 20, world.getMaxBuildHeight() - 1);

        area.wallSize = template.getWallSize();
        area.exteriorSize = template.getExteriorSize();

        maximalBounds = new StructureBB(area.getBlockMinX(), y1, area.getBlockMinZ(), area.getBlockMaxX(), y2, area.getBlockMaxZ());
        exteriorBounds = new StructureBB(area.getExteriorMinX(), y1, area.getExteriorMinZ(), area.getExteriorMaxX(), y2, area.getExteriorMaxZ());
        wallsBounds = new StructureBB(area.getWallMinX(), y1, area.getWallMinZ(), area.getWallMaxX(), y2, area.getWallMaxZ());
        townBounds = new StructureBB(area.getTownMinX(), y1, area.getTownMinZ(), area.getTownMaxX(), y2, area.getTownMaxZ());
    }

    public void generate() {
        determineStructuresToGenerate();
        changeBiome(exteriorBounds);
        TownGeneratorBorders.generateBorders(world, exteriorBounds);
        TownGeneratorBorders.levelTownArea(world, exteriorBounds);

        generateGrid();
        TownGeneratorWalls.generateWalls(world, this, template, rng);
        WorldGenTickHandler.INSTANCE.addStructureGenCallback(new WorldGenTickHandler.StructureTicket() {
            @Override
            public void call() {
                generateRoads();
                TownGeneratorStructures.generateStructures(TownGenerator.this);
            }

            @Override
            public int getBlocksToGenerate() {
                return 100;
            }
        });
    }

    private void changeBiome(StructureBB bb) {
        // 1.21 has no per-block biome mutation API; biome replacement is intentionally skipped.
    }

    void generateVillagers() {
        float villagers = template.getRandomVillagersPerChunk();
        if (villagers > 0) {
            int wholeVillagersPerChunk = 0;
            while (villagers > 1) {
                wholeVillagersPerChunk++;
                villagers--;
            }

            int x = townBounds.min.getX();
            int y = townBounds.min.getY();
            int z = townBounds.min.getZ();

            for (int bx = x; bx < x + townBounds.getXSize(); bx += 16) {
                for (int bz = z; bz < z + townBounds.getZSize(); bz += 16) {
                    for (int i = 0; i < wholeVillagersPerChunk; i++) {
                        spawnVillager(bx, y, bz);
                    }
                    if (rng.nextFloat() < villagers) {
                        spawnVillager(bx, y, bz);
                    }
                }
            }
        }
    }

    private void spawnVillager(int minX, int y, int minZ) {
        Villager villager = EntityType.VILLAGER.create(world);
        if (villager == null) {
            return;
        }
        BlockPos pos = new BlockPos(minX, y, minZ);
        villager.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
        for (int i = 0; i < 10; i++) {
            int x = minX + rng.nextInt(16);
            int z = minZ + rng.nextInt(16);
            pos = new BlockPos(x, y, z);
            if (world.getBlockState(pos).isAir() && world.getBlockState(pos.above()).isAir()
                    && world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), net.minecraft.core.Direction.UP)) {
                villager.moveTo(x + 0.5d, y, z + 0.5d);
                world.addFreshEntity(villager);
                return;
            }
        }
    }

    private void determineStructuresToGenerate() {
        for (TownStructureEntry e : template.getUniqueStructureEntries()) {
            StructureTemplate template = StructureTemplateManager.get(e.templateName);
            if (template != null) {
                uniqueTemplatesToGenerate.add(template);
            }
        }

        for (TownStructureEntry e : template.getMainStructureEntries()) {
            StructureTemplate template = StructureTemplateManager.get(e.templateName);
            if (template != null) {
                mainTemplatesToGenerate.add(template);
            }
        }

        for (TownStructureEntry e : template.getHouseStructureEntries()) {
            StructureTemplate template = StructureTemplateManager.get(e.templateName);
            if (template != null) {
                for (int i = 0; i < e.min; i++) {
                    houseTemplatesToGenerate.add(template);
                }
            }
        }

        for (TownStructureEntry e : template.getCosmeticEntries()) {
            StructureTemplate template = StructureTemplateManager.get(e.templateName);
            if (template != null) {
                for (int i = 0; i < e.min; i++) {
                    cosmeticTemplatesToGenerate.add(template);
                }
            }
        }

        for (TownStructureEntry e : template.getExteriorStructureEntries()) {
            StructureTemplate template = StructureTemplateManager.get(e.templateName);
            if (template != null) {
                for (int i = 0; i < e.min; i++) {
                    exteriorTemplatesToGenerate.add(template);
                }
            }
        }
    }

    private void generateGrid() {
        final int centerX = maximalBounds.getCenterX();
        final int centerZ = maximalBounds.getCenterZ();
        final int y1 = townBounds.min.getY();
        final int y2 = townBounds.max.getY();

        StructureBB bb;
        TownPartQuadrant tq;
        boolean[] roadBorders;

        roadBorders = new boolean[] {true, false, false, true};
        bb = new StructureBB(new BlockPos(townBounds.min.getX(), y1, townBounds.min.getZ()), new BlockPos(centerX - 2, y2, centerZ - 2));
        tq = new TownPartQuadrant(Direction.WEST, Direction.NORTH, bb, roadBorders, this);
        tq.subdivide(template.getTownBlockSize(), template.getTownPlotSize(), true);
        quadrants[0] = tq;

        roadBorders = new boolean[] {true, true, false, false};
        bb = new StructureBB(new BlockPos(centerX + 1, y1, townBounds.min.getZ()), new BlockPos(townBounds.max.getX(), y2, centerZ - 2));
        tq = new TownPartQuadrant(Direction.EAST, Direction.NORTH, bb, roadBorders, this);
        tq.subdivide(template.getTownBlockSize(), template.getTownPlotSize(), true);
        quadrants[1] = tq;

        roadBorders = new boolean[] {false, true, true, false};
        bb = new StructureBB(new BlockPos(centerX + 1, y1, centerZ + 1), new BlockPos(townBounds.max.getX(), y2, townBounds.max.getZ()));
        tq = new TownPartQuadrant(Direction.EAST, Direction.SOUTH, bb, roadBorders, this);
        tq.subdivide(template.getTownBlockSize(), template.getTownPlotSize(), true);
        quadrants[2] = tq;

        roadBorders = new boolean[] {false, false, true, true};
        bb = new StructureBB(new BlockPos(townBounds.min.getX(), y1, centerZ + 1), new BlockPos(centerX - 2, y2, townBounds.max.getZ()));
        tq = new TownPartQuadrant(Direction.WEST, Direction.SOUTH, bb, roadBorders, this);
        tq.subdivide(template.getTownBlockSize(), template.getTownPlotSize(), true);
        quadrants[3] = tq;

        if (template.getExteriorSize() > 0) {
            generateExteriorGrid();
        }
    }

    private void generateExteriorGrid() {
        StructureBB bb;
        boolean[] roadBorders;
        int centerX = maximalBounds.getCenterX();
        int centerZ = maximalBounds.getCenterZ();

        int minX;
        int minY;
        int minZ;
        int maxX;
        int maxY;
        int maxZ;

        int eSize = template.getExteriorSize() * 16;
        int pSize = template.getTownPlotSize();

        minY = maximalBounds.min.getY();
        maxY = maximalBounds.max.getY();

        minX = exteriorBounds.min.getX();
        minZ = exteriorBounds.min.getZ();
        maxX = centerX - 3;
        maxZ = wallsBounds.min.getZ() - 1;
        roadBorders = new boolean[] {false, false, false, false};
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[0] = new TownPartQuadrant(Direction.WEST, Direction.NORTH, bb, roadBorders, this);

        minX = centerX + 2;
        minZ = exteriorBounds.min.getZ();
        maxX = exteriorBounds.max.getX();
        maxZ = wallsBounds.min.getZ() - 1;
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[1] = new TownPartQuadrant(Direction.EAST, Direction.NORTH, bb, roadBorders, this);

        minX = exteriorBounds.min.getX();
        minZ = wallsBounds.min.getZ();
        maxX = wallsBounds.min.getX() - 1;
        maxZ = centerZ - 3;
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[2] = new TownPartQuadrant(Direction.WEST, Direction.NORTH, bb, roadBorders, this);

        minX = wallsBounds.max.getX() + 1;
        minZ = wallsBounds.min.getZ();
        maxX = exteriorBounds.max.getX();
        maxZ = centerZ - 3;
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[3] = new TownPartQuadrant(Direction.EAST, Direction.NORTH, bb, roadBorders, this);

        minX = exteriorBounds.min.getX();
        minZ = centerZ + 2;
        maxX = wallsBounds.min.getX() - 1;
        maxZ = wallsBounds.max.getZ();
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[4] = new TownPartQuadrant(Direction.WEST, Direction.NORTH, bb, roadBorders, this);

        minX = wallsBounds.max.getX() + 1;
        minZ = centerZ + 2;
        maxX = exteriorBounds.max.getX();
        maxZ = wallsBounds.max.getZ();
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[5] = new TownPartQuadrant(Direction.EAST, Direction.NORTH, bb, roadBorders, this);

        minX = exteriorBounds.min.getX();
        minZ = wallsBounds.max.getZ() + 1;
        maxX = centerX - 3;
        maxZ = exteriorBounds.max.getZ();
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[6] = new TownPartQuadrant(Direction.WEST, Direction.SOUTH, bb, roadBorders, this);

        minX = centerX + 2;
        minZ = wallsBounds.max.getZ() + 1;
        maxX = exteriorBounds.max.getX();
        maxZ = exteriorBounds.max.getZ();
        bb = new StructureBB(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
        externalQuadrants[7] = new TownPartQuadrant(Direction.EAST, Direction.SOUTH, bb, roadBorders, this);

        for (TownPartQuadrant tq1 : externalQuadrants) {
            tq1.subdivide(eSize, pSize, false);
        }
    }

    private void generateRoads() {
        for (TownPartQuadrant tq : quadrants) {
            generateRoads(tq);
        }
        generateAdditionalRoads();
    }

    private void generateRoads(TownPartQuadrant tq) {
        int minX = tq.bb.min.getX();
        int maxX = tq.bb.max.getX();
        if (tq.hasRoadBorder(Direction.WEST)) {
            minX--;
        }
        if (tq.hasRoadBorder(Direction.EAST)) {
            maxX++;
        }
        for (int x = minX; x <= maxX; x++) {
            if (tq.hasRoadBorder(Direction.NORTH)) {
                genRoadBlock(x, tq.bb.min.getY() - 1, tq.bb.min.getZ() - 1);
            }
            if (tq.hasRoadBorder(Direction.SOUTH)) {
                genRoadBlock(x, tq.bb.min.getY() - 1, tq.bb.max.getZ() + 1);
            }
        }
        int minZ = tq.bb.min.getZ();
        int maxZ = tq.bb.max.getZ();
        if (tq.hasRoadBorder(Direction.NORTH)) {
            minZ--;
        }
        if (tq.hasRoadBorder(Direction.SOUTH)) {
            maxZ++;
        }
        for (int z = minZ; z <= maxZ; z++) {
            if (tq.hasRoadBorder(Direction.WEST)) {
                genRoadBlock(tq.bb.min.getX() - 1, tq.bb.min.getY() - 1, z);
            }
            if (tq.hasRoadBorder(Direction.EAST)) {
                genRoadBlock(tq.bb.max.getX() + 1, tq.bb.min.getY() - 1, z);
            }
        }
        for (TownPartBlock tb : tq.blocks) {
            generateRoads(tb);
        }
    }

    private void generateRoads(TownPartBlock tb) {
        int minX = tb.bb.min.getX();
        int maxX = tb.bb.max.getX();
        if (tb.hasRoadBorder(Direction.WEST)) {
            minX--;
        }
        if (tb.hasRoadBorder(Direction.EAST)) {
            maxX++;
        }
        for (int x = minX; x <= maxX; x++) {
            if (tb.hasRoadBorder(Direction.NORTH)) {
                genRoadBlock(x, tb.bb.min.getY() - 1, tb.bb.min.getZ() - 1);
            }
            if (tb.hasRoadBorder(Direction.SOUTH)) {
                genRoadBlock(x, tb.bb.min.getY() - 1, tb.bb.max.getZ() + 1);
            }
        }
        int minZ = tb.bb.min.getZ();
        int maxZ = tb.bb.max.getZ();
        if (tb.hasRoadBorder(Direction.NORTH)) {
            minZ--;
        }
        if (tb.hasRoadBorder(Direction.SOUTH)) {
            maxZ++;
        }
        for (int z = minZ; z <= maxZ; z++) {
            if (tb.hasRoadBorder(Direction.WEST)) {
                genRoadBlock(tb.bb.min.getX() - 1, tb.bb.min.getY() - 1, z);
            }
            if (tb.hasRoadBorder(Direction.EAST)) {
                genRoadBlock(tb.bb.max.getX() + 1, tb.bb.min.getY() - 1, z);
            }
        }
    }

    private void generateAdditionalRoads() {
        int minX;
        int minZ;
        int maxX;
        int maxZ;
        int y;
        y = maximalBounds.min.getY() - 1;

        minX = maximalBounds.getCenterX() - 2;
        maxX = minX + 3;
        minZ = exteriorBounds.min.getZ();
        maxZ = townBounds.min.getZ() - 1;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                genRoadBlock(x, y, z);
            }
        }

        minX = townBounds.max.getX() + 1;
        minZ = maximalBounds.getCenterZ() - 2;
        maxX = exteriorBounds.max.getX();
        maxZ = minZ + 3;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                genRoadBlock(x, y, z);
            }
        }

        minX = maximalBounds.getCenterX() - 2;
        minZ = townBounds.max.getZ() + 1;
        maxX = minX + 3;
        maxZ = exteriorBounds.max.getZ();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                genRoadBlock(x, y, z);
            }
        }

        minX = exteriorBounds.min.getX();
        minZ = maximalBounds.getCenterZ() - 2;
        maxX = townBounds.min.getX() - 1;
        maxZ = minZ + 3;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                genRoadBlock(x, y, z);
            }
        }
    }

    private void genRoadBlock(int x, int y, int z) {
        List<BlockState> roadBlocks = template.getRoadFillBlocks();
        BlockState roadBlock;
        if (roadBlocks.size() == 1) {
            roadBlock = roadBlocks.get(0);
        } else {
            roadBlock = roadBlocks.get(world.getRandom().nextInt(roadBlocks.size()));
        }
        BlockPos pos = new BlockPos(x, y, z);
        world.setBlock(pos, roadBlock, 3);
        world.setBlock(pos.below(), Blocks.COBBLESTONE.defaultBlockState(), 3);
    }

    private static class PseudoNonRepeatingIntRandom extends Random {
        private int lastInt;

        private PseudoNonRepeatingIntRandom(long seed) {
            super(seed);
            lastInt = -1;
        }

        @Override
        public int nextInt(int bound) {
            int ret = super.nextInt(bound);
            int retries = 0;
            while (bound > 1 && ret == lastInt && retries++ < 10) {
                ret = super.nextInt(bound);
            }
            lastInt = ret;
            return ret;
        }
    }
}
