package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.tile.TileSoundBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-bound per-player sound block play state (1.12 PacketSoundBlockPlayerSpecValues). */
public class PacketSoundBlockPlayerSpecValues extends PacketBase {
    public static final Type<PacketSoundBlockPlayerSpecValues> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "sound_block_values"));
    public static final StreamCodec<FriendlyByteBuf, PacketSoundBlockPlayerSpecValues> STREAM_CODEC = codec(PacketSoundBlockPlayerSpecValues::new);

    private BlockPos tilePos = BlockPos.ZERO;
    private boolean stopped;
    private long lastTimePlayerNear;
    private int numberOfTimesRepeated;

    public PacketSoundBlockPlayerSpecValues() {
    }

    public PacketSoundBlockPlayerSpecValues(BlockPos tilePos, TileSoundBlock.PersistentValues values) {
        this.tilePos = tilePos;
        this.stopped = values.isStopped();
        this.lastTimePlayerNear = values.getLastTimePlayerNear();
        this.numberOfTimesRepeated = values.getNumberOfTimesRepeated();
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(tilePos);
        buffer.writeBoolean(stopped);
        buffer.writeLong(lastTimePlayerNear);
        buffer.writeInt(numberOfTimesRepeated);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        tilePos = buffer.readBlockPos();
        stopped = buffer.readBoolean();
        lastTimePlayerNear = buffer.readLong();
        numberOfTimesRepeated = buffer.readInt();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketSoundBlockPlayerSpecValues payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player.level().getBlockEntity(payload.tilePos) instanceof TileSoundBlock tile) {
                tile.updatePlayerSpecValues(player.getUUID(), payload.stopped, payload.lastTimePlayerNear, payload.numberOfTimesRepeated);
            }
        });
    }
}
