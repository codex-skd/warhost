package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockBrazierEmber extends BlockItem {
    public ItemBlockBrazierEmber(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + (ItemData.tag(stack).getBoolean("lit") ? ".lit" : ".unlit");
    }
}
