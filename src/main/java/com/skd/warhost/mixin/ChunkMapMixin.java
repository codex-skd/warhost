package com.skd.warhost.mixin;

import com.skd.warhost.core.event.compat.WarhostServerEvents;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
    @Inject(method = "markChunkPendingToSend(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/chunk/LevelChunk;)V",
            at = @At("TAIL"))
    private static void warhost$onChunkWatch(ServerPlayer player, LevelChunk chunk, CallbackInfo ci) {
        ServerLevel level = player.serverLevel();
        WarhostServerEvents.CHUNK_WATCH.invoker().onWatch(player, chunk, level);
    }
}
