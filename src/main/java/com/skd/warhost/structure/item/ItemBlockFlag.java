package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockFlag extends BlockItem {
    public ItemBlockFlag(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        String name = ItemData.tag(stack).getString("name");
        return name.isEmpty() ? super.getDescriptionId(stack) : super.getDescriptionId(stack) + "." + name;
    }
}
