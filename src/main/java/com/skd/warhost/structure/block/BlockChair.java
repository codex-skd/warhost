package com.skd.warhost.structure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Two-block-tall Ancient Warfare chair. The lower half carries the seat, the upper half is the
 * backrest. Template conversion places both halves as independent cells, so this block deliberately
 * does not implement canSurvive/updateShape: a half is never removed by a neighbour update, only the
 * partner is removed from onRemove/playerWillDestroy. That keeps the structure builder safe when it
 * sets the two cells in any order, while still breaking both halves together.
 */
public class BlockChair extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ChairVariant> VARIANT = EnumProperty.create("variant", ChairVariant.class);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape LOWER_SHAPE = Shapes.or(
            // Seat slab.
            Shapes.box(2.0 / 16.0, 9.0 / 16.0, 2.0 / 16.0, 14.0 / 16.0, 11.0 / 16.0, 14.0 / 16.0),
            // Single pedestal instead of four legs; good enough for collision and outline.
            Shapes.box(4.0 / 16.0, 0.0, 4.0 / 16.0, 12.0 / 16.0, 9.0 / 16.0, 12.0 / 16.0));

    public BlockChair(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(VARIANT, ChairVariant.OAK)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, VARIANT, HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1) return null;
        if (!level.getBlockState(pos.above()).canBeReplaced(context)) return null;
        // The chair faces the player, i.e. opposite to the direction the player is looking.
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(VARIANT, ChairVariant.OAK)
                .setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        BlockPos upperPos = pos.above();
        if (level.getBlockState(upperPos).canBeReplaced()) {
            level.setBlock(upperPos, state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ChairSeatEntity.sit(level, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && state.is(this)) {
            DoubleBlockHalf otherHalf = state.getValue(HALF).getOtherHalf();
            BlockPos otherPos = pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN);
            BlockState other = level.getBlockState(otherPos);
            if (other.is(this) && other.getValue(HALF) == otherHalf) {
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // The loot table only drops for the LOWER half, so breaking the backrest has to drop the
        // lower half's loot explicitly. The default playerDestroy for the UPPER half then drops
        // nothing and onRemove removes the lower half.
        if (!level.isClientSide() && state.getValue(HALF) == DoubleBlockHalf.UPPER && !player.isCreative()) {
            BlockPos lowerPos = pos.below();
            BlockState lower = level.getBlockState(lowerPos);
            if (lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) {
                Block.dropResources(lower, level, lowerPos, null, player, player.getMainHandItem());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER_SHAPE : upperShape(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    /** Thin backrest on the back edge (opposite to FACING) of the upper cell. */
    private static VoxelShape upperShape(Direction facing) {
        double min = 1.0 / 16.0;
        double max = 15.0 / 16.0;
        double near = 0.0;
        double far = 3.0 / 16.0;
        return switch (facing) {
            case EAST -> Shapes.box(near, 0.0, min, far, 9.0 / 16.0, max);
            case WEST -> Shapes.box(13.0 / 16.0, 0.0, min, 1.0, 9.0 / 16.0, max);
            case SOUTH -> Shapes.box(min, 0.0, near, max, 9.0 / 16.0, far);
            default -> Shapes.box(min, 0.0, 13.0 / 16.0, max, 9.0 / 16.0, 1.0);
        };
    }
}
