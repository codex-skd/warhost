package com.skd.warhost.core.item;

import com.skd.warhost.core.block.BlockRotationHandler;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableBlock;
import com.skd.warhost.core.owner.IOwnable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ItemBlockOwnedRotatable extends ItemBlockBase {
    private final IRotatableBlock rotatable;

    public <T extends Block & IRotatableBlock> ItemBlockOwnedRotatable(T block, Properties properties) {
        super(block, properties);
        this.rotatable = block;
    }

    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        if (state == null) {
            return null;
        }
        LivingEntity placer = context.getPlayer();
        if (placer == null) {
            return state;
        }
        Direction facing = BlockRotationHandler.getFaceForPlacement(placer, rotatable, context.getClickedFace());
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        if (result.consumesAction()) {
            BlockPos pos = context.getClickedPos();
            if (context.getPlayer() != null && context.getLevel().getBlockEntity(pos) instanceof IOwnable ownable) {
                ownable.setOwner(context.getPlayer());
            }
        }
        return result;
    }
}
