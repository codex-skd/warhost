package com.skd.warhost.structure.util;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Block highlight payload used by the scanner/validation overlays. */
public class BlockHighlightInfo {
    private BlockPos pos = BlockPos.ZERO;
    private int color = 0xffffffff;
    private int duration = 100;

    public BlockHighlightInfo() {
    }

    public BlockHighlightInfo(BlockPos pos, int color, int duration) {
        this.pos = pos;
        this.color = color;
        this.duration = duration;
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getColor() {
        return color;
    }

    public int getDuration() {
        return duration;
    }

    public void serializeToBuffer(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeInt(color);
        buffer.writeInt(duration);
    }

    public static BlockHighlightInfo deserializeFromBuffer(FriendlyByteBuf buffer) {
        return new BlockHighlightInfo(buffer.readBlockPos(), buffer.readInt(), buffer.readInt());
    }
}
