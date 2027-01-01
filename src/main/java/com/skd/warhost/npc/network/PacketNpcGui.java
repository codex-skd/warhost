package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Port-only replacement for the 1.12 central openGui call: the client asks the server to open a
 * NPC menu (inventory, creative controls, trade or bard). Registered as a C2S payload.
 */
public class PacketNpcGui extends PacketBase {
    public static final Type<PacketNpcGui> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "npc_gui"));
    public static final StreamCodec<FriendlyByteBuf, PacketNpcGui> STREAM_CODEC = codec(PacketNpcGui::new);

    private int entityId;
    private int guiId;

    public PacketNpcGui() {
    }

    public PacketNpcGui(int entityId, int guiId) {
        this.entityId = entityId;
        this.guiId = guiId;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeVarInt(guiId);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        entityId = buffer.readVarInt();
        guiId = buffer.readVarInt();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketNpcGui payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(payload.entityId);
            if (entity instanceof NpcBase npc) {
                AWNPCMenus.openNpc(context.player(), npc, payload.guiId);
            }
        });
    }
}
