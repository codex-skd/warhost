package com.skd.warhost.structure.block;

import com.skd.warhost.structure.tile.TileMulti;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Base for blocks made of a visible part plus invisible companion cells (1.12 BlockMulti). */
public abstract class BlockMulti<T extends TileMulti> extends BlockBaseStructure implements EntityBlock {
    public static final BooleanProperty INVISIBLE = BooleanProperty.create("invisible");

    protected BlockMulti(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INVISIBLE);
    }

    protected BlockState withAdditionalProperties(BlockState state) {
        return state;
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return withAdditionalProperties(defaultBlockState());
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof TileMulti) {
            @SuppressWarnings("unchecked") T multi = (T) be;
            setPlacementProperties(world, pos, placer, stack, multi);
            multi.setPlacementDirection(world, pos, state, placer.getDirection(), placer.getYRot());
            placeInvisibleBlocks(world, state, multi);
            multi.setMainPosOnAdditionalBlocks();
        }
    }

    private void placeInvisibleBlocks(Level world, BlockState state, TileMulti te) {
        for (BlockPos additionalPos : te.getAdditionalPositions(state)) {
            world.setBlock(additionalPos, withAdditionalProperties(defaultBlockState()).setValue(INVISIBLE, true), 3);
        }
    }

    protected abstract void setPlacementProperties(Level world, BlockPos pos, net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack, T te);
}
