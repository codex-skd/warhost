package com.skd.warhost.core.network;

import com.skd.warhost.Warhost;
import com.skd.warhost.core.entity.compat.IEntityWithComplexSpawn;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class PacketSpawnData extends PacketBase {
    public static final Type<PacketSpawnData> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("warhost", "spawn_data"));
    public static final StreamCodec<FriendlyByteBuf, PacketSpawnData> STREAM_CODEC = codec(PacketSpawnData::new);

    private int entityId;
    private byte[] data = new byte[0];

    public PacketSpawnData() {
    }

    public PacketSpawnData(int entityId, byte[] data) {
        this.entityId = entityId;
        this.data = data;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeByteArray(data);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        entityId = buffer.readVarInt();
        data = buffer.readByteArray();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketSpawnData payload, PacketContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(payload.entityId);
            if (entity instanceof IEntityWithComplexSpawn complexSpawn) {
                RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                        Unpooled.wrappedBuffer(payload.data), context.player().registryAccess());
                try {
                    complexSpawn.readSpawnData(buffer);
                } finally {
                    buffer.release();
                }
            } else if (entity == null) {
                Warhost.LOGGER.debug("Ignoring complex spawn data for missing entity {}", payload.entityId);
            }
        });
    }
}
