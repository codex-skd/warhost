package com.skd.warhost.structure.tile;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileDecorativeFlag extends TileFlag {
    public TileDecorativeFlag(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileDecorativeFlag(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.DECORATIVE_FLAG_BE.get(), pos, state);
    }

    @Override
    public ItemStack getItemStack() {
        ItemStack stack = new ItemStack(Registration.DECORATIVE_FLAG.get());
        CompoundTag tag = new CompoundTag();
        writeNBT(tag);
        ItemData.setTag(stack, tag);
        return stack;
    }
}
