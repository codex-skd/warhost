package com.skd.warhost.structure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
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

public class BlockStretchingRack extends BlockBaseStructure {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty VISIBLE = BooleanProperty.create("visible");
    public static final EnumProperty<RackPart> PART = EnumProperty.create("part", RackPart.class);

    public BlockStretchingRack(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(VISIBLE, true).setValue(PART, RackPart.SOUTH));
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
        Direction facing = placer.getDirection();
        BlockState placeState = state.setValue(FACING, facing.getOpposite());
        world.setBlock(pos, placeState.setValue(PART, RackPart.SOUTH).setValue(VISIBLE, true), 3);
        world.setBlock(pos.relative(facing), placeState.setValue(PART, RackPart.SOUTH).setValue(VISIBLE, false), 3);
        world.setBlock(pos.relative(facing, 2), placeState.setValue(PART, RackPart.NORTH).setValue(VISIBLE, true), 3);
        world.setBlock(pos.relative(facing, 3), placeState.setValue(PART, RackPart.NORTH).setValue(VISIBLE, false), 3);
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && state.is(this)) {
            Direction facing = state.getValue(FACING).getOpposite();
            if (state.getValue(PART) == RackPart.SOUTH && state.getValue(VISIBLE)) {
                for (int i = 1; i < 4; i++) {
                    BlockPos other = pos.relative(facing, i);
                    if (world.getBlockState(other).is(this)) {
                        world.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            } else {
                for (int i = 1; i < 4; i++) {
                    BlockPos candidate = pos.relative(facing.getOpposite(), i);
                    BlockState candidateState = world.getBlockState(candidate);
                    if (!candidateState.is(this)) {
                        break;
                    }
                    if (candidateState.getValue(PART) == RackPart.SOUTH && candidateState.getValue(VISIBLE)) {
                        world.setBlock(candidate, Blocks.AIR.defaultBlockState(), 3);
                        break;
                    }
                }
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.getValue(PART) != RackPart.SOUTH || !state.getValue(VISIBLE)) {
            return java.util.List.of();
        }
        return super.getDrops(state, params);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? box(1, 0, 0, 15, 17, 16) : box(0, 0, 1, 16, 17, 15);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    public enum RackPart implements StringRepresentable {
        NORTH("north"), SOUTH("south");

        private final String name;

        RackPart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
