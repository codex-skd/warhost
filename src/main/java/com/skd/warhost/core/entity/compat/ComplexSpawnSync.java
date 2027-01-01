package com.skd.warhost.core.entity.compat;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketSpawnData;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class ComplexSpawnSync {
    private ComplexSpawnSync() {
    }

    /**
     * Called by ServerEntityMixin once the entity's own spawn packet has been sent. Do not move this to
     * EntityTrackingEvents.START_TRACKING: it fires before that packet, and the client drops the data of an
     * entity it does not know yet.
     */
    public static void send(Entity entity, ServerPlayer player) {
        if (entity instanceof IEntityWithComplexSpawn complexSpawn) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
            try {
                complexSpawn.writeSpawnData(buffer);
                byte[] data = new byte[buffer.readableBytes()];
                buffer.readBytes(data);
                NetworkHandler.sendToPlayer(player, new PacketSpawnData(entity.getId(), data));
            } finally {
                buffer.release();
            }
        }
    }
}
