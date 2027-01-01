package com.skd.warhost.structure.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockGravestone extends BlockItem {
    public ItemBlockGravestone(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public static int getVariant(ItemStack stack) {
        int variant = ItemData.tag(stack).getInt("variant");
        return variant <= 0 ? 1 : variant;
    }

    public static ItemStack getVariantStack(int variant) {
        ItemStack stack = new ItemStack(Registration.GRAVESTONE_ITEM.get());
        ItemData.putInt(stack, "variant", variant);
        return stack;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return ItemData.tag(stack).contains("variant") ? "tile.gravestone." + getVariant(stack) + ".name" : super.getDescriptionId(stack);
    }
}
