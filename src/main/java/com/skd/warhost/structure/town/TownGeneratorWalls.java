package com.skd.warhost.structure.town;

import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.build.StructureBuilderWorldGen;
import com.skd.warhost.structure.town.TownTemplate.TownWallEntry;
import com.skd.warhost.structure.worldgen.WorldGenTickHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.Optional;
import java.util.Random;

public class TownGeneratorWalls {
    private TownGeneratorWalls() {
    }

    public static void generateWalls(ServerLevel world, TownGenerator gen, TownTemplate template, Random rng) {
        if (template.getWallStyle() <= 0) {
            return;
        }
        int minX = gen.wallsBounds.min.getX();
        int minZ = gen.wallsBounds.min.getZ();
        int maxX = gen.wallsBounds.max.getX();
        int maxZ = gen.wallsBounds.max.getZ();
        int minY = gen.wallsBounds.min.getY();

        getCornerSection(rng, template).ifPresent(corner -> constructTemplate(world, corner, Direction.SOUTH, new BlockPos(minX, minY, minZ)));

        getCornerSection(rng, template).ifPresent(corner -> constructTemplate(world, corner, Direction.WEST, new BlockPos(maxX, minY, minZ)));

        getCornerSection(rng, template).ifPresent(corner -> constructTemplate(world, corner, Direction.NORTH, new BlockPos(maxX, minY, maxZ)));

        getCornerSection(rng, template).ifPresent(corner -> constructTemplate(world, corner, Direction.EAST, new BlockPos(minX, minY, maxZ)));

        if (template.getWallStyle() > 1) {
            int chunkWidth = (maxX - minX + 1) / 16;
            int chunkLength = (maxZ - minZ + 1) / 16;
            for (int i = 1; i < chunkWidth - 1; i++) {
                int x = minX + 16 * i;
                getWallSection(rng, template, i, chunkWidth).ifPresent(wall -> constructTemplate(world, wall, Direction.SOUTH, new BlockPos(x, minY, minZ)));
            }

            for (int i = 1; i < chunkLength - 1; i++) {
                int z = minZ + 16 * i;
                getWallSection(rng, template, i, chunkLength).ifPresent(wall -> constructTemplate(world, wall, Direction.WEST, new BlockPos(maxX, minY, z)));
            }

            for (int i = 1; i < chunkWidth - 1; i++) {
                int x = maxX - 16 * i;
                getWallSection(rng, template, i, chunkWidth).ifPresent(wall -> constructTemplate(world, wall, Direction.NORTH, new BlockPos(x, minY, maxZ)));
            }

            for (int i = 1; i < chunkLength - 1; i++) {
                int z = maxZ - 16 * i;
                getWallSection(rng, template, i, chunkLength).ifPresent(wall -> constructTemplate(world, wall, Direction.EAST, new BlockPos(minX, minY, z)));
            }
        }
    }

    private static Optional<StructureTemplate> getWallSection(Random rng, TownTemplate template, int index, int wallLength) {
        if (template.getWallStyle() == 2) {
            if (wallLength % 2 == 0) {
                int middle = (wallLength / 2);
                if (index == middle) {
                    return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedGateLeft(rng)));
                } else if (index == middle - 1) {
                    return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedGateRight(rng)));
                } else {
                    return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedWall(rng)));
                }
            } else {
                int middle = (wallLength / 2);
                if (index == middle) {
                    return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedGate(rng)));
                } else {
                    return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedWall(rng)));
                }
            }
        } else if (template.getWallStyle() == 3) {
            int[] pattern = template.getWallPattern(wallLength);
            if (pattern != null && wallLength <= pattern.length) {
                TownWallEntry entry = template.getWall(template.getWallPattern(wallLength)[index]);
                if (entry != null) {
                    return Optional.ofNullable(StructureTemplateManager.get(entry.templateName));
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<StructureTemplate> getCornerSection(Random rng, TownTemplate template) {
        return Optional.ofNullable(StructureTemplateManager.get(template.getRandomWeightedCorner(rng)));
    }

    private static void constructTemplate(ServerLevel world, StructureTemplate template, Direction face, BlockPos pos) {
        WorldGenTickHandler.INSTANCE.addStructureForGeneration(new StructureBuilderWorldGen(world, template, face,
                pos.relative(face.getCounterClockWise(), 15 - template.getOffset().getX())));
    }
}
