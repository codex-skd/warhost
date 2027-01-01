package com.skd.warhost.structure.town;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownEntry;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.worldgen.Territory;
import com.skd.warhost.structure.worldgen.TerritoryManager;
import com.skd.warhost.structure.worldgen.WorldGenTickHandler;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.level.ChunkEvent;
import org.slf4j.Logger;

import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldTownGenerator {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final WorldTownGenerator INSTANCE = new WorldTownGenerator();

    private final Random rng = new Random();

    private WorldTownGenerator() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.isNewChunk()) {
            return;
        }
        if (!AWStructureStatics.enableWorldGen() || !AWStructureStatics.enableTownGeneration()) {
            return;
        }
        ChunkPos pos = event.getChunk().getPos();
        // Defer the probability/territory/placement work to the server tick queue, like A3.1.
        WorldGenTickHandler.INSTANCE.addChunkForTownGeneration(level, pos.x, pos.z);
    }

    public void attemptGeneration(ServerLevel world, int blockX, int blockZ) {
        if (!AWStructureStatics.enableWorldGen() || !AWStructureStatics.enableTownGeneration()) {
            return;
        }
        BlockPos cc = world.getSharedSpawnPos();
        double dx = blockX - (cc.getX() + 0.5D);
        double dz = blockZ - (cc.getZ() + 0.5D);
        double distSq = dx * dx + dz * dz;
        if (AWStructureStatics.withinProtectionRange(distSq)) {
            return;
        }
        if (rng.nextFloat() < AWStructureStatics.townGenerationChance()) {
            List<TownTemplate> templates = TownTemplateManager.INSTANCE.getTemplatesValidAtPosition(world, blockX, blockZ);
            if (templates.isEmpty()) {
                return;
            }

            TownPlacementValidator.findGenerationPosition(world, blockX, blockZ).ifPresent(area ->
                    selectTerritoryTemplate(world, blockX, blockZ, templates, area));
        }
    }

    private void selectTerritoryTemplate(ServerLevel world, int blockX, int blockZ, List<TownTemplate> templates, TownBoundingArea area) {
        TerritoryManager.getTerritory(blockX >> 4, blockZ >> 4, world).ifPresent(territory ->
                selectTemplateAndShrinkToMax(world, templates, area, territory));
    }

    private void selectTemplateAndShrinkToMax(ServerLevel world, List<TownTemplate> templates, TownBoundingArea area, Territory territory) {
        TownTemplateManager.INSTANCE.selectTemplateFittingArea(world, area, templates, territory).ifPresent(
                template -> {
                    if (area.getChunkWidth() - 1 > template.getMaxSize()) {
                        area.chunkMaxX = area.chunkMinX + template.getMaxSize();
                    }
                    if (area.getChunkLength() - 1 > template.getMaxSize()) {
                        area.chunkMaxZ = area.chunkMinZ + template.getMaxSize();
                    }
                    generate(world, area, template);
                    territory.addClusterValue(template.getClusterValue());
                }
        );
    }

    public void generate(ServerLevel world, TownBoundingArea area, TownTemplate template) {
        StructureMap map = StructureMap.get(world);
        StructureBB bb = new StructureBB(new BlockPos(area.getBlockMinX(), area.getMinY(), area.getBlockMinZ()),
                new BlockPos(area.getBlockMaxX(), area.getMaxY(), area.getBlockMaxZ()));
        StructureEntry entry = new StructureEntry(bb, template.getTownTypeName(), template.getClusterValue(),
                area.getCenterX() >> 4, area.getCenterZ() >> 4);
        map.setGeneratedAt(world, area.getCenterX(), area.getCenterZ(), entry, false);

        TownMap.get(world).setGenerated(new TownEntry(bb, template.shouldPreventNaturalHostileSpawns()));

        new TownGenerator(world, area, template).generate();
        WorldGenStatistics.recordTownGenerated(template.getTownTypeName(), world, new BlockPos(area.getCenterX(), area.getMinY(), area.getCenterZ()));
        LOGGER.info("Generated town {} at {}, {} ({}x{} chunks)", template.getTownTypeName(),
                area.getCenterX(), area.getCenterZ(), area.getChunkWidth(), area.getChunkLength());
    }

    /*
     * Public helper for the town-builder item (A1): builds the same rectangular area the original
     * ItemTownBuilder used, adapted to the 1.21 build height.
     */
    public static TownBoundingArea getTownArea(ServerLevel level, BlockPos pos, Direction horizontalFacing, int chunkLength, int chunkWidth) {
        int minY = Math.max(pos.getY() - 3, level.getMinBuildHeight());
        int maxY = Math.min(minY + 40, level.getMaxBuildHeight() - 1);

        if (horizontalFacing.getAxis() == Direction.Axis.X) {
            int chunkMinX = (pos.getX() >> 4) - (horizontalFacing.getStepX() < 0 ? chunkLength : 0);
            int chunkMaxX = (pos.getX() >> 4) + (horizontalFacing.getStepX() > 0 ? chunkLength : 0);
            int chunkMinZ = (pos.getZ() >> 4) - (chunkWidth / 2);
            int chunkMaxZ = chunkMinZ + chunkWidth;
            return new TownBoundingArea(chunkMinX, chunkMinZ, chunkMaxX, chunkMaxZ, minY, maxY);
        }

        int chunkMinX = (pos.getX() >> 4) - (chunkWidth / 2);
        int chunkMaxX = chunkMinX + chunkWidth;
        int chunkMinZ = (pos.getZ() >> 4) - (horizontalFacing.getStepZ() < 0 ? chunkLength : 0);
        int chunkMaxZ = (pos.getZ() >> 4) + (horizontalFacing.getStepZ() > 0 ? chunkLength : 0);
        return new TownBoundingArea(chunkMinX, chunkMinZ, chunkMaxX, chunkMaxZ, minY, maxY);
    }
}
