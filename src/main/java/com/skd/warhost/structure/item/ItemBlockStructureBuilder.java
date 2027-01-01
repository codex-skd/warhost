package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemBlockStructureBuilder extends BlockItem {
    private static final String STRUCTURE_NAME_TAG = "structureName";

    public ItemBlockStructureBuilder(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String name = ItemData.tag(stack).getString(STRUCTURE_NAME_TAG);
        tooltip.add(Component.translatable("guistrings.structure.structure_name").append(": " + (name.isEmpty() ? "corrupt_item" : name)));
    }
}
