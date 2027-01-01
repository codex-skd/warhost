package com.skd.warhost.core.item;

import com.skd.warhost.core.block.BlockRotationHandler;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableBlock;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.owner.IOwnable;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ItemBlockRotatableMetaTile extends ItemBlockBase {
    public static final String META_TAG = "meta";

    private final IRotatableBlock rotatable;

    public ItemBlockRotatableMetaTile(Block block, Properties properties) {
        super(block, properties);
        if (!(block instanceof IRotatableBlock)) {
            throw new IllegalArgumentException("Must be a rotatable block!!");
        }
        this.rotatable = (IRotatableBlock) block;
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
            BlockEntity te = context.getLevel().getBlockEntity(pos);
            if (te instanceof IOwnable ownable && context.getPlayer() != null) {
                ownable.setOwner(context.getPlayer());
            }
            if (te instanceof IRotatableTile rotatableTile && context.getPlayer() != null) {
                rotatableTile.setPrimaryFacing(BlockRotationHandler.getFaceForPlacement(context.getPlayer(), rotatable, context.getClickedFace()));
            }
            BlockTools.notifyBlockUpdate(context.getLevel(), pos);
        }
        return result;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "." + getMeta(stack);
    }

    public static int getMeta(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getInt(META_TAG);
    }
}
