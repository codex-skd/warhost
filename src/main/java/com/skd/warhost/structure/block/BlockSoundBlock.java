package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileSoundBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlockSoundBlock extends BlockBaseStructure implements EntityBlock {
    public BlockSoundBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileSoundBlock(Registration.SOUND_BLOCK_BE.get(), pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Registration.SOUND_BLOCK_BE.get()
                ? (lvl, pos, st, be) -> TileSoundBlock.tick(lvl, pos, st, (TileSoundBlock) be)
                : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof BlockItem && world.getBlockEntity(pos) instanceof TileSoundBlock soundBlock) {
            soundBlock.setDisguiseState(stack);
        }
        openMenu(world, pos, player);
        return ItemInteractionResult.sidedSuccess(world.isClientSide());
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        openMenu(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    private static void openMenu(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                            new com.skd.warhost.structure.container.ContainerSoundBlock(id, inventory, pos),
                            net.minecraft.network.chat.Component.translatable("container.warhost.sound_block")),
                    (net.minecraft.network.FriendlyByteBuf buffer) -> buffer.writeBlockPos(pos));
            if (player.containerMenu instanceof com.skd.warhost.structure.container.ContainerSoundBlock container) {
                container.sendInitData();
            }
        }
    }
}
