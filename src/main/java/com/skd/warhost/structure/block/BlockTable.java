package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import com.skd.warhost.structure.util.WoodVariantHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockTable extends BlockBaseStructure {
    public static final EnumProperty<WoodVariant> VARIANT = EnumProperty.create("variant", WoodVariant.class);
    public static final BooleanProperty LEG_NORTHEAST = BooleanProperty.create("leg_northeast");
    public static final BooleanProperty LEG_NORTHWEST = BooleanProperty.create("leg_northwest");
    public static final BooleanProperty LEG_SOUTHEAST = BooleanProperty.create("leg_southeast");
    public static final BooleanProperty LEG_SOUTHWEST = BooleanProperty.create("leg_southwest");
    private static final VoxelShape TOP = box(0, 14, 0, 16, 16, 16);

    public BlockTable(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(VARIANT, WoodVariant.OAK)
                .setValue(LEG_NORTHEAST, false).setValue(LEG_NORTHWEST, false)
                .setValue(LEG_SOUTHEAST, false).setValue(LEG_SOUTHWEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, LEG_NORTHEAST, LEG_NORTHWEST, LEG_SOUTHEAST, LEG_SOUTHWEST);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        world.setBlock(pos, updateLegs(state.setValue(VARIANT, WoodVariantHelper.getVariant(stack)), world, pos), 3);
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        world.setBlock(pos, updateLegs(state, world, pos), 3);
    }

    private BlockState updateLegs(BlockState state, Level world, BlockPos pos) {
        boolean north = world.getBlockState(pos.north()).is(this);
        boolean east = world.getBlockState(pos.east()).is(this);
        boolean south = world.getBlockState(pos.south()).is(this);
        boolean west = world.getBlockState(pos.west()).is(this);
        return state.setValue(LEG_NORTHEAST, !(north || east))
                .setValue(LEG_SOUTHEAST, !(south || east))
                .setValue(LEG_SOUTHWEST, !(south || west))
                .setValue(LEG_NORTHWEST, !(north || west));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = TOP;
        if (state.getValue(LEG_NORTHEAST)) shape = Shapes.or(shape, box(14, 0, 0, 16, 14, 2));
        if (state.getValue(LEG_NORTHWEST)) shape = Shapes.or(shape, box(0, 0, 0, 2, 14, 2));
        if (state.getValue(LEG_SOUTHEAST)) shape = Shapes.or(shape, box(14, 0, 14, 16, 14, 16));
        if (state.getValue(LEG_SOUTHWEST)) shape = Shapes.or(shape, box(0, 0, 14, 2, 14, 16));
        return shape;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack stack = new ItemStack(Registration.TABLE_ITEM.get());
        ItemData.putString(stack, "variant", state.getValue(VARIANT).getName());
        return List.of(stack);
    }
}
