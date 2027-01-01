package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.init.AWStructureSoundTypes;
import com.skd.warhost.structure.init.AWStructureSounds;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockCoinStack extends BlockBaseStructure {
    public static final String STACK_SIZE_TAG = "size";
    public static final IntegerProperty STACK_SIZE = IntegerProperty.create("size", 8, 64);

    private final java.util.function.Supplier<net.minecraft.world.item.Item> dropItem;

    public BlockCoinStack(Properties properties, java.util.function.Supplier<net.minecraft.world.item.Item> dropItem) {
        super(properties);
        this.dropItem = dropItem;
        registerDefaultState(stateDefinition.any().setValue(STACK_SIZE, 8));
    }

    public BlockCoinStack(Properties properties) {
        this(properties, () -> Registration.COIN_STACK_COPPER_ITEM.get());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STACK_SIZE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        return defaultBlockState().setValue(STACK_SIZE, getCoinStackSize(stack));
    }

    private int getCoinStackSize(ItemStack stack) {
        int size = ItemData.tag(stack).getInt(STACK_SIZE_TAG);
        return size < 8 ? 8 : Math.min(size, 64);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        world.setBlock(pos, state.setValue(STACK_SIZE, getCoinStackSize(stack)), 3);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!world.isClientSide()) {
            int blockStackSize = state.getValue(STACK_SIZE);
            if (stack.is(Items.GOLD_NUGGET) || stack.is(Items.IRON_NUGGET) || stack.is(Items.COPPER_INGOT)) {
                if (stack.getCount() >= 8 && blockStackSize < 64) {
                    world.setBlock(pos, state.setValue(STACK_SIZE, blockStackSize + 8), 3);
                    if (!player.isCreative()) {
                        stack.shrink(8);
                    }
                }
            } else if (blockStackSize > 8) {
                world.setBlock(pos, state.setValue(STACK_SIZE, blockStackSize - 8), 3);
                Containers.dropItemStack(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(dropItem.get()));
            } else {
                world.removeBlock(pos, false);
                Containers.dropItemStack(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(dropItem.get()));
            }
            world.playSound(null, pos, AWStructureSounds.COIN_STACK_INTERACT.get(), SoundSource.PLAYERS, 0.5f, 1);
        }
        return ItemInteractionResult.sidedSuccess(world.isClientSide());
    }

    @Override
    public SoundType getSoundType(BlockState state) {
        return AWStructureSoundTypes.coinStack();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int size = state.getValue(STACK_SIZE);
        double height = switch (size) {
            case 16 -> 0.25;
            case 24 -> 0.37;
            case 32 -> 0.57;
            case 40, 48 -> 0.81;
            case 56 -> 0.95;
            case 64 -> 1.0;
            default -> 0.10;
        };
        return box(0, 0, 0, 16, height * 16, 16);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack stack = new ItemStack(dropItem.get());
        ItemData.putInt(stack, STACK_SIZE_TAG, state.getValue(STACK_SIZE));
        return List.of(stack);
    }
}
