package com.skd.warhost.structure.item;

import com.skd.warhost.structure.block.BlockTotemPart;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class ItemBlockTotemPart extends BlockItem {
    public ItemBlockTotemPart(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public static BlockTotemPart.Variant getVariant(ItemStack stack) {
        return BlockTotemPart.Variant.fromId(ItemData.tag(stack).getByte("variant"));
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        return super.canPlace(context, state)
                && getVariant(context.getItemInHand()).canPlace(context.getLevel(), context.getClickedPos(), context.getPlayer());
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return ItemData.tag(stack).contains("variant")
                ? super.getDescriptionId(stack) + "." + getVariant(stack).getName() : super.getDescriptionId(stack);
    }
}
