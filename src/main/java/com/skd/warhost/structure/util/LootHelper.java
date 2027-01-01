package com.skd.warhost.structure.util;

import com.skd.warhost.structure.tile.ISpecialLootContainer;
import com.skd.warhost.structure.tile.LootSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.Optional;

/** Port of the 1.12 LootHelper (loot tables, potion splash, entity spawn and message). */
public final class LootHelper {
    private LootHelper() {
    }

    private static BlockPos getPlayerOffset(BlockPos pos, @Nullable Player player) {
        if (player == null) {
            return BlockPos.ZERO;
        }
        BlockPos playerVector = player.blockPosition().subtract(pos);
        int offsetX = Math.max(Math.min(playerVector.getX(), 1), -1);
        int offsetY = Math.max(Math.min(playerVector.getY(), 1), 0);
        int offsetZ = Math.max(Math.min(playerVector.getZ(), 1), -1);
        return new BlockPos(offsetX, offsetY, offsetZ);
    }

    public static <T extends BlockEntity & ISpecialLootContainer> boolean fillWithLootAndCheckIfGoodToOpen(T te, @Nullable Player player, java.util.function.Consumer<ItemStack> output) {
        return processLootAndCheckIfGoodToOpen(te, player, (settings, lootTable) -> fillLootTable(te.getLevel(), te.getBlockPos(), settings, lootTable, output));
    }

    public static <T extends BlockEntity & ISpecialLootContainer> void dropLoot(T te, @Nullable Player player) {
        processLootAndCheckIfGoodToOpen(te, player, (settings, lootTable) -> {
            Level level = te.getLevel();
            if (level == null) {
                return;
            }
            BlockPos dropPos = te.getBlockPos().offset(getPlayerOffset(te.getBlockPos(), player));
            for (int roll = 0; roll < settings.getLootRolls(); roll++) {
                for (ItemStack stack : getLootStacks(level, dropPos, lootTable)) {
                    Containers.dropItemStack(level, dropPos.getX(), dropPos.getY(), dropPos.getZ(), stack);
                }
            }
        });
    }

    public static <T extends BlockEntity & ISpecialLootContainer> boolean processLootAndCheckIfGoodToOpen(T te, @Nullable Player player, ILootTableProcessor lootTableProcessor) {
        LootSettings lootSettings = te.getLootSettings();
        Level level = te.getLevel();
        boolean goodToOpen = true;
        if (level == null || level.isClientSide()) {
            return true;
        }
        BlockPos pos = te.getBlockPos();
        BlockPos startPos = pos.offset(getPlayerOffset(pos, player));
        if (lootSettings.getSplashPotion()) {
            lootSettings.setSplashPotion(false);
            ItemStack potion = new ItemStack(Items.SPLASH_POTION);
            potion.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                    new PotionContents(Optional.empty(), Optional.empty(), lootSettings.getEffects()));
            ThrownPotion potionEntity = new ThrownPotion(level, startPos.getX() + 0.5, startPos.getY() + 0.5, startPos.getZ() + 0.5);
            potionEntity.setItem(potion);
            Vec3 target = player == null
                    ? new Vec3(startPos.getX() + 0.5, startPos.getY() + 1.5, startPos.getZ() + 0.5)
                    : new Vec3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
            potionEntity.shoot(target.x - (startPos.getX() + 0.5), target.y - (startPos.getY() + 0.5), target.z - (startPos.getZ() + 0.5), 0.5f, 1.0f);
            level.addFreshEntity(potionEntity);
            goodToOpen = false;
        }
        if (lootSettings.getSpawnEntity()) {
            lootSettings.setSpawnEntity(false);
            spawnEntity(level, lootSettings.getEntity(), lootSettings.getEntityNBT(), startPos);
            goodToOpen = false;
        }
        if (lootSettings.hasLoot()) {
            lootSettings.setHasLoot(false);
            lootSettings.getLootTableName().ifPresent(lootTable -> {
                lootTableProcessor.processLootTable(lootSettings, lootTable);
                level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
            });
            lootSettings.removeLoot();
        }
        if (lootSettings.hasMessage() && player != null) {
            lootSettings.setHasMessage(false);
            player.displayClientMessage(Component.translatable(lootSettings.getPlayerMessage()), false);
        }
        te.setChanged();
        return goodToOpen;
    }

    private static void fillLootTable(Level level, BlockPos pos, LootSettings settings, ResourceLocation lootTable, java.util.function.Consumer<ItemStack> output) {
        for (int roll = 0; roll < Math.max(settings.getLootRolls(), 1); roll++) {
            for (ItemStack stack : getLootStacks(level, pos, lootTable)) {
                output.accept(stack);
            }
        }
    }

    private static List<ItemStack> getLootStacks(Level level, BlockPos pos, ResourceLocation lootTable) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return List.of();
        }
        LootTable table = serverLevel.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTable));
        LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .create(LootContextParamSets.CHEST);
        return table.getRandomItems(params);
    }

    public static void spawnEntity(Level level, @Nullable ResourceLocation entityId, CompoundTag tag, BlockPos pos) {
        if (entityId == null) {
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
        if (type == null) {
            return;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return;
        }
        entity.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
        CompoundTag upgraded = LegacyItemStacks.upgradeCompound(tag, level.registryAccess());
        if (upgraded != null && !upgraded.isEmpty()) {
            entity.load(upgraded);
        }
        level.addFreshEntity(entity);
    }

    public interface ILootTableProcessor {
        void processLootTable(LootSettings settings, ResourceLocation lootTable);
    }
}
