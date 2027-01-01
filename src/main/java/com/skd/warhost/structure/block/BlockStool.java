package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import com.skd.warhost.structure.util.RotationLimit;
import com.skd.warhost.structure.util.WoodVariantHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockStool extends BlockSeat {
    public static final EnumProperty<WoodVariant> VARIANT = EnumProperty.create("variant", WoodVariant.class);
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 9, 13);

    public BlockStool(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(VARIANT, WoodVariant.OAK));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        world.setBlock(pos, state.setValue(VARIANT, WoodVariantHelper.getVariant(stack)), 3);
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
        return SHAPE;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack stack = new ItemStack(Registration.STOOL_ITEM.get());
        ItemData.putString(stack, "variant", state.getValue(VARIANT).getName());
        return List.of(stack);
    }
}
