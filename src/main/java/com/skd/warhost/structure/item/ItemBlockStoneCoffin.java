package com.skd.warhost.structure.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.block.BlockStoneCoffin;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public class ItemBlockStoneCoffin extends BlockItem {
    public ItemBlockStoneCoffin(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public static BlockStoneCoffin.Variant getVariant(ItemStack stack) {
        return ItemData.tag(stack).contains("variant")
                ? BlockStoneCoffin.Variant.fromName(ItemData.tag(stack).getString("variant"))
                : BlockStoneCoffin.Variant.getDefault();
    }

    public static ItemStack getVariantStack(BlockCoffin.IVariant variant) {
        ItemStack stack = new ItemStack(Registration.STONE_COFFIN_ITEM.get());
        ItemData.putString(stack, "variant", variant.getName());
        return stack;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (!super.canPlace(context, state)) {
            return false;
        }
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();
        for (int offset = 1; offset < 4; offset++) {
            if (!com.skd.warhost.structure.util.MultiBlockHelper.mayPlaceAt(context.getLevel(), pos.relative(facing, offset), context.getClickedFace(), false)) {
                return false;
            }
            if (!com.skd.warhost.structure.util.MultiBlockHelper.mayPlaceAt(context.getLevel(),
                    pos.relative(facing.getCounterClockWise()).relative(facing, offset), context.getClickedFace(), false)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return ItemData.tag(stack).contains("variant")
                ? super.getDescriptionId(stack) + "." + getVariant(stack).getName() : super.getDescriptionId(stack);
    }
}
