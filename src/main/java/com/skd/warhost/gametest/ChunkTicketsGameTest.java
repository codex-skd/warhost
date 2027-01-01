package com.skd.warhost.gametest;

import com.skd.warhost.automation.chunkloader.AWChunkLoader;
import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.tile.TileChunkLoaderSimple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ChunkTicketsGameTest {
    private static final String DATA_CLASS = "com.skd.warhost.core.chunk.compat.TicketSavedData";
    private static final String CHUNK_TICKETS_CLASS = "com.skd.warhost.core.chunk.compat.ChunkTickets";

    @GameTest(template = "warhost:empty", timeoutTicks = 200)
    public static void simpleLoaderOwnsAndForcesNineChunks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int cx = 4000;
        int cz = 4000;
        BlockPos loaderPos = new BlockPos(cx * 16 + 5, 100, cz * 16 + 5);
        boolean[] scheduled = {false};
        try {
            level.getChunk(cx, cz);
            if (!level.setBlock(loaderPos, AWAutomationBlocks.CHUNK_LOADER_SIMPLE.get().defaultBlockState(), 3)) {
                helper.fail("Could not place simple chunk loader at " + loaderPos);
                return;
            }
            BlockEntity blockEntity = level.getBlockEntity(loaderPos);
            if (!(blockEntity instanceof TileChunkLoaderSimple loader)) {
                helper.fail("Placed chunk loader has no TileChunkLoaderSimple at " + loaderPos
                        + ", got " + blockEntity);
                return;
            }
            loader.tick();
            Object data = savedData(level);
            Map<BlockPos, Set<ChunkPos>> view = ticketsView(data);
            Set<ChunkPos> expected = new LinkedHashSet<>();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    expected.add(new ChunkPos(cx + dx, cz + dz));
                }
            }
            Set<ChunkPos> owned = view.get(loaderPos);
            if (owned == null || !owned.equals(expected)) {
                helper.fail("Loader owner tickets were " + owned + " instead of exactly 3x3 chunks " + expected);
                return;
            }
            helper.runAfterDelay(40, () -> {
                List<String> notLoaded = new ArrayList<>();
                try {
                    for (ChunkPos chunkPos : expected) {
                        ChunkAccess access = level.getChunkSource().getChunk(chunkPos.x, chunkPos.z,
                                ChunkStatus.FULL, false);
                        if (!(access instanceof LevelChunk chunk)) {
                            notLoaded.add(chunkPos + "=absent");
                        } else if (!chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING)) {
                            notLoaded.add(chunkPos + "=" + chunk.getFullStatus());
                        }
                    }
                } finally {
                    try {
                        releaseOwner(level, loaderPos);
                    } catch (Exception e) {
                        helper.fail("Cleanup failed: " + e);
                        return;
                    }
                }
                if (!notLoaded.isEmpty()) {
                    helper.fail("Forced chunks were not loaded at block/entity ticking level: " + notLoaded);
                    return;
                }
                helper.succeed();
            });
            scheduled[0] = true;
        } catch (Exception e) {
            helper.fail("Chunk loader ticket test failed with " + e);
        } finally {
            if (!scheduled[0]) {
                try {
                    releaseOwner(level, loaderPos);
                } catch (Exception e) {
                    helper.fail("Cleanup failed: " + e);
                }
            }
        }
    }

    @GameTest(template = "warhost:empty")
    public static void breakingLoadersReleasesOnlyTheirTickets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos singlePos = new BlockPos(4100 * 16 + 5, 100, 4000 * 16 + 5);
        BlockPos firstPos = new BlockPos(4110 * 16 + 5, 100, 4000 * 16 + 5);
        BlockPos secondPos = new BlockPos(4112 * 16 + 5, 100, 4000 * 16 + 5);
        List<BlockPos> placed = new ArrayList<>();
        try {
            placeAndTick(level, singlePos, placed);
            Object data = savedData(level);
            Map<BlockPos, Set<ChunkPos>> view = ticketsView(data);
            if (view.get(singlePos) == null || view.get(singlePos).size() != 9) {
                helper.fail("Single loader owned " + view.get(singlePos) + " instead of 9 chunks");
                return;
            }
            level.destroyBlock(singlePos, false);
            Map<BlockPos, Set<ChunkPos>> afterBreak = ticketsView(savedData(level));
            if (afterBreak.containsKey(singlePos)) {
                helper.fail("Breaking the loader left tickets in saved data: " + afterBreak.get(singlePos));
                return;
            }

            placeAndTick(level, firstPos, placed);
            placeAndTick(level, secondPos, placed);
            Set<ChunkPos> firstChunks = new LinkedHashSet<>(ticketsView(savedData(level)).getOrDefault(firstPos, Set.of()));
            Set<ChunkPos> secondChunks = new LinkedHashSet<>(ticketsView(savedData(level)).getOrDefault(secondPos, Set.of()));
            if (firstChunks.size() != 9 || secondChunks.size() != 9) {
                helper.fail("Overlapping loaders owned " + firstChunks.size() + " and " + secondChunks.size()
                        + " chunks instead of 9 each");
                return;
            }
            Set<ChunkPos> overlap = new LinkedHashSet<>(firstChunks);
            overlap.retainAll(secondChunks);
            if (overlap.isEmpty()) {
                helper.fail("Test loaders do not overlap; first=" + firstChunks + " second=" + secondChunks);
                return;
            }
            level.destroyBlock(firstPos, false);
            Map<BlockPos, Set<ChunkPos>> afterOne = ticketsView(savedData(level));
            if (afterOne.containsKey(firstPos)) {
                helper.fail("Breaking first loader left its tickets: " + afterOne.get(firstPos));
                return;
            }
            Set<ChunkPos> remaining = afterOne.get(secondPos);
            if (remaining == null || !remaining.equals(secondChunks)) {
                helper.fail("Breaking first loader damaged second loader tickets: expected " + secondChunks
                        + ", got " + remaining);
                return;
            }
            if (!remaining.containsAll(overlap)) {
                helper.fail("Second loader lost overlapping chunks: overlap=" + overlap + ", remaining=" + remaining);
                return;
            }
        } catch (Exception e) {
            helper.fail("Loader break ticket test failed with " + e);
        } finally {
            for (BlockPos pos : placed) {
                try {
                    releaseOwner(level, pos);
                } catch (Exception e) {
                    helper.fail("Cleanup failed for " + pos + ": " + e);
                    return;
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 200)
    public static void savedDataRoundTripsAndApplyAllForcesChunks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Object data1;
        Object data2;
        constructor:
        try {
            data1 = newData();
            BlockPos ownerA = new BlockPos(4200 * 16 + 5, 100, 4000 * 16 + 5);
            BlockPos ownerB = new BlockPos(4201 * 16 + 5, 101, 4000 * 16 + 5);
            Map<ChunkPos, Boolean> chunksA = new LinkedHashMap<>();
            chunksA.put(new ChunkPos(4200, 4000), true);
            chunksA.put(new ChunkPos(4201, 4000), false);
            Map<ChunkPos, Boolean> chunksB = new LinkedHashMap<>();
            chunksB.put(new ChunkPos(4201, 4000), true);
            chunksB.put(new ChunkPos(4202, 4000), false);
            Map<BlockPos, Map<ChunkPos, Boolean>> expectedOwners = new LinkedHashMap<>();
            expectedOwners.put(ownerA, chunksA);
            expectedOwners.put(ownerB, chunksB);
            Field ownersField = dataClass().getDeclaredField("owners");
            ownersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<BlockPos, Map<ChunkPos, Boolean>> ownersMap =
                    (Map<BlockPos, Map<ChunkPos, Boolean>>) ownersField.get(data1);
            ownersMap.putAll(expectedOwners);

            CompoundTag saved = saveData(data1, level.registryAccess());
            data2 = loadData(saved, level.registryAccess());
            Map<BlockPos, Set<ChunkPos>> expectedView = new LinkedHashMap<>();
            expectedView.put(ownerA, new LinkedHashSet<>(chunksA.keySet()));
            expectedView.put(ownerB, new LinkedHashSet<>(chunksB.keySet()));
            Map<BlockPos, Set<ChunkPos>> loadedView = ticketsView(data2);
            if (!loadedView.equals(expectedView)) {
                helper.fail("Loaded ticket view was " + loadedView + " instead of " + expectedView);
                return;
            }
            @SuppressWarnings("unchecked")
            Map<BlockPos, Map<ChunkPos, Boolean>> loadedOwners =
                    (Map<BlockPos, Map<ChunkPos, Boolean>>) ownersField.get(data2);
            if (!loadedOwners.equals(expectedOwners)) {
                helper.fail("Loaded owners/ticking flags were " + loadedOwners + " instead of " + expectedOwners);
                return;
            }

            applyAll(data2, level);
            boolean[] scheduled = {false};
            try {
                helper.runAfterDelay(40, () -> {
                    String state;
                    try {
                        ChunkAccess access = level.getChunkSource().getChunk(4200, 4000, ChunkStatus.FULL, false);
                        if (!(access instanceof LevelChunk chunk)) {
                            state = "absent";
                        } else {
                            state = String.valueOf(chunk.getFullStatus());
                        }
                    } finally {
                        releaseDataTickets(data2, level);
                    }
                    if (!"ENTITY_TICKING".equals(state) && !"BLOCK_TICKING".equals(state))
                        {
                        helper.fail("Chunk 4200,4000 was not loaded after applyAll; status=" + state);
                        return;
                    }
                    helper.succeed();
                });
                scheduled[0] = true;
            } finally {
                if (!scheduled[0]) {
                    releaseDataTickets(data2, level);
                }
            }
        } catch (Exception e) {
            helper.fail("TicketSavedData save/load/applyAll test failed with " + e);
        }
    }

    private static void placeAndTick(ServerLevel level, BlockPos pos, List<BlockPos> placed) {
        level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (!level.setBlock(pos, AWAutomationBlocks.CHUNK_LOADER_SIMPLE.get().defaultBlockState(), 3)) {
            throw new IllegalStateException("Could not place chunk loader at " + pos);
        }
        placed.add(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileChunkLoaderSimple loader)) {
            throw new IllegalStateException("No TileChunkLoaderSimple at " + pos);
        }
        loader.tick();
    }

    private static void releaseOwner(ServerLevel level, BlockPos owner) throws Exception {
        if (level.getBlockState(owner).is(AWAutomationBlocks.CHUNK_LOADER_SIMPLE.get())) {
            level.destroyBlock(owner, false);
        }
        Object data = savedData(level);
        Set<ChunkPos> remaining = ticketsView(data).get(owner);
        if (remaining != null) {
            for (ChunkPos chunkPos : new ArrayList<>(remaining)) {
                invokeRemoveTicket(data, level, owner, chunkPos);
            }
        }
        if (!level.getBlockState(owner).isAir()) {
            level.setBlock(owner, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void releaseDataTickets(Object data, ServerLevel level) {
        try {
            Map<BlockPos, Set<ChunkPos>> view = ticketsView(data);
            for (Map.Entry<BlockPos, Set<ChunkPos>> entry : new ArrayList<>(view.entrySet())) {
                for (ChunkPos chunkPos : new ArrayList<>(entry.getValue())) {
                    invokeRemoveTicket(data, level, entry.getKey(), chunkPos);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void invokeRemoveTicket(Object data, ServerLevel level, BlockPos owner, ChunkPos chunkPos)
            throws Exception {
        Method remove = dataClass().getDeclaredMethod("removeTicket", TicketType.class, ServerLevel.class,
                BlockPos.class, ChunkPos.class);
        remove.setAccessible(true);
        remove.invoke(data, AWChunkLoader.CONTROLLER.getTicketType(), level, owner, chunkPos);
    }

    private static void applyAll(Object data, ServerLevel level) throws Exception {
        Method apply = dataClass().getDeclaredMethod("applyAll", ServerLevel.class, TicketType.class);
        apply.setAccessible(true);
        apply.invoke(data, level, AWChunkLoader.CONTROLLER.getTicketType());
    }

    private static CompoundTag saveData(Object data, HolderLookup.Provider registries) throws Exception {
        Method save = dataClass().getDeclaredMethod("save", CompoundTag.class, HolderLookup.Provider.class);
        save.setAccessible(true);
        return (CompoundTag) save.invoke(data, new CompoundTag(), registries);
    }

    private static Object loadData(CompoundTag tag, HolderLookup.Provider registries) throws Exception {
        Method load = dataClass().getDeclaredMethod("load", CompoundTag.class, HolderLookup.Provider.class);
        load.setAccessible(true);
        return load.invoke(null, tag, registries);
    }

    private static Object newData() throws Exception {
        Constructor<?> constructor = dataClass().getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    @SuppressWarnings("unchecked")
    private static Map<BlockPos, Set<ChunkPos>> ticketsView(Object data) throws Exception {
        Method view = dataClass().getDeclaredMethod("getBlockTicketsView");
        view.setAccessible(true);
        return (Map<BlockPos, Set<ChunkPos>>) view.invoke(data);
    }

    private static Object savedData(ServerLevel level) throws Exception {
        Class<?> chunkTickets = Class.forName(CHUNK_TICKETS_CLASS);
        Method getData = chunkTickets.getDeclaredMethod("getData",
                Class.forName("com.skd.warhost.core.chunk.compat.TicketController"), ServerLevel.class);
        getData.setAccessible(true);
        return getData.invoke(null, AWChunkLoader.CONTROLLER, level);
    }

    private static Class<?> dataClass() throws ClassNotFoundException {
        return Class.forName(DATA_CLASS);
    }

    public ChunkTicketsGameTest() {
    }
}
