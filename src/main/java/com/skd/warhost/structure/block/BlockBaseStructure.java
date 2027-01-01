package com.skd.warhost.structure.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Common base for the Ancient Warfare structure blocks. */
public class BlockBaseStructure extends Block {
    public BlockBaseStructure(Properties properties) {
        super(properties);
    }

    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        net.minecraft.world.item.Item item = asItem();
        return item == net.minecraft.world.item.Items.AIR ? java.util.List.of() : java.util.List.of(new net.minecraft.world.item.ItemStack(item));
    }
}
