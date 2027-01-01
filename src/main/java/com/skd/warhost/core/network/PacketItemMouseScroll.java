package com.skd.warhost.core.network;

import com.skd.warhost.core.input.IScrollableItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketItemMouseScroll extends PacketBase {
    public static final Type<PacketItemMouseScroll> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "item_mouse_scroll"));
    public static final StreamCodec<FriendlyByteBuf, PacketItemMouseScroll> STREAM_CODEC = codec(PacketItemMouseScroll::new);

    private boolean scrollUp;

    public PacketItemMouseScroll() {
    }

    public PacketItemMouseScroll(boolean scrollUp) {
        this.scrollUp = scrollUp;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(scrollUp);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        scrollUp = buffer.readBoolean();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketItemMouseScroll payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() instanceof IScrollableItem scrollable) {
                if (payload.scrollUp) {
                    scrollable.onScrollUp(player.level(), player, stack);
                } else {
                    scrollable.onScrollDown(player.level(), player, stack);
                }
            }
        });
    }
}
