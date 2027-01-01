package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileCoffin;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.Map;

public abstract class BlockCoffin<T extends TileCoffin> extends BlockMulti<T> {
    protected BlockCoffin(Properties properties) {
        super(properties);
    }

    @Override
    public <U extends BlockEntity> BlockEntityTicker<U> getTicker(Level level, BlockState state, BlockEntityType<U> type) {
        return type == Registration.WOODEN_COFFIN_BE.get() || type == Registration.STONE_COFFIN_BE.get()
                ? (tickLevel, pos, tickState, be) -> TileCoffin.tick(tickLevel, pos, tickState, (TileCoffin) be)
                : null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(INVISIBLE) ? RenderShape.INVISIBLE : RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TileCoffin coffin) {
            coffin.onBlockBroken(state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof TileCoffin coffin) {
            coffin.open();
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(0, 0, 0, 16, 14.1, 16);
    }

    public enum CoffinDirection implements StringRepresentable {
        NORTH(0, "north", net.minecraft.core.Direction.NORTH),
        EAST(90, "east", net.minecraft.core.Direction.EAST),
        SOUTH(180, "south", net.minecraft.core.Direction.SOUTH),
        WEST(270, "west", net.minecraft.core.Direction.WEST),
        NORTH_EAST(45, "north_east", net.minecraft.core.Direction.NORTH),
        SOUTH_EAST(135, "south_east", net.minecraft.core.Direction.NORTH),
        SOUTH_WEST(225, "south_west", net.minecraft.core.Direction.NORTH),
        NORTH_WEST(315, "north_west", net.minecraft.core.Direction.NORTH);

        private final int rotationAngle;
        private final String name;
        private final net.minecraft.core.Direction facing;

        CoffinDirection(int rotationAngle, String name, net.minecraft.core.Direction facing) {
            this.rotationAngle = rotationAngle;
            this.name = name;
            this.facing = facing;
        }

        public static CoffinDirection fromYaw(float rotationYaw) {
            return fromRotation((int) wrapTo360(rotationYaw + 180 + 23) / 45 * 45);
        }

        private static float wrapTo360(float angle) {
            float result = angle % 360;
            return result < 0 ? result + 360 : result;
        }

        public int getRotationAngle() {
            return rotationAngle;
        }

        public static CoffinDirection fromFacing(net.minecraft.core.Direction facing) {
            return switch (facing) {
                case SOUTH -> SOUTH;
                case EAST -> EAST;
                case WEST -> WEST;
                default -> NORTH;
            };
        }

        public CoffinDirection rotateY() {
            return switch (this) {
                case EAST -> SOUTH;
                case SOUTH -> WEST;
                case WEST -> NORTH;
                case NORTH_EAST -> SOUTH_EAST;
                case SOUTH_EAST -> SOUTH_WEST;
                case SOUTH_WEST -> NORTH_WEST;
                case NORTH_WEST -> NORTH_EAST;
                default -> EAST;
            };
        }

        public net.minecraft.core.Direction getFacing() {
            return facing;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public String getName() {
            return name;
        }

        private static final Map<String, CoffinDirection> NAME_VALUES = new HashMap<>();
        private static final Map<Integer, CoffinDirection> ROTATION_VALUES = new HashMap<>();

        static {
            for (CoffinDirection direction : values()) {
                NAME_VALUES.put(direction.getName(), direction);
                ROTATION_VALUES.put(direction.getRotationAngle(), direction);
            }
        }

        public static CoffinDirection fromName(String name) {
            return NAME_VALUES.getOrDefault(name, NORTH);
        }

        static CoffinDirection fromRotation(int rotationAngle) {
            return ROTATION_VALUES.getOrDefault(rotationAngle, NORTH);
        }
    }

    public interface IVariant extends StringRepresentable {
        String getName();
    }
}
