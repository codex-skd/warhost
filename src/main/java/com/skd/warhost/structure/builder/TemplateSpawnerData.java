package com.skd.warhost.structure.builder;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.util.Optional;

/**
 * Port of the 1.12 mob spawner tile data. Legacy templates store the creature in a flat
 * {@code SpawnData.id} (entries of {@code SpawnPotentials} use {@code Entity.id}), while the 1.21 NBT
 * shape nests it as {@code SpawnData.entity.id}. The id is resolved with the shared legacy entity
 * machinery and only plain registered {@link EntityType}s are applied, so an AW NPC or an unknown id
 * leaves the placed vanilla spawner empty instead of spawning the wrong creature.
 */
public final class TemplateSpawnerData {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String SPAWN_DATA_TAG = "SpawnData";
    private static final String SPAWN_POTENTIALS_TAG = "SpawnPotentials";
    private static final String ENTITY_TAG = "entity";
    private static final String ENTITY_ID_TAG = "id";
    private static final String LEGACY_POTENTIAL_ENTITY_TAG = "Entity";
    private static final String POTENTIAL_DATA_TAG = "data";
    private static final String[] NUMERIC_KEYS = {
            "Delay", "MinSpawnDelay", "MaxSpawnDelay", "SpawnCount",
            "MaxNearbyEntities", "RequiredPlayerRange", "SpawnRange"
    };

    /**
     * Applies the rule's spawner payload to a vanilla {@link SpawnerBlockEntity}. The entity is set
     * first, then the spawner is saved, the legacy numeric settings overwrite the saved short keys
     * and the spawner is loaded back. {@code SpawnPotentials} is only read as a fallback entity id.
     */
    public static void apply(SpawnerBlockEntity spawner, CompoundTag teData, Level level, BlockPos pos) {
        ResourceLocation legacyId = findLegacyEntityId(teData);
        if (legacyId == null) {
            LOGGER.debug("Spawner teData at {} has no spawn entity id", pos);
            return;
        }
        LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(legacyId);
        if (resolved.isNpc()) {
            LOGGER.debug("Spawner entity {} is an AW NPC with no plain entity type; leaving the spawner empty", legacyId);
            return;
        }
        Optional<EntityType<?>> type = resolved.entityType();
        if (type.isEmpty()) {
            LOGGER.debug("Spawner entity {} was removed, unknown or unregistered; leaving the spawner empty", legacyId);
            return;
        }

        spawner.setEntityId(type.get(), level.getRandom());
        CompoundTag saved = spawner.getSpawner().save(new CompoundTag());
        copyNumericSettings(teData, saved);
        spawner.getSpawner().load(level, pos, saved);
        spawner.setChanged();
    }

    @Nullable
    private static ResourceLocation findLegacyEntityId(CompoundTag teData) {
        ResourceLocation id = readEntityId(teData.getCompound(SPAWN_DATA_TAG));
        if (id != null) {
            return id;
        }
        ListTag potentials = teData.getList(SPAWN_POTENTIALS_TAG, Tag.TAG_COMPOUND);
        for (Tag element : potentials) {
            if (!(element instanceof CompoundTag potential)) {
                continue;
            }
            id = readEntityId(potential.getCompound(LEGACY_POTENTIAL_ENTITY_TAG));
            if (id == null) {
                id = readEntityId(potential.getCompound(POTENTIAL_DATA_TAG).getCompound(ENTITY_TAG));
            }
            if (id != null) {
                return id;
            }
        }
        return null;
    }

    @Nullable
    private static ResourceLocation readEntityId(CompoundTag tag) {
        if (tag.isEmpty()) {
            return null;
        }
        String id = tag.getString(ENTITY_ID_TAG);
        if (id.isEmpty()) {
            id = tag.getCompound(ENTITY_TAG).getString(ENTITY_ID_TAG);
        }
        return id.isEmpty() ? null : ResourceLocation.tryParse(id);
    }

    /**
     * Copies only the numeric keys that are present in the legacy payload. The vanilla spawner
     * stores them as shorts, so they are written back with the same type.
     */
    private static void copyNumericSettings(CompoundTag teData, CompoundTag target) {
        for (String key : NUMERIC_KEYS) {
            if (teData.contains(key, Tag.TAG_ANY_NUMERIC)) {
                target.putShort(key, (short) teData.getInt(key));
            }
        }
    }

    private TemplateSpawnerData() {
    }
}
