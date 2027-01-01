package com.skd.warhost.automation.block;

import com.skd.warhost.automation.tile.worksite.TileOreProcessor;

/** 1.12 BlockOreProcessor. */
public class BlockOreProcessor extends BlockWorksiteBase {
    public BlockOreProcessor(java.util.function.Supplier<? extends net.minecraft.world.level.block.entity.BlockEntityType<?>> type) {
        super(type);
    }

    public static BlockOreProcessor create() {
        return new BlockOreProcessor(() -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                .of((pos, state) -> new TileOreProcessor(null, pos, state)).build(null));
    }
}
