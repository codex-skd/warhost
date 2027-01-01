package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.item.IExtendedReachWeapon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketExtendedReachAttack: server-side reach validation and attack. */
public class PacketExtendedReachAttack extends PacketBase {
    public static final Type<PacketExtendedReachAttack> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "extended_reach_attack"));
    public static final StreamCodec<FriendlyByteBuf, PacketExtendedReachAttack> STREAM_CODEC =
            codec(PacketExtendedReachAttack::new);

    private int entityId;

    public PacketExtendedReachAttack() {
    }

    public PacketExtendedReachAttack(int entityId) {
        this.entityId = entityId;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        entityId = buffer.readVarInt();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketExtendedReachAttack payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            Entity entity = player.level().getEntity(payload.entityId);
            if (entity == null || entity == player) {
                return;
            }
            if (!(player.getMainHandItem().getItem() instanceof IExtendedReachWeapon weapon)) {
                return;
            }
            if (player.distanceToSqr(entity) > weapon.getReach() * weapon.getReach()) {
                return;
            }
            player.attack(entity);
        });
    }
}
