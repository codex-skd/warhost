package com.skd.warhost.core.event.compat;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public final class WarhostServerEvents {
    @FunctionalInterface
    public interface AllowEntityJoin {
        boolean allow(Entity entity, Level level);
    }

    @FunctionalInterface
    public interface DestroyProgress {
        float modify(Player player, BlockState state, BlockPos pos, float progress);
    }

    @FunctionalInterface
    public interface ChunkWatch {
        void onWatch(ServerPlayer player, LevelChunk chunk, ServerLevel level);
    }

    @FunctionalInterface
    public interface ItemCrafted {
        void onCrafted(Player player, ItemStack crafted);
    }

    public static final Event<AllowEntityJoin> ALLOW_ENTITY_JOIN = EventFactory.createArrayBacked(
            AllowEntityJoin.class, listeners -> (entity, level) -> {
                for (AllowEntityJoin listener : listeners) {
                    if (!listener.allow(entity, level)) {
                        return false;
                    }
                }
                return true;
            });

    public static final Event<DestroyProgress> DESTROY_PROGRESS = EventFactory.createArrayBacked(
            DestroyProgress.class, listeners -> (player, state, pos, progress) -> {
                float result = progress;
                for (DestroyProgress listener : listeners) {
                    result = listener.modify(player, state, pos, result);
                }
                return result;
            });

    public static final Event<ChunkWatch> CHUNK_WATCH = EventFactory.createArrayBacked(
            ChunkWatch.class, listeners -> (player, chunk, level) -> {
                for (ChunkWatch listener : listeners) {
                    listener.onWatch(player, chunk, level);
                }
            });

    public static final Event<ItemCrafted> ITEM_CRAFTED = EventFactory.createArrayBacked(
            ItemCrafted.class, listeners -> (player, crafted) -> {
                for (ItemCrafted listener : listeners) {
                    listener.onCrafted(player, crafted);
                }
            });

    private WarhostServerEvents() {
    }
}
