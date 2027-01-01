package com.skd.warhost.core.network;

import com.skd.warhost.core.input.IItemKeyInterface;
import com.skd.warhost.core.input.IItemKeyInterface.ItemAltFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PacketItemInteraction extends PacketBase {
    public static final Type<PacketItemInteraction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "item_interaction"));
    public static final StreamCodec<FriendlyByteBuf, PacketItemInteraction> STREAM_CODEC = codec(PacketItemInteraction::new);

    private byte altFunction;

    public PacketItemInteraction() {
    }

    public PacketItemInteraction(ItemAltFunction altFunction) {
        this.altFunction = (byte) altFunction.ordinal();
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeByte(altFunction);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        altFunction = buffer.readByte();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketItemInteraction payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!executeKeyPress(player, InteractionHand.MAIN_HAND, payload.altFunction)) {
                executeKeyPress(player, InteractionHand.OFF_HAND, payload.altFunction);
            }
        });
    }

    private static boolean executeKeyPress(Player player, InteractionHand hand, byte altFunction) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }
        if (altFunction >= 0 && altFunction < ItemAltFunction.values().length && stack.getItem() instanceof IItemKeyInterface keyInterface) {
            keyInterface.onKeyAction(player, stack, ItemAltFunction.values()[altFunction]);
            return true;
        }
        return false;
    }
}
