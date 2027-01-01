package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.render.BlockHighlightRenderer;
import com.skd.warhost.structure.util.BlockHighlightInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-bound single block highlight (1.12 PacketHighlightBlock). */
public class PacketHighlightBlock extends PacketBase {
    public static final Type<PacketHighlightBlock> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "highlight_block"));
    public static final StreamCodec<FriendlyByteBuf, PacketHighlightBlock> STREAM_CODEC = codec(PacketHighlightBlock::new);

    private BlockHighlightInfo blockHighlightInfo = new BlockHighlightInfo();

    public PacketHighlightBlock() {
    }

    public PacketHighlightBlock(BlockHighlightInfo info) {
        this.blockHighlightInfo = info;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        blockHighlightInfo.serializeToBuffer(buffer);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        blockHighlightInfo = BlockHighlightInfo.deserializeFromBuffer(buffer);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketHighlightBlock payload, IPayloadContext context) {
        context.enqueueWork(() -> BlockHighlightRenderer.setBlockHighlightInfo(payload.blockHighlightInfo));
    }
}
