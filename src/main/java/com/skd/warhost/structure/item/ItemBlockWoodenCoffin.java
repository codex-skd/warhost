package com.skd.warhost.structure.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.block.BlockWoodenCoffin;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class ItemBlockWoodenCoffin extends BlockItem {
    public ItemBlockWoodenCoffin(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public static BlockWoodenCoffin.Variant getVariant(ItemStack stack) {
        return ItemData.tag(stack).contains("variant")
                ? BlockWoodenCoffin.Variant.fromName(ItemData.tag(stack).getString("variant"))
                : BlockWoodenCoffin.Variant.getDefault();
    }

    public static ItemStack getVariantStack(BlockCoffin.IVariant variant) {
        ItemStack stack = new ItemStack(Registration.WOODEN_COFFIN_ITEM.get());
        ItemData.putString(stack, "variant", variant.getName());
        return stack;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (!super.canPlace(context, state)) {
            return false;
        }
        net.minecraft.core.BlockPos pos = context.getClickedPos();
        return BlockWoodenCoffin.canPlaceHorizontal(context.getLevel(), pos, context.getClickedFace(), context.getPlayer())
                || com.skd.warhost.structure.util.MultiBlockHelper.canPlaceVertical(context.getLevel(), pos, context.getClickedFace(), 3);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return ItemData.tag(stack).contains("variant")
                ? super.getDescriptionId(stack) + "." + getVariant(stack).getName() : super.getDescriptionId(stack);
    }
}
