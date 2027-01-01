package com.skd.warhost.structure.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.Set;

public abstract class TemplateRuleEntityBase implements TemplateRule {
    public ResourceLocation registryName;
    public float xOffset;
    public float yOffset;
    public float zOffset;
    public float rotation;
    protected CompoundTag tag;
    protected CompoundTag parsedRule;
    private BlockPos position;

    private static final Set<String> ENTITY_DATA_DROP_KEYS = Set.of(
            "Pos", "Motion", "UUIDMost", "UUIDLeast", "UUID", "Dimension",
            "WorldUUIDMost", "WorldUUIDLeast", "ForgeCaps", "ForgeData",
            "home", "bedPos", "cachedBedPos"
    );

    private static final Set<String> SUBSTITUTED_ENTITY_KEEP_KEYS = Set.of(
            "Pos", "Rotation", "CustomName", "CustomNameVisible",
            "ArmorItems", "ArmorDropChances", "HandItems", "HandDropChances",
            "PersistenceRequired"
    );

    protected TemplateRuleEntityBase() {
    }

    public abstract void handlePlacement(Level level, int turns, BlockPos pos);

    public final void setPosition(BlockPos pos) {
        this.position = pos;
    }

    public final BlockPos getPosition() {
        return position;
    }

    public final CompoundTag getEntityData() {
        return tag;
    }

    /**
     * Decodes the 1.12 BlockPos long used by .aws rule data. The 1.21 {@link BlockPos#of(long)}
     * layout is different (22/20/22 bits), so it must not be used for legacy rules.
     */
    public static BlockPos fromLegacyLong(long packed) {
        return new BlockPos((int) (packed >> 38) & 0x3FFFFFF, (int) (packed >> 26) & 0xFFF,
                (int) packed & 0x3FFFFFF);
    }

    public static long toLegacyLong(BlockPos pos) {
        return ((long) pos.getX() & 0x3FFFFFFL) << 38
                | ((long) pos.getY() & 0xFFFL) << 26
                | ((long) pos.getZ() & 0x3FFFFFFL);
    }

    /**
     * Removes 1.12-only data that would either give the entity a stale identity/position or produce
     * unknown-attribute errors on load.
     */
    public static CompoundTag sanitizeEntityData(CompoundTag source, Entity entity) {
        CompoundTag copy = source == null ? new CompoundTag() : source.copy();
        for (String key : ENTITY_DATA_DROP_KEYS) {
            copy.remove(key);
        }
        normalizeCustomName(copy, entity);
        if (copy.contains("Attributes", Tag.TAG_LIST) && entity instanceof LivingEntity) {
            ListTag original = copy.getList("Attributes", Tag.TAG_COMPOUND);
            ListTag kept = new ListTag();
            for (Tag entry : original) {
                if (entry instanceof CompoundTag attribute) {
                    ResourceLocation name = ResourceLocation.tryParse(attribute.getString("Name"));
                    if (name != null && BuiltInRegistries.ATTRIBUTE.containsKey(name)) {
                        kept.add(entry);
                    }
                }
            }
            copy.put("Attributes", kept);
        }
        return copy;
    }

    /**
     * Keeps only the data a vanilla substitute may safely receive from a source-mod entity. Any other
     * key in the 1.12 payload belongs to the mod that is not installed and would misconfigure the
     * vanilla entity, so it is dropped before the data is merged with {@code load}.
     */
    public static CompoundTag filterForSubstitutedEntity(@Nullable CompoundTag source) {
        CompoundTag result = new CompoundTag();
        if (source == null) {
            return result;
        }
        for (String key : SUBSTITUTED_ENTITY_KEEP_KEYS) {
            if (source.contains(key)) {
                result.put(key, source.get(key).copy());
            }
        }
        return result;
    }

    /** Converts a 1.12 plain-string CustomName to component JSON, keeping every other key intact. */
    public static void normalizeCustomName(CompoundTag tag, @Nullable Entity entity) {
        if (entity == null || tag == null || !tag.contains("CustomName", Tag.TAG_STRING)) {
            return;
        }
        String name = tag.getString("CustomName");
        try {
            Component.Serializer.fromJson(name, entity.registryAccess());
        } catch (Exception e) {
            tag.putString("CustomName",
                    Component.Serializer.toJson(Component.literal(name), entity.registryAccess()));
        }
    }

    @Override
    public void parseRule(CompoundTag tag) {
        if (tag.contains("mobID")) registryName = ResourceLocation.tryParse(tag.getString("mobID"));
        xOffset = tag.getFloat("xOffset");
        yOffset = tag.getFloat("yOffset");
        zOffset = tag.getFloat("zOffset");
        rotation = tag.getFloat("rotation");
        if (tag.contains("position")) this.position = fromLegacyLong(tag.getLong("position"));
        if (tag.contains("entityData")) this.tag = tag.getCompound("entityData");
    }

    @Override
    public void writeRuleData(CompoundTag tag) {
        if (registryName != null) tag.putString("mobID", registryName.toString());
        tag.putFloat("xOffset", xOffset);
        tag.putFloat("yOffset", yOffset);
        tag.putFloat("zOffset", zOffset);
        tag.putFloat("rotation", rotation);
        if (this.position != null) tag.putLong("position", toLegacyLong(this.position));
        if (this.tag != null) tag.put("entityData", this.tag);
    }

    @Override
    public int getRuleNumber() {
        return 0;
    }

    @Override
    public void setRuleNumber(int n) {
    }

    @Override
    public String getPluginName() {
        return "entity";
    }
}
