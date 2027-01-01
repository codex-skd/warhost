package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import com.skd.warhost.structure.util.RotationLimit;
import com.skd.warhost.structure.util.WoodVariantHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockBench extends BlockSeat {
    public static final EnumProperty<WoodVariant> VARIANT = EnumProperty.create("variant", WoodVariant.class);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final EnumProperty<Legs> LEGS = EnumProperty.create("legs", Legs.class);

    public BlockBench(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(VARIANT, WoodVariant.OAK)
                .setValue(AXIS, Direction.Axis.X).setValue(LEGS, Legs.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(VARIANT, AXIS, LEGS);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        Direction.Axis axis = placer.getDirection().getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        world.setBlock(pos, state.setValue(VARIANT, WoodVariantHelper.getVariant(stack)).setValue(AXIS, axis), 3);
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, net.minecraft.world.level.block.Block block, BlockPos fromPos, boolean isMoving) {
        world.setBlock(pos, state.setValue(LEGS, getLegs(state, world, pos)), 3);
    }

    private Legs getLegs(BlockState state, Level world, BlockPos pos) {
        if (state.getValue(AXIS) == Direction.Axis.X) {
            boolean west = isSameAxisBench(state, world, pos.west());
            boolean east = isSameAxisBench(state, world, pos.east());
            if (west && !east) return Legs.LEFT;
            if (!west && east) return Legs.RIGHT;
            if (!west) return Legs.BOTH;
        } else {
            boolean south = isSameAxisBench(state, world, pos.south());
            boolean north = isSameAxisBench(state, world, pos.north());
            if (north && !south) return Legs.RIGHT;
            if (!north && south) return Legs.LEFT;
            if (!north) return Legs.BOTH;
        }
        return Legs.NONE;
    }

    private boolean isSameAxisBench(BlockState thisState, Level world, BlockPos neighborPos) {
        BlockState neighborState = world.getBlockState(neighborPos);
        return neighborState.is(this) && thisState.getValue(AXIS) == neighborState.getValue(AXIS);
    }

    @Override
    protected double getSeatOffset() {
        return 0.35;
    }

    @Override
    public RotationLimit getRotationLimit(Level world, BlockPos pos, BlockState state) {
        return RotationLimit.NO_LIMIT;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? box(0, 0, 3, 16, 9, 13) : box(3, 0, 0, 13, 9, 16);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack stack = new ItemStack(Registration.BENCH_ITEM.get());
        ItemData.putString(stack, "variant", state.getValue(VARIANT).getName());
        return List.of(stack);
    }

    public enum Legs implements StringRepresentable {
        NONE("none"), LEFT("left"), RIGHT("right"), BOTH("both");

        private final String name;

        Legs(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
