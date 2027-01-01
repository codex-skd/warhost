package com.skd.warhost.structure.town;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.validation.ValidationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class TownPlacementValidator {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TownPlacementValidator() {
    }

    private static final int maxSize = 32;
    private static final int MIN_STRUCTURE_DISTANCE = TownGeneratorBorders.MAX_BORDER_WIDTH + 5;

    public static Optional<TownBoundingArea> findGenerationPosition(ServerLevel world, int x, int z) {
        if (isTownClose(world, x, z)) {
            return Optional.empty();
        }

        int cx = x >> 4;
        int cz = z >> 4;

        LevelChunk chunk = getLoadedChunk(world, cx, cz);
        if (chunk == null) {
            return Optional.empty();
        }
        int height = getTopFilledHeight(world, chunk, x, z);
        if (height <= 0) {
            return Optional.empty();
        }

        int minY = Math.max(world.getMinBuildHeight(), world.getSeaLevel() - 4);

        TownBoundingArea area = new TownBoundingArea();
        area.minY = Math.max(minY, height - 3);
        area.maxY = Math.min(world.getMaxBuildHeight() - 1, area.minY + 40);
        area.chunkMinX = cx;
        area.chunkMaxX = cx;
        area.chunkMinZ = cz;
        area.chunkMaxZ = cz;

        StructureMap sm = StructureMap.get(world);
        Collection<StructureEntry> structureList = sm.getEntriesNear(world, x, z, maxSize + 2, true, new ArrayList<>());

        if (isStructureInside(structureList, x, z, area.minY, area.maxY)) {
            return Optional.empty();
        }

        expandBoundingArea(world, area, structureList);
        shrinkTooLongArea(area);
        levelToAverageBorderHeight(world, area);
        return Optional.of(area);
    }

    private static final int STEP = 4;

    private static void levelToAverageBorderHeight(ServerLevel world, TownBoundingArea area) {
        int minX = area.getBlockMinX() - 1;
        int maxX = area.getBlockMaxX() + 1;
        int minZ = area.getBlockMinZ() - 1;
        int maxZ = area.getBlockMaxZ() + 1;

        int totalLevel = 0;
        int totalPoints = 0;

        for (int x = minX + STEP; x < maxX; x += STEP) {
            int level = ValidationHelper.getTargetY(world, x, minZ, false);
            if (level != ValidationHelper.UNLOADED_Y) {
                totalLevel += level;
                totalPoints++;
            }
        }

        for (int z = minZ + STEP; z < maxZ; z += STEP) {
            int level = ValidationHelper.getTargetY(world, minX, z, false);
            if (level != ValidationHelper.UNLOADED_Y) {
                totalLevel += level;
                totalPoints++;
            }
        }

        for (int x = maxX - STEP; x > minX; x -= STEP) {
            int level = ValidationHelper.getTargetY(world, x, maxZ, false);
            if (level != ValidationHelper.UNLOADED_Y) {
                totalLevel += level;
                totalPoints++;
            }
        }

        for (int z = maxZ - STEP; z > minZ; z -= STEP) {
            int level = ValidationHelper.getTargetY(world, maxX, z, false);
            if (level != ValidationHelper.UNLOADED_Y) {
                totalLevel += level;
                totalPoints++;
            }
        }
        if (totalPoints > 0) {
            area.setSurfaceY(totalLevel / totalPoints);
        }
    }

    private static void shrinkTooLongArea(TownBoundingArea area) {
        int cw = area.getChunkWidth();
        int cl = area.getChunkLength();
        if (cw > cl * 2) {
            int diff = cw - (cl * 2);
            while (diff > 0) {
                area.chunkMaxX--;
                diff--;
                if (diff > 0) {
                    area.chunkMinX++;
                    diff--;
                }
            }
        }
        if (cl > cw * 2) {
            int diff = cl - (cw * 2);
            while (diff > 0) {
                area.chunkMaxZ--;
                diff--;
                if (diff > 0) {
                    area.chunkMinZ++;
                    diff--;
                }
            }
        }
    }

    private static boolean isStructureInside(Collection<StructureEntry> structureList, int x, int z, int minY, int maxY) {
        StructureBB check = new StructureBB(x - MIN_STRUCTURE_DISTANCE, minY, z - MIN_STRUCTURE_DISTANCE,
                x + 16 + MIN_STRUCTURE_DISTANCE, maxY, z + 16 + MIN_STRUCTURE_DISTANCE);
        for (StructureEntry structure : structureList) {
            if (structure.getBB().intersects(check)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTownClose(ServerLevel world, int x, int z) {
        TownMap tm = TownMap.get(world);
        int minDist = AWStructureStatics.townClosestDistance();
        float dist = tm.getClosestTown(x, z, minDist * 2);
        return dist < minDist;
    }

    private static void expandBoundingArea(ServerLevel world, TownBoundingArea area, Collection<StructureEntry> structureList) {
        boolean xneg = true;
        boolean xpos = true;
        boolean zneg = true;
        boolean zpos = true;
        boolean didExpand;
        do {
            didExpand = false;
            if (xneg && area.getChunkWidth() <= maxSize) {
                xneg = tryExpandXNeg(world, area, structureList);
                didExpand = xneg;
            }
            if (xpos && area.getChunkWidth() <= maxSize) {
                xpos = tryExpandXPos(world, area, structureList);
                didExpand = didExpand || xpos;
            }
            if (zneg && area.getChunkLength() <= maxSize) {
                zneg = tryExpandZNeg(world, area, structureList);
                didExpand = didExpand || zneg;
            }
            if (zpos && area.getChunkLength() <= maxSize) {
                zpos = tryExpandZPos(world, area, structureList);
                didExpand = didExpand || zpos;
            }
        } while (didExpand && (area.getChunkWidth() <= maxSize || area.getChunkLength() <= maxSize));
    }

    private static boolean tryExpandXNeg(ServerLevel world, TownBoundingArea area, Collection<StructureEntry> structureList) {
        int cx = area.chunkMinX - 1;
        for (int z = area.chunkMinZ; z <= area.chunkMaxZ; z++) {
            if (!isAverageHeightWithin(world, cx, z, area.minY, area.maxY) || isStructureInside(structureList, cx << 4, z << 4, area.minY, area.maxY)) {
                return false;
            }
        }
        area.chunkMinX = cx;
        return true;
    }

    private static boolean tryExpandXPos(ServerLevel world, TownBoundingArea area, Collection<StructureEntry> structureList) {
        int cx = area.chunkMaxX + 1;
        for (int z = area.chunkMinZ; z <= area.chunkMaxZ; z++) {
            if (!isAverageHeightWithin(world, cx, z, area.minY, area.maxY) || isStructureInside(structureList, cx << 4, z << 4, area.minY, area.maxY)) {
                return false;
            }
        }
        area.chunkMaxX = cx;
        return true;
    }

    private static boolean tryExpandZNeg(ServerLevel world, TownBoundingArea area, Collection<StructureEntry> structureList) {
        int cz = area.chunkMinZ - 1;
        for (int x = area.chunkMinX; x <= area.chunkMaxX; x++) {
            if (!isAverageHeightWithin(world, x, cz, area.minY, area.maxY) || isStructureInside(structureList, x << 4, cz << 4, area.minY, area.maxY)) {
                return false;
            }
        }
        area.chunkMinZ = cz;
        return true;
    }

    private static boolean tryExpandZPos(ServerLevel world, TownBoundingArea area, Collection<StructureEntry> structureList) {
        int cz = area.chunkMaxZ + 1;
        for (int x = area.chunkMinX; x <= area.chunkMaxX; x++) {
            if (!isAverageHeightWithin(world, x, cz, area.minY, area.maxY) || isStructureInside(structureList, x << 4, cz << 4, area.minY, area.maxY)) {
                return false;
            }
        }
        area.chunkMaxZ = cz;
        return true;
    }

    private static boolean isAverageHeightWithin(ServerLevel world, int cx, int cz, int min, int max) {
        LevelChunk chunk = getLoadedChunk(world, cx, cz);
        if (chunk == null) {
            return false;
        }
        int val;
        int total = 0;
        for (int x = (cx << 4); x < ((cx << 4) + 16); x++) {
            for (int z = (cz << 4); z < ((cz << 4) + 16); z++) {
                val = getTopFilledHeight(world, chunk, x, z);
                if (val < 0) {
                    return false;
                }
                total += val;
            }
        }
        total /= 256;
        return total >= min && total <= max;
    }

    private static LevelChunk getLoadedChunk(ServerLevel world, int cx, int cz) {
        return world.getChunkSource().getChunkNow(cx, cz);
    }

    private static int getTopFilledHeight(ServerLevel world, LevelChunk chunk, int x, int z) {
        for (int y = world.getMaxBuildHeight() - 1; y >= world.getMinBuildHeight(); y--) {
            BlockState state = chunk.getBlockState(new BlockPos(x, y, z));
            if (AWStructureStatics.isSkippable(state)) {
                continue;
            }
            if (state.liquid()) {
                if (y >= 56) {
                    continue;
                }
                return -1;
            }
            if (!AWStructureStatics.isValidTargetBlock(state)) {
                LOGGER.debug("rejecting town chunk for non-target block: {} :: {}:{}", state.getBlock(), chunk.getPos().x, chunk.getPos().z);
                return -1;
            }
            return y;
        }
        return -1;
    }
}
