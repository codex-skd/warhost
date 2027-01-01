package com.skd.warhost.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EntityTools {
    private static final String FACTION_NAME_TAG = "factionName";

    private EntityTools() {
    }

    @Nullable
    public static InteractionHand getHandHoldingItem(LivingEntity entity, Item item) {
        if (entity.getMainHandItem().getItem() == item) {
            return InteractionHand.MAIN_HAND;
        } else if (entity.getOffhandItem().getItem() == item) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    public static ItemStack getItemFromEitherHand(Player player, Class... itemClasses) {
        for (Class itemClass : itemClasses) {
            if (itemClass.isInstance(player.getMainHandItem().getItem())) {
                return player.getMainHandItem();
            } else if (itemClass.isInstance(player.getOffhandItem().getItem())) {
                return player.getOffhandItem();
            }
        }
        return ItemStack.EMPTY;
    }

    public static String getUnlocName(String resourceLocation) {
        ResourceLocation key = ResourceLocation.tryParse(resourceLocation);
        return key == null ? "" : getUnlocName(key);
    }

    public static String getUnlocName(ResourceLocation registryName) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(registryName)
                .map(EntityType::getDescriptionId).orElse("");
    }

    public static <T extends Entity> List<T> getEntitiesWithinBounds(Level world, Class<? extends T> clazz, BlockPos p1, BlockPos p2) {
        AABB bb = AABB.encapsulatingFullBlocks(p1, p2);
        @SuppressWarnings("unchecked")
        Class<T> type = (Class<T>) clazz;
        return world.getEntitiesOfClass(type, bb);
    }

    public static void spawnEntity(Level world, ResourceLocation entityId, CompoundTag entityNBT, BlockPos pos, String... tags) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
        if (type == null) {
            return;
        }
        Entity e = type.create(world);
        if (e == null) {
            return;
        }
        e.moveTo(pos.getX() + 0.5d, pos.getY(), pos.getZ() + 0.5d, world.getRandom().nextFloat() * 360, 0);
        setDataFromTag(e, entityNBT);
        for (String tag : tags) {
            e.addTag(tag);
        }
        world.addFreshEntity(e);
        setDataFromTag(e, entityNBT);
    }

    private static void setDataFromTag(Entity e, CompoundTag entityNBT) {
        CompoundTag temp = e.saveWithoutId(new CompoundTag());
        if (entityNBT.contains(FACTION_NAME_TAG)) {
            e.getPersistentData().putString(FACTION_NAME_TAG, entityNBT.getString(FACTION_NAME_TAG));
        }
        temp.merge(entityNBT);
        e.load(temp);
    }

    @Nullable
    public static Player findClosestPlayer(Level world, BlockPos pos, int maxSqDistance) {
        return world.players().stream()
                .filter(player -> player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < maxSqDistance)
                .findFirst().orElse(null);
    }
}
