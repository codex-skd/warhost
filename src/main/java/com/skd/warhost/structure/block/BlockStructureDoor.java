package com.skd.warhost.structure.block;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class BlockStructureDoor extends DoorBlock {
    public BlockStructureDoor(BlockBehaviour.Properties properties) {
        super(BlockSetType.OAK, properties);
    }
}
