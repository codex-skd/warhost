package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.WoodVariantHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class WoodItemBlock extends BlockItem {
    public WoodItemBlock(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "_" + WoodVariantHelper.getVariant(stack).getName();
    }
}
