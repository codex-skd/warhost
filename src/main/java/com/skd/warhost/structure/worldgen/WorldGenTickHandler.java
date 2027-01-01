package com.skd.warhost.structure.worldgen;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.template.build.StructureBuilderWorldGen;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.town.WorldTownGenerator;
import com.skd.warhost.structure.worldgen.stats.WorldGenStatistics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WorldGenTickHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_BLOCKS_TO_GEN_PER_TICK = 10000;
    // Force-loaded chunks can take far longer than the old 100 ticks (5 s at 20 TPS) to reach
    // ChunkStatus.FULL. 1200 ticks (60 s) keeps the queue bounded without dropping real chunks.
    private static final int MAX_CHUNK_LOAD_RETRIES = 1200;
    public static final WorldGenTickHandler INSTANCE = new WorldGenTickHandler();

    // ChunkEvent.Load may be fired from a chunk-generation worker thread in 1.21, so the
    // producer lists are guarded. The *ToGen lists are only touched by the server thread.
    private final List<ChunkGenerationTicket> newWorldGenTickets = new ArrayList<>();
    private final List<ChunkGenerationTicket> newTownGenTickets = new ArrayList<>();
    private final List<ChunkGenerationTicket> chunksToGen = new ArrayList<>();
    private final List<ChunkGenerationTicket> townChunksToGen = new ArrayList<>();
    private final List<StructureTicket> newStructureGenTickets = new ArrayList<>();
    private final List<StructureTicket> structuresToGen = new ArrayList<>();
    private static volatile MinecraftServer server;

    private WorldGenTickHandler() {
    }

    public static void setServer(MinecraftServer server) {
        WorldGenTickHandler.server = server;
    }

    void addChunkForGeneration(ServerLevel level, int chunkX, int chunkZ) {
        ChunkGenerationTicket ticket = new ChunkGenerationTicket(level, chunkX, chunkZ);
        synchronized (newWorldGenTickets) {
            newWorldGenTickets.add(ticket);
        }
    }

    public void addChunkForTownGeneration(ServerLevel level, int chunkX, int chunkZ) {
        ChunkGenerationTicket ticket = new ChunkGenerationTicket(level, chunkX, chunkZ);
        synchronized (newTownGenTickets) {
            newTownGenTickets.add(ticket);
        }
    }

    public void addStructureForGeneration(StructureBuilderWorldGen builder) {
        StructureTicket ticket = new StructureGenerationTicket(builder);
        synchronized (newStructureGenTickets) {
            newStructureGenTickets.add(ticket);
        }
    }

    public void addStructureGenCallback(StructureTicket tk) {
        synchronized (newStructureGenTickets) {
            newStructureGenTickets.add(tk);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        INSTANCE.serverTick();
    }

    private void serverTick() {
        genChunks(false);
        genStructures();
        genTowns(false);
    }

    public void finalTick() {
        while (!chunksToGen.isEmpty() || hasNewWorldGenTickets()) {
            genChunks(true);
        }
        while (!structuresToGen.isEmpty() || hasNewStructureGenTickets()) {
            genStructures();
        }
        while (!townChunksToGen.isEmpty() || hasNewTownGenTickets()) {
            genTowns(true);
        }
    }

    private boolean hasNewWorldGenTickets() {
        synchronized (newWorldGenTickets) {
            return !newWorldGenTickets.isEmpty();
        }
    }

    private boolean hasNewStructureGenTickets() {
        synchronized (newStructureGenTickets) {
            return !newStructureGenTickets.isEmpty();
        }
    }

    private boolean hasNewTownGenTickets() {
        synchronized (newTownGenTickets) {
            return !newTownGenTickets.isEmpty();
        }
    }

    private void genChunks(boolean finalPass) {
        while (!chunksToGen.isEmpty()) {
            ChunkGenerationTicket tk = chunksToGen.remove(0);
            ServerLevel level = tk.getWorld();
            if (level == null) {
                WorldGenStatistics.recordChunkTicketDiscarded();
                continue;
            }
            // Non-blocking check: never force a synchronous chunk load from the tick queue.
            if (level.getChunkSource().getChunkNow(tk.chunkX, tk.chunkZ) == null) {
                if (!finalPass && tk.retries++ < MAX_CHUNK_LOAD_RETRIES) {
                    WorldGenStatistics.recordChunkTicketRetried();
                    synchronized (newWorldGenTickets) {
                        newWorldGenTickets.add(tk);
                    }
                } else {
                    WorldGenStatistics.recordChunkTicketDiscarded();
                    WorldGenDetailedLogHelper.log("Discarding world-gen ticket for chunk {}, {} - chunk did not reach FULL",
                            () -> tk.chunkX, () -> tk.chunkZ);
                }
                continue;
            }
            WorldStructureGenerator.INSTANCE.generate(level, tk.chunkX, tk.chunkZ);
            WorldGenStatistics.recordChunkTicketProcessed();
        }
        drainNewWorldGenTickets();
    }

    private void drainNewWorldGenTickets() {
        synchronized (newWorldGenTickets) {
            if (!newWorldGenTickets.isEmpty()) {
                chunksToGen.addAll(newWorldGenTickets);
                newWorldGenTickets.clear();
            }
        }
    }

    private void genTowns(boolean finalPass) {
        int countGenerated = 0;
        while (!townChunksToGen.isEmpty() && countGenerated < 20) {
            ChunkGenerationTicket tk = townChunksToGen.remove(0);
            ServerLevel level = tk.getWorld();
            if (level == null) {
                WorldGenStatistics.recordChunkTicketDiscarded();
            } else if (level.getChunkSource().getChunkNow(tk.chunkX, tk.chunkZ) == null) {
                if (!finalPass && tk.retries++ < MAX_CHUNK_LOAD_RETRIES) {
                    WorldGenStatistics.recordChunkTicketRetried();
                    synchronized (newTownGenTickets) {
                        newTownGenTickets.add(tk);
                    }
                } else {
                    WorldGenStatistics.recordChunkTicketDiscarded();
                    WorldGenDetailedLogHelper.log("Discarding town-gen ticket for chunk {}, {} - chunk did not reach FULL",
                            () -> tk.chunkX, () -> tk.chunkZ);
                }
            } else {
                WorldTownGenerator.INSTANCE.attemptGeneration(level, tk.chunkX * 16, tk.chunkZ * 16);
            }
            countGenerated++;
        }
        synchronized (newTownGenTickets) {
            if (!newTownGenTickets.isEmpty()) {
                townChunksToGen.addAll(newTownGenTickets);
                newTownGenTickets.clear();
            }
        }
    }

    private void genStructures() {
        int totalBlocks = 0;
        while (!structuresToGen.isEmpty() && totalBlocks < MAX_BLOCKS_TO_GEN_PER_TICK) {
            StructureTicket structureTicket = structuresToGen.remove(0);
            totalBlocks += structureTicket.getBlocksToGenerate();
            structureTicket.call();
        }
        synchronized (newStructureGenTickets) {
            if (!newStructureGenTickets.isEmpty()) {
                structuresToGen.addAll(newStructureGenTickets);
                newStructureGenTickets.clear();
            }
        }
    }

    private static final class ChunkGenerationTicket {
        private final ResourceKey<Level> dimension;
        private final int chunkX;
        private final int chunkZ;
        private int retries;

        private ChunkGenerationTicket(ServerLevel level, int x, int z) {
            this.dimension = level.dimension();
            chunkX = x;
            chunkZ = z;
        }

        @Nullable
        public ServerLevel getWorld() {
            MinecraftServer current = server;
            if (current == null) {
                current = ServerLifecycleHooks.getCurrentServer();
            }
            return current != null ? current.getLevel(dimension) : null;
        }
    }

    /*
     * Base structure ticket class.  Changed to a callback mechanism to allow anonymous callback classes,
     * to inform town-gen of when first / second pass structures are finished being generated; to allow
     * the road to generate after walls, etc
     *
     * @author Shadowmage
     */
    public interface StructureTicket {
        void call();

        int getBlocksToGenerate();
    }

    private static final class StructureGenerationTicket implements StructureTicket {
        private final StructureBuilderWorldGen builder;

        private StructureGenerationTicket(StructureBuilderWorldGen builder) {
            this.builder = builder;
        }

        @Override
        public void call() {
            try {
                builder.build();
            } catch (Exception ex) {
                LOGGER.error("Error building structure {}: ", builder.getTemplate().name, ex);
            }
        }

        @Override
        public int getBlocksToGenerate() {
            StructureBB bb = builder.getBoundingBox();
            return bb.getXSize() * bb.getZSize() * bb.getYSize();
        }
    }
}
