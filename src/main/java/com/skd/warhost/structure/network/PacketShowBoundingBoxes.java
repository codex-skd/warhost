package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.render.StructureEntryBBRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Toggles the structure bounding box overlay for one player (1.12 PacketShowBoundingBoxes). */
public class PacketShowBoundingBoxes extends PacketBase {
    public static final Type<PacketShowBoundingBoxes> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "show_bounding_boxes"));
    public static final StreamCodec<FriendlyByteBuf, PacketShowBoundingBoxes> STREAM_CODEC = codec(PacketShowBoundingBoxes::new);

    private boolean shouldShow;

    public PacketShowBoundingBoxes() {
    }

    public PacketShowBoundingBoxes(boolean shouldShow) {
        this.shouldShow = shouldShow;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(shouldShow);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        shouldShow = buffer.readBoolean();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketShowBoundingBoxes payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (payload.shouldShow) {
                player.addTag(StructureEntryBBRenderer.SHOW_BBS_TAG);
            } else {
                player.removeTag(StructureEntryBBRenderer.SHOW_BBS_TAG);
            }
        });
    }
}
