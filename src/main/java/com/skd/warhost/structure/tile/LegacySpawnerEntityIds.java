package com.skd.warhost.structure.tile;

import com.mojang.logging.LogUtils;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.init.AWNPCEntities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Single resolver for the 1.12 entity ids stored in advanced spawners. A DefaultedRegistry never
 * returns null from get(), so every lookup here goes through containsKey/getOptional instead.
 */
public final class LegacySpawnerEntityIds {
    public enum Outcome { NPC, REGISTERED, RENAMED_VANILLA, MAPPED_MOD, SUBSTITUTED, REMOVED, UNKNOWN }

    public static final String NPC_NAMESPACE = "ancientwarfarenpc";

    private static final String NPC_WORKER_ID = "aw_npc_worker";
    private static final String NPC_WORKER_TYPE = "worker";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> MISSING_TARGETS_LOGGED = ConcurrentHashMap.newKeySet();

    private static final Map<ResourceLocation, ResourceLocation> RENAMED_VANILLA;
    private static final Map<String, String> MAPPED_NAMESPACES;

    static {
        Map<ResourceLocation, ResourceLocation> renamed = new HashMap<>();
        renamed.put(vanilla("vindication_illager"), vanilla("vindicator"));
        renamed.put(vanilla("evocation_illager"), vanilla("evoker"));
        renamed.put(vanilla("zombie_pigman"), vanilla("zombified_piglin"));
        renamed.put(vanilla("villager_golem"), vanilla("iron_golem"));
        renamed.put(vanilla("illusion_illager"), vanilla("illusioner"));
        renamed.put(vanilla("xp_orb"), vanilla("experience_orb"));
        RENAMED_VANILLA = Map.copyOf(renamed);

        Map<String, String> mapped = new HashMap<>();
        mapped.put("primitivemobs", "primitive_menagerie");
        mapped.put("thesummoner", "soulbound_summoner");
        MAPPED_NAMESPACES = Map.copyOf(mapped);
    }

    private LegacySpawnerEntityIds() {
    }

    public static final class Result {
        private final Outcome outcome;
        private final ResourceLocation storedId;
        private final ResourceLocation resolvedId;
        private final String npcType;

        private Result(Outcome outcome, ResourceLocation storedId, ResourceLocation resolvedId, String npcType) {
            this.outcome = outcome;
            this.storedId = storedId;
            this.resolvedId = resolvedId;
            this.npcType = npcType;
        }

        public Outcome outcome() {
            return outcome;
        }

        public ResourceLocation storedId() {
            return storedId;
        }

        public ResourceLocation resolvedId() {
            return resolvedId;
        }

        public String npcType() {
            return npcType;
        }

        public boolean isNpc() {
            return outcome == Outcome.NPC;
        }

        public boolean isUnknown() {
            return outcome == Outcome.UNKNOWN;
        }

        public boolean isSubstituted() {
            return outcome == Outcome.SUBSTITUTED;
        }

        public boolean isRemoved() {
            return outcome == Outcome.REMOVED;
        }

        public Optional<EntityType<?>> entityType() {
            return BuiltInRegistries.ENTITY_TYPE.getOptional(resolvedId);
        }
    }

    public static Result resolve(@Nullable ResourceLocation id) {
        if (id == null) {
            return new Result(Outcome.UNKNOWN, id, id, null);
        }
        if (NPC_NAMESPACE.equals(id.getNamespace())) {
            if (NPC_WORKER_ID.equals(id.getPath())) {
                return new Result(Outcome.NPC, id, id, NPC_WORKER_TYPE);
            }
            if (id.getPath().startsWith("faction.")) {
                return new Result(Outcome.NPC, id, id, id.getPath());
            }
        }
        ResourceLocation renamed = RENAMED_VANILLA.get(id);
        if (renamed != null) {
            return new Result(Outcome.RENAMED_VANILLA, id, renamed, null);
        }
        if (BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return new Result(Outcome.REGISTERED, id, id, null);
        }
        String mappedNamespace = MAPPED_NAMESPACES.get(id.getNamespace());
        if (mappedNamespace != null) {
            ResourceLocation mapped = ResourceLocation.fromNamespaceAndPath(mappedNamespace, id.getPath());
            if (BuiltInRegistries.ENTITY_TYPE.containsKey(mapped)) {
                return new Result(Outcome.MAPPED_MOD, id, mapped, null);
            }
        }
        // Substitutes are deliberately last: an installed original mod still wins.
        String substitute = EntityEquivalences.substitute(id);
        if (substitute != null) {
            if (EntityEquivalences.REMOVE.equals(substitute)) {
                return new Result(Outcome.REMOVED, id, id, null);
            }
            ResourceLocation target = ResourceLocation.tryParse(substitute);
            if (target != null && BuiltInRegistries.ENTITY_TYPE.containsKey(target)) {
                return new Result(Outcome.SUBSTITUTED, id, target, null);
            }
            if (MISSING_TARGETS_LOGGED.add(id + " -> " + substitute)) {
                LOGGER.warn("Entity substitute target {} for {} is not registered; applying the AW2 fallback",
                        substitute, id);
            }
        }
        return new Result(Outcome.UNKNOWN, id, id, null);
    }

    @Nullable
    public static NpcBase createNpc(Level level, Result result, @Nullable CompoundTag customTag) {
        if (!result.isNpc()) {
            return null;
        }
        String faction = customTag == null ? "" : customTag.getString("factionName");
        return AWNPCEntities.createNpc(level, result.npcType(), "", faction);
    }

    private static ResourceLocation vanilla(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", path);
    }
}
