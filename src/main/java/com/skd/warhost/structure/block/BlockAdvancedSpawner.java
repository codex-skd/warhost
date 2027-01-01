package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.tile.TileAdvancedSpawner;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockAdvancedSpawner extends BlockBaseStructure implements EntityBlock {
    public static final String SPAWNER_SETTINGS_TAG = "spawnerSettings";
    public static final BooleanProperty TRANSPARENT = BooleanProperty.create("transparent");

    public BlockAdvancedSpawner(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TRANSPARENT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(TRANSPARENT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileAdvancedSpawner(Registration.ADVANCED_SPAWNER_BE.get(), pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type == Registration.ADVANCED_SPAWNER_BE.get()
                ? (lvl, pos, st, be) -> TileAdvancedSpawner.tick(lvl, pos, st, (TileAdvancedSpawner) be)
                : null;
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (world.getBlockEntity(pos) instanceof TileAdvancedSpawner spawner) {
            SpawnerSettings settings = new SpawnerSettings();
            if (ItemData.tag(stack).contains(SPAWNER_SETTINGS_TAG)) {
                settings.readFromNBT(ItemData.tag(stack).getCompound(SPAWNER_SETTINGS_TAG));
            } else {
                settings = SpawnerSettings.getDefaultSettings();
            }
            spawner.setSettings(settings);
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isCreative() && !level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            boolean inventoryVariant = player.isShiftKeyDown();
            serverPlayer.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, p) ->
                            new com.skd.warhost.structure.container.ContainerSpawnerAdvanced(id, inv, pos, true, inventoryVariant),
                            net.minecraft.network.chat.Component.translatable(inventoryVariant
                                    ? "container.warhost.spawner_inventory" : "container.warhost.spawner")),
                    (net.minecraft.network.FriendlyByteBuf buffer) -> {
                        buffer.writeBlockPos(pos);
                        buffer.writeBoolean(true);
                        buffer.writeBoolean(inventoryVariant);
                    });
            if (player.containerMenu instanceof com.skd.warhost.structure.container.ContainerSpawnerAdvanced container) {
                container.sendInitData();
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return List.of();
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        ItemStack item = new ItemStack(this);
        if (level.getBlockEntity(pos) instanceof TileAdvancedSpawner spawner) {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            net.minecraft.nbt.CompoundTag settingsTag = new net.minecraft.nbt.CompoundTag();
            spawner.getSettings().writeToNBT(settingsTag);
            tag.put(SPAWNER_SETTINGS_TAG, settingsTag);
            ItemData.setTag(item, tag);
        }
        return item;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TileAdvancedSpawner spawner) {
            spawner.onBlockBroken();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TileAdvancedSpawner spawner) {
            return spawner.getBlockHardness() / 30.0f;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(0, 0, 0, 16, 16, 16);
    }
}
