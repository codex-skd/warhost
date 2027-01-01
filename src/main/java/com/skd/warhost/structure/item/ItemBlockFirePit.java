package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemBlockFirePit extends BlockItem {
    public ItemBlockFirePit(net.minecraft.world.level.block.Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        var tag = ItemData.tag(stack);
        return super.getDescriptionId(stack) + "." + tag.getString("variant")
                + (tag.getBoolean("lit") ? ".lit" : ".unlit");
    }
}
