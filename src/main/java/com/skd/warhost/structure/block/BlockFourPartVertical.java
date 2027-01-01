package com.skd.warhost.structure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Four-cell vertical decoration (post, cage, gibbet). */
public abstract class BlockFourPartVertical extends BlockBaseStructure {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty VISIBLE = BooleanProperty.create("visible");
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    protected BlockFourPartVertical(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(VISIBLE, true).setValue(PART, Part.BOTTOM));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, VISIBLE, PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = placer.getDirection().getOpposite();
        world.setBlock(pos, state.setValue(FACING, facing).setValue(PART, Part.BOTTOM).setValue(VISIBLE, true), 3);
        world.setBlock(pos.above(), state.setValue(FACING, facing).setValue(PART, Part.BOTTOM).setValue(VISIBLE, false), 3);
        world.setBlock(pos.above(2), state.setValue(FACING, facing).setValue(PART, Part.TOP).setValue(VISIBLE, true), 3);
        world.setBlock(pos.above(3), state.setValue(FACING, facing).setValue(PART, Part.TOP).setValue(VISIBLE, false), 3);
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && state.is(this)) {
            if (state.getValue(PART) == Part.BOTTOM && state.getValue(VISIBLE)) {
                for (int i = 1; i < 4; i++) {
                    BlockPos other = pos.above(i);
                    if (world.getBlockState(other).is(this)) {
                        world.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            } else {
                for (int i = 1; i < 4; i++) {
                    BlockPos candidate = pos.below(i);
                    BlockState candidateState = world.getBlockState(candidate);
                    if (!candidateState.is(this)) {
                        break;
                    }
                    if (candidateState.getValue(PART) == Part.BOTTOM && candidateState.getValue(VISIBLE)) {
                        world.setBlock(candidate, Blocks.AIR.defaultBlockState(), 3);
                        break;
                    }
                }
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getPartShape(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getPartShape(state);
    }

    protected abstract VoxelShape getPartShape(BlockState state);

    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.getValue(PART) != Part.BOTTOM || !state.getValue(VISIBLE)) {
            return java.util.List.of();
        }
        return super.getDrops(state, params);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
