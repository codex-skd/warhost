package com.skd.warhost.structure.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.tile.TileAdvancedSpawner;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class ItemSpawnerPlacer extends ItemBaseStructure implements com.skd.warhost.core.input.IItemKeyInterface {
    private static final String SPAWNER_DATA_TAG = "spawnerData";

    public ItemSpawnerPlacer(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        if (!hasSpawnerData(stack)) {
            player.displayClientMessage(Component.literal("Must have an entity set first!"), false);
            return;
        }
        com.skd.warhost.structure.container.ContainerSpawnerAdvanced.openItemMenu(player, player.isShiftKeyDown());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("guistrings.selected_mob").append(":"));
        if (hasSpawnerData(stack)) {
            SpawnerSettings settings = new SpawnerSettings();
            settings.readFromNBT(getSpawnerData(stack));
            if (!settings.getSpawnGroups().isEmpty() && !settings.getSpawnGroups().get(0).getEntitiesToSpawn().isEmpty()) {
                tooltip.add(Component.literal(settings.getSpawnGroups().get(0).getEntitiesToSpawn().get(0).getEntityName()));
            }
        } else {
            tooltip.add(Component.translatable("guistrings.no_selection"));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        Optional<BlockPos> placementPosition = getPlacementPosition(world, player);
        if (placementPosition.isPresent()) {
            if (hasSpawnerData(stack)) {
                placeSpawner(player, stack, placementPosition.get());
            } else {
                player.displayClientMessage(Component.translatable("guistrings.spawner.nodata"), false);
            }
        } else {
            player.displayClientMessage(Component.translatable("guistrings.spawner.noblock"), false);
        }
        return InteractionResultHolder.success(stack);
    }

    private void placeSpawner(Player player, ItemStack stack, BlockPos placePos) {
        player.level().setBlock(placePos, Registration.ADVANCED_SPAWNER.get().defaultBlockState(), 3);
        if (player.level().getBlockEntity(placePos) instanceof TileAdvancedSpawner spawner) {
            SpawnerSettings settings = new SpawnerSettings();
            settings.readFromNBT(getSpawnerData(stack));
            spawner.setSettings(settings);
        }
    }

    public static CompoundTag getSpawnerData(ItemStack stack) {
        return ItemData.tag(stack).getCompound(SPAWNER_DATA_TAG);
    }

    public static boolean hasSpawnerData(ItemStack stack) {
        return ItemData.tag(stack).contains(SPAWNER_DATA_TAG);
    }

    private Optional<BlockPos> getPlacementPosition(Level world, Player player) {
        HitResult traceResult = player.pick(5.0d, 0.0f, !player.isShiftKeyDown());
        if (!(traceResult instanceof BlockHitResult blockHit)) {
            return Optional.empty();
        }
        BlockPos placementPos = blockHit.getBlockPos().relative(blockHit.getDirection());
        if (!world.getBlockState(placementPos).canBeReplaced()) {
            net.minecraft.core.Direction offset;
            if (blockHit.getDirection().getAxis().isHorizontal()) {
                offset = player.getXRot() < 0 ? net.minecraft.core.Direction.DOWN : net.minecraft.core.Direction.UP;
            } else {
                offset = player.getDirection().getOpposite();
            }
            placementPos = placementPos.relative(offset);
            if (!world.getBlockState(placementPos).canBeReplaced()) {
                return Optional.empty();
            }
        }
        return Optional.of(placementPos);
    }

    public static void registerEvents() {
        UseEntityCallback.EVENT.register(ItemSpawnerPlacer::onEntityInteract);
    }

    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity entity,
            @Nullable EntityHitResult hitResult) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        ItemStack spawnerPlacer = getSpawnerPlacer(player);
        if (spawnerPlacer.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        SpawnerSettings settings = new SpawnerSettings();
        SpawnerSettings.EntitySpawnGroup group = new SpawnerSettings.EntitySpawnGroup(settings);
        SpawnerSettings.EntitySpawnSettings spawnSettings = new SpawnerSettings.EntitySpawnSettings(group);
        if (hasSpawnerData(spawnerPlacer)) {
            settings.readFromNBT(getSpawnerData(spawnerPlacer));
            spawnSettings = getFirstEntitySpawnSettings(settings);
        } else {
            setDefaultEntitySpawnSettings(spawnSettings);
            group.addSpawnSetting(spawnSettings);
            settings.addSpawnGroup(group);
            settings.setSpawnDelay(0);
            settings.setMinDelay(10);
            settings.setMaxDelay(10);
            settings.setSpawnRange(0);
            settings.setPlayerRange(16);
            settings.toggleTransparent();
            settings.setSpawnYOffset(0);
        }
        spawnSettings.setEntityToSpawn(entity);
        spawnSettings.setCustomSpawnTag(com.skd.warhost.structure.registry.EntitySpawnNBTRegistry.getEntitySpawnNBT(entity));
        setSpawnerData(spawnerPlacer, settings);
        entity.discard();
        player.displayClientMessage(Component.translatable("guistrings.spawner.entity_set", entity.getName()), false);
        return InteractionResult.SUCCESS;
    }

    private static ItemStack getSpawnerPlacer(Player player) {
        if (player.getMainHandItem().getItem() instanceof ItemSpawnerPlacer) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof ItemSpawnerPlacer) {
            return player.getOffhandItem();
        }
        return ItemStack.EMPTY;
    }

    private static CompoundTag getEntitySpawnNbt(Entity entity) {
        CompoundTag full = new CompoundTag();
        entity.saveWithoutId(full);
        CompoundTag ret = new CompoundTag();
        for (String key : new String[]{"CustomName", "HandItems", "HandDropChances", "ArmorItems", "ArmorDropChances", "Offers", "VillagerData", "Variant", "Profession"}) {
            if (full.contains(key)) {
                ret.put(key, full.get(key));
            }
        }
        return ret;
    }

    private static void setDefaultEntitySpawnSettings(SpawnerSettings.EntitySpawnSettings spawnSettings) {
        spawnSettings.setSpawnLimitTotal(1);
        spawnSettings.setSpawnCountMin(1);
        spawnSettings.setSpawnCountMax(1);
    }

    private static SpawnerSettings.EntitySpawnSettings getFirstEntitySpawnSettings(SpawnerSettings settings) {
        SpawnerSettings.EntitySpawnSettings spawnSettings;
        SpawnerSettings.EntitySpawnGroup group;
        if (settings.getSpawnGroups().isEmpty()) {
            group = new SpawnerSettings.EntitySpawnGroup(settings);
            settings.addSpawnGroup(group);
        } else {
            group = settings.getSpawnGroups().iterator().next();
        }
        if (group.getEntitiesToSpawn().isEmpty()) {
            spawnSettings = new SpawnerSettings.EntitySpawnSettings(group);
            setDefaultEntitySpawnSettings(spawnSettings);
            group.addSpawnSetting(spawnSettings);
        } else {
            spawnSettings = group.getEntitiesToSpawn().iterator().next();
        }
        return spawnSettings;
    }

    private static void setSpawnerData(ItemStack spawnerPlacer, SpawnerSettings settings) {
        CompoundTag tag = ItemData.tag(spawnerPlacer);
        tag.put(SPAWNER_DATA_TAG, settings.writeToNBT(new CompoundTag()));
        ItemData.setTag(spawnerPlacer, tag);
    }
}
