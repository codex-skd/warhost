package com.skd.warhost.automation.block;

import net.minecraft.world.level.block.state.BlockState;

/** Named subclasses keep the 1.12 block classes/ids; behaviour lives in the block entity. */
public class BlockTorqueTransport extends BlockTorqueBase {
    public BlockTorqueTransport(java.util.function.Supplier<? extends net.minecraft.world.level.block.entity.BlockEntityType<?>> type) {
        super(type);
    }
}
