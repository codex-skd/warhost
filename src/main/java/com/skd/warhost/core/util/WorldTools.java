package com.skd.warhost.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class WorldTools {
    private WorldTools() {
    }

    public static List<BlockEntity> getTileEntitiesInArea(Level world, int x1, int y1, int z1, int x2, int y2, int z2) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return Collections.emptyList();
        }

        List<BlockEntity> tileEntities = new ArrayList<>();
        for (int x = (x1 >> 4); x <= (x2 >> 4); x++) {
            for (int z = (z1 >> 4); z <= (z2 >> 4); z++) {
                LevelChunk chunk = serverLevel.getChunk(x, z);
                for (BlockEntity tile : chunk.getBlockEntities().values()) {
                    if (!tile.isRemoved() && isTileInArea(new BlockPos(x1, y1, z1), new BlockPos(x2, y2, z2), tile)) {
                        tileEntities.add(tile);
                    }
                }
            }
        }
        return tileEntities;
    }

    private static boolean isTileInArea(BlockPos min, BlockPos max, BlockEntity tile) {
        BlockPos tilePos = tile.getBlockPos();
        return tilePos.getX() >= min.getX() && tilePos.getY() >= min.getY() && tilePos.getZ() >= min.getZ()
                && tilePos.getX() <= max.getX() && tilePos.getY() <= max.getY() && tilePos.getZ() <= max.getZ();
    }

    @Nullable
    public static IItemHandler getItemHandlerFromTile(LevelAccessor world, BlockPos pos, @Nullable net.minecraft.core.Direction side) {
        if (!(world instanceof Level level)) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null : blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve().orElse(null);
    }

    public static boolean sendClientEventToTile(LevelAccessor world, BlockPos pos, int id, int param) {
        return getTile(world, pos).map(t -> t.triggerEvent(id, param)).orElse(false);
    }

    public static Optional<BlockEntity> getTile(LevelAccessor world, BlockPos pos) {
        return getTile(world, pos, BlockEntity.class);
    }

    public static <T> Optional<T> getTile(@Nullable LevelAccessor world, @Nullable BlockPos pos, Class<T> teClass) {
        if (world == null || pos == null) {
            return Optional.empty();
        }

        BlockEntity te = world.getBlockEntity(pos);
        if (teClass.isInstance(te)) {
            return Optional.of(teClass.cast(te));
        }
        return Optional.empty();
    }

    public static boolean clickInteractableTileWithHand(Level world, BlockPos pos, Player player, InteractionHand hand) {
        return getTile(world, pos, com.skd.warhost.core.interfaces.IInteractableTile.class)
                .map(t -> t.onBlockClicked(player, hand)).orElse(false);
    }

    private static final Map<ResourceKey<Level>, Predicate<Level>> DIMENSION_DAY_TIMES = new HashMap<>();

    public static void registerDimensionDaytimeLogic(ResourceKey<Level> dimension, Predicate<Level> isDayTime) {
        DIMENSION_DAY_TIMES.put(dimension, isDayTime);
    }

    public static boolean isDaytimeInDimension(Level world) {
        return DIMENSION_DAY_TIMES.getOrDefault(world.dimension(), Level::isDay).test(world);
    }

    public static boolean hasItemHandler(Level world, BlockPos pos) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        return blockEntity != null && blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).isPresent();
    }

    public static <T extends SavedData> Optional<T> getWorldSavedData(ServerLevel world, SavedData.Factory<T> factory, String name) {
        return Optional.of(world.getDataStorage().computeIfAbsent(factory, name));
    }
}
