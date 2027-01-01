package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileAltarCandle extends TileColored {
    private static final String FLAME_COLOR_TAG = "flameColor";
    private static final String FLAME_SMOKE_TAG = "flameSmoke";

    private int flameColor = -1;
    private boolean flameSmoke = false;

    public TileAltarCandle(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileAltarCandle(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.ALTAR_CANDLE_BE.get(), pos, state);
    }

    public int getFlameColor() {
        return flameColor;
    }

    public boolean isFlameSmoke() {
        return flameSmoke;
    }

    @Override
    public void setFromStack(ItemStack stack) {
        super.setFromStack(stack);
        CompoundTag tag = ItemData.tag(stack);
        if (tag.contains(FLAME_COLOR_TAG)) {
            flameColor = tag.getInt(FLAME_COLOR_TAG);
        }
        if (tag.contains(FLAME_SMOKE_TAG)) {
            flameSmoke = tag.getBoolean(FLAME_SMOKE_TAG);
        }
    }

    @Override
    protected void readNBT(CompoundTag compound) {
        super.readNBT(compound);
        if (compound.contains(FLAME_COLOR_TAG)) {
            flameColor = compound.getInt(FLAME_COLOR_TAG);
        }
        flameSmoke = compound.getBoolean(FLAME_SMOKE_TAG);
    }

    @Override
    protected void writeNBT(CompoundTag compound) {
        super.writeNBT(compound);
        if (flameColor != -1) {
            compound.putInt(FLAME_COLOR_TAG, flameColor);
        }
        if (flameSmoke) {
            compound.putBoolean(FLAME_SMOKE_TAG, true);
        }
    }

    @Override
    public ItemStack getPickBlock() {
        ItemStack stack = super.getPickBlock();
        CompoundTag tag = ItemData.tag(stack);
        if (flameColor != -1) {
            tag.putInt(FLAME_COLOR_TAG, flameColor);
        }
        if (flameSmoke) {
            tag.putByte(FLAME_SMOKE_TAG, (byte) 1);
        }
        ItemData.setTag(stack, tag);
        return stack;
    }
}
