package com.skd.warhost.structure.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileLootBasket extends TileAdvancedLootChest {
    public TileLootBasket(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileLootBasket(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.LOOT_BASKET_BE.get(), pos, state);
    }

    public void onBlockBroken() {
        if (getLevel() != null && !getLevel().isClientSide()) {
            net.minecraft.world.Containers.dropContents(getLevel(), worldPosition, this);
        }
    }
}
