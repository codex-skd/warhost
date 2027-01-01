package com.skd.warhost.automation.block;

import com.skd.warhost.core.block.BlockBaseCore;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public abstract class BlockBaseAutomation extends BlockBaseCore {
    protected BlockBaseAutomation() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.f).sound(SoundType.WOOD).noOcclusion());
    }
}
