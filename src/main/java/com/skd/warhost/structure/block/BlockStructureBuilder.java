package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileStructureBuilder;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class BlockStructureBuilder extends BlockBaseStructure implements EntityBlock {
    public static final String STRUCTURE_NAME_TAG = "structureName";

    public BlockStructureBuilder(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileStructureBuilder(Registration.STRUCTURE_BUILDER_BE.get(), pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Registration.STRUCTURE_BUILDER_BE.get()
                ? (lvl, pos, st, be) -> TileStructureBuilder.tick(lvl, pos, st, (TileStructureBuilder) be)
                : null;
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (world.getBlockEntity(pos) instanceof TileStructureBuilder builder) {
            builder.setOwner(placer instanceof Player player ? player : null);
            builder.setTemplate(ItemData.tag(stack).getString(STRUCTURE_NAME_TAG), placer.getDirection());
            builder.setProgress(ItemData.tag(stack).getCompound("progress"));
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileStructureBuilder builder) {
            builder.onBlockClicked(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        ItemStack drop = new ItemStack(Registration.STRUCTURE_BUILDER_ITEM.get());
        BlockEntity be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (be instanceof TileStructureBuilder builder) {
            ItemData.putString(drop, STRUCTURE_NAME_TAG, builder.getTemplateName() == null ? "" : builder.getTemplateName());
            net.minecraft.nbt.CompoundTag tag = ItemData.tag(drop);
            tag.put("progress", builder.getProgress());
            ItemData.setTag(drop, tag);
        }
        return List.of(drop);
    }
}
