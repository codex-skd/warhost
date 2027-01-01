package com.skd.warhost.automation.network;

import com.skd.warhost.automation.init.AWAutomationMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client request to open one of the automation GUIs that is not reachable by a direct block click. */
public record PacketAutomationGui(BlockPos pos, String action) implements CustomPacketPayload {
    public static final Type<PacketAutomationGui> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "automation_gui"));

    public static final StreamCodec<FriendlyByteBuf, PacketAutomationGui> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBlockPos(payload.pos());
                buf.writeUtf(payload.action());
            },
            buf -> new PacketAutomationGui(buf.readBlockPos(), buf.readUtf())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketAutomationGui payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                switch (payload.action()) {
                    case "worksite" -> AWAutomationMenus.openWorksite(player, payload.pos());
                    case "worksite_bounds" -> AWAutomationMenus.openWorksiteBounds(player, payload.pos());
                    case "worksite_sides" -> AWAutomationMenus.openWorksiteInventorySides(player, payload.pos());
                    case "quarry_bounds" -> AWAutomationMenus.openQuarryBounds(player, payload.pos());
                    case "animal_control" -> AWAutomationMenus.openAnimalControl(player, payload.pos());
                    case "fish_control" -> AWAutomationMenus.openFishControl(player, payload.pos());
                    default -> {
                    }
                }
            }
        });
    }

    public static void send(String action, BlockPos pos) {
        com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketAutomationGui(pos, action));
    }
}
