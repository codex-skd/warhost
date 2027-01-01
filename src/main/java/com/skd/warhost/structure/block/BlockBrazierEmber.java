package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockBrazierEmber extends BlockBaseStructure {
    public static final String LIT_TAG = "lit";
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public BlockBrazierEmber(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIT, ItemData.tag(context.getItemInHand()).getBoolean(LIT_TAG));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LIT) && isFireStarter(stack)) {
            if (!world.isClientSide()) {
                world.setBlock(pos, state.setValue(LIT, true), 3);
                if (stack.isDamageableItem()) {
                    stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                }
                world.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1, 1);
            }
            return ItemInteractionResult.sidedSuccess(world.isClientSide());
        } else if (state.getValue(LIT) && stack.is(Items.WATER_BUCKET)) {
            if (!world.isClientSide()) {
                world.setBlock(pos, state.setValue(LIT, false), 3);
                if (!player.isCreative()) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                world.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, 1);
            }
            return ItemInteractionResult.sidedSuccess(world.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private boolean isFireStarter(ItemStack heldItem) {
        return heldItem.is(Items.FLINT_AND_STEEL) || heldItem.is(Items.TORCH);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack stack = new ItemStack(Registration.BRAZIER_EMBER_ITEM.get());
        ItemData.putBoolean(stack, LIT_TAG, false);
        return List.of(stack);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(0, 0, 0, 16, 14.1, 16);
    }
}
