package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileStake;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockStake extends BlockBaseStructure implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty VISIBLE = BooleanProperty.create("visible");
    public static final EnumProperty<Part> TOP_BOTTOM_PART = EnumProperty.create("part", Part.class);
    public static final BooleanProperty ON_FIRE = BooleanProperty.create("on_fire");

    public BlockStake(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(VISIBLE, true).setValue(TOP_BOTTOM_PART, Part.BOTTOM).setValue(ON_FIRE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, VISIBLE, TOP_BOTTOM_PART, ON_FIRE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = placer.getDirection().getOpposite();
        world.setBlock(pos.above(2), state.setValue(FACING, facing).setValue(TOP_BOTTOM_PART, Part.TOP).setValue(VISIBLE, false), 3);
        world.setBlock(pos.above(), state.setValue(FACING, facing).setValue(TOP_BOTTOM_PART, Part.TOP).setValue(VISIBLE, true), 3);
        world.setBlock(pos, state.setValue(FACING, facing).setValue(TOP_BOTTOM_PART, Part.BOTTOM).setValue(VISIBLE, true), 3);
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && state.is(this)) {
            if (state.getValue(TOP_BOTTOM_PART) == Part.BOTTOM) {
                world.setBlock(pos.above(2), Blocks.AIR.defaultBlockState(), 3);
                world.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
            } else {
                for (int i = 1; i < 3; i++) {
                    BlockPos candidate = pos.below(i);
                    BlockState candidateState = world.getBlockState(candidate);
                    if (!candidateState.is(this)) {
                        break;
                    }
                    if (candidateState.getValue(TOP_BOTTOM_PART) == Part.BOTTOM) {
                        world.setBlock(candidate, Blocks.AIR.defaultBlockState(), 3);
                        break;
                    }
                }
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileStake(Registration.STAKE_BE.get(), pos, state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(TOP_BOTTOM_PART) == Part.BOTTOM) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                                new com.skd.warhost.structure.container.ContainerStake(id, inventory, pos),
                                net.minecraft.network.chat.Component.translatable("container.warhost.stake")),
                        (net.minecraft.network.FriendlyByteBuf buffer) -> buffer.writeBlockPos(pos));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(VISIBLE) ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.getValue(TOP_BOTTOM_PART) != Part.BOTTOM || !state.getValue(VISIBLE)) {
            return java.util.List.of();
        }
        return super.getDrops(state, params);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(TOP_BOTTOM_PART) == Part.BOTTOM) {
            return box(6, 0, 6, 10, 16, 10);
        }
        return state.getValue(VISIBLE) ? box(3, 0, 0, 13, 16, 11) : box(6, 0, 6, 10, 16, 10);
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
