package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemBlockColored extends BlockItem {
    private static final String DYE_COLOR_TAG = "dyeColor";
    private static final String COLOR_TAG = "color";

    public ItemBlockColored(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    public int getColor(ItemStack stack) {
        var tag = ItemData.tag(stack);
        if (tag.contains(COLOR_TAG)) {
            return tag.getInt(COLOR_TAG);
        }
        if (tag.contains(DYE_COLOR_TAG)) {
            return net.minecraft.world.item.DyeColor.byId(tag.getInt(DYE_COLOR_TAG)).getTextColor();
        }
        return 0xFFFFFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        var tag = ItemData.tag(stack);
        if (tag.contains(COLOR_TAG)) {
            tooltip.add(Component.literal("#" + Integer.toHexString(tag.getInt(COLOR_TAG))).withStyle(ChatFormatting.GRAY));
        }
    }
}
