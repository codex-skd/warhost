package com.skd.warhost.structure.block;

import com.skd.warhost.structure.util.RotationLimit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Base for chair-like blocks that seat the player on use (1.12 BlockSeat). */
public abstract class BlockSeat extends BlockBaseStructure {
    private static final double DEFAULT_SEAT_OFFSET = 0.5;

    protected BlockSeat(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            SeatEntity.sit(level, pos, getSeatOffset(), player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    protected double getSeatOffset() {
        return DEFAULT_SEAT_OFFSET;
    }

    public abstract RotationLimit getRotationLimit(Level world, BlockPos seatPos, BlockState state);

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }
}
