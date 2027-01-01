package com.skd.warhost.automation.item;

import com.skd.warhost.core.item.ItemBlockOwnedRotatable;
import com.skd.warhost.core.item.ItemBlockBase;
import net.minecraft.world.level.block.Block;

/** 1.12 ItemBlockWorksiteStatic; work bounds are applied by the block entity defaults. */
public class ItemBlockWorksiteStatic extends ItemBlockOwnedRotatable {
    public <T extends Block & com.skd.warhost.core.block.BlockRotationHandler.IRotatableBlock> ItemBlockWorksiteStatic(T block, Properties properties) {
        super(block, properties);
    }
}
