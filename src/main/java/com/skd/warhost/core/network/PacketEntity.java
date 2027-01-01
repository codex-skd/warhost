package com.skd.warhost.core.network;

import com.skd.warhost.core.interfaces.IEntityPacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketEntity extends PacketBase {
    public static final Type<PacketEntity> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "entity"));
    public static final StreamCodec<FriendlyByteBuf, PacketEntity> STREAM_CODEC = codec(PacketEntity::new);

    private int entityId;
    public CompoundTag packetData = new CompoundTag();

    public PacketEntity() {
    }

    public PacketEntity(Entity entity) {
        this.entityId = entity.getId();
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeNbt(packetData);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        entityId = buffer.readVarInt();
        CompoundTag tag = buffer.readNbt();
        packetData = tag == null ? new CompoundTag() : tag;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketEntity payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(payload.entityId);
            if (entity instanceof IEntityPacketHandler handler) {
                handler.handlePacketData(payload.packetData);
            }
        });
    }
}
