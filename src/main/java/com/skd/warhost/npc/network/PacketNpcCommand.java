package com.skd.warhost.npc.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.npc.npc_command.NpcCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 1.12 PacketNpcCommand (client to server). */
public class PacketNpcCommand extends PacketBase {
    public static final Type<PacketNpcCommand> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "npc_command"));
    public static final StreamCodec<FriendlyByteBuf, PacketNpcCommand> STREAM_CODEC = codec(PacketNpcCommand::new);

    private NpcCommand.CommandType type = NpcCommand.CommandType.NONE;
    private boolean blockTarget;
    private BlockPos pos = BlockPos.ZERO;
    private int entityId;

    public PacketNpcCommand() {
    }

    public PacketNpcCommand(NpcCommand.CommandType type, int entityId) {
        this.type = type;
        this.entityId = entityId;
    }

    public PacketNpcCommand(NpcCommand.CommandType type, BlockPos pos) {
        this.type = type;
        this.blockTarget = true;
        this.pos = pos;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(type.ordinal());
        buffer.writeBoolean(blockTarget);
        if (blockTarget) {
            buffer.writeBlockPos(pos);
        } else {
            buffer.writeVarInt(entityId);
        }
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        type = NpcCommand.CommandType.values()[buffer.readVarInt()];
        blockTarget = buffer.readBoolean();
        if (blockTarget) {
            pos = buffer.readBlockPos();
        } else {
            entityId = buffer.readVarInt();
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketNpcCommand payload, IPayloadContext context) {
        context.enqueueWork(() -> NpcCommand.handleServerCommand(context.player(), payload.type, payload.blockTarget,
                payload.pos, payload.entityId));
    }
}
