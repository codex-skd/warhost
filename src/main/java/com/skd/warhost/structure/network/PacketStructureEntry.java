package com.skd.warhost.structure.network;

import com.skd.warhost.core.network.PacketBase;
import com.skd.warhost.structure.gamedata.ClientStructureMap;
import com.skd.warhost.structure.gamedata.StructureEntry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client-bound structure map entry (1.12 PacketStructureEntry). */
public class PacketStructureEntry extends PacketBase {
    public static final Type<PacketStructureEntry> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("warhost", "structure_entry"));
    public static final StreamCodec<FriendlyByteBuf, PacketStructureEntry> STREAM_CODEC = codec(PacketStructureEntry::new);

    private int dimension;
    private int cx;
    private int cz;
    private StructureEntry entry = new StructureEntry();

    public PacketStructureEntry() {
    }

    public PacketStructureEntry(int dimension, int cx, int cz, StructureEntry entry) {
        this.dimension = dimension;
        this.cx = cx;
        this.cz = cz;
        this.entry = entry;
    }

    @Override
    protected void write(FriendlyByteBuf buffer) {
        buffer.writeInt(dimension);
        buffer.writeInt(cx);
        buffer.writeInt(cz);
        CompoundTag tag = new CompoundTag();
        entry.writeToNBT(tag);
        buffer.writeNbt(tag);
    }

    @Override
    protected void read(FriendlyByteBuf buffer) {
        dimension = buffer.readInt();
        cx = buffer.readInt();
        cz = buffer.readInt();
        entry = new StructureEntry();
        CompoundTag tag = buffer.readNbt();
        if (tag != null) {
            entry.readFromNBT(tag);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PacketStructureEntry payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientStructureMap.INSTANCE.setGeneratedAt(payload.dimension, payload.cx, payload.cz, payload.entry));
    }
}
