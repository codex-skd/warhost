package com.skd.warhost.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketBlockEvent extends PacketBase {
    public static final Type<PacketBlockEvent> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "block_event"));
    public static final StreamCodec<FriendlyByteBuf, PacketBlockEvent> STREAM_CODEC = codec(PacketBlockEvent::new);

    private BlockPos pos = BlockPos.ZERO;
    private ResourceLocation blockId = ResourceLocation.withDefaultNamespace("air");
    private short a;
    private short b;

    public PacketBlockEvent() {
    }

    public PacketBlockEvent(BlockPos pos, Block block, short a, short b) {
        this.pos = pos;
        this.blockId = BuiltInRegistries.BLOCK.getKey(block);
        this.a = a;
        this.b = b;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeResourceLocation(blockId);
        buffer.writeShort(a);
        buffer.writeShort(b);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        pos = buffer.readBlockPos();
        blockId = buffer.readResourceLocation();
        a = buffer.readShort();
        b = buffer.readShort();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketBlockEvent payload, IPayloadContext context) {        context.enqueueWork(() -> {
            Block block = BuiltInRegistries.BLOCK.get(payload.blockId);
            if (block != null) {
                context.player().level().blockEvent(payload.pos, block, payload.a, payload.b);
            }
        });
    }
}
