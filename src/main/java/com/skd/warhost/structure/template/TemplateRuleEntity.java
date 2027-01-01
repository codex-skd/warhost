package com.skd.warhost.structure.template;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.event.EventHandler;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import com.skd.warhost.structure.util.LegacyItemStacks;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TemplateRuleEntity extends TemplateRuleEntityBase {
    public static final String PLUGIN_NAME = "entity";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int LEGACY_DATA_VERSION = 1343;
    private static final String MINECRAFT_NAMESPACE = "minecraft";
    private static final String ID_TAG = "id";
    private static final Pattern MOB_ID = Pattern.compile("mobID\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern NUMBER_FIELD = Pattern.compile(
            "(xOffset|yOffset|zOffset|rotation)\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?(?:[eE][-+]?[0-9]+)?)");
    private static final Pattern POSITION_FIELD = Pattern.compile("position\\s*:\\s*(-?[0-9]+)L?");

    private int ruleNumber = -1;
    private String failureReason = "";

    public TemplateRuleEntity() {
    }

    public void parseFromText(String data) {
        Optional<CompoundTag> parsed = TemplateTileData.extractCompound(data, "JSON");
        if (parsed.isPresent()) {
            parsedRule = parsed.get();
            if (parsedRule.contains("mobID", Tag.TAG_STRING)) {
                registryName = ResourceLocation.tryParse(parsedRule.getString("mobID"));
            }
            xOffset = parsedRule.getFloat("xOffset");
            yOffset = parsedRule.getFloat("yOffset");
            zOffset = parsedRule.getFloat("zOffset");
            rotation = parsedRule.getFloat("rotation");
            if (parsedRule.contains("position", Tag.TAG_ANY_NUMERIC)) {
                setPosition(fromLegacyLong(parsedRule.getLong("position")));
            }
            if (parsedRule.contains("entityData", Tag.TAG_COMPOUND)) {
                tag = parsedRule.getCompound("entityData");
            }
            return;
        }
        Matcher mob = MOB_ID.matcher(data);
        if (mob.find()) {
            registryName = ResourceLocation.tryParse(mob.group(1));
        }
        xOffset = extractFloat(data, "xOffset");
        yOffset = extractFloat(data, "yOffset");
        zOffset = extractFloat(data, "zOffset");
        rotation = extractFloat(data, "rotation");
        Matcher positionMatcher = POSITION_FIELD.matcher(data);
        if (positionMatcher.find()) {
            setPosition(fromLegacyLong(Long.parseLong(positionMatcher.group(1))));
        }
        TemplateTileData.extractCompound(data, "entityData")
                .ifPresent(entityData -> this.tag = entityData);
    }

    private static float extractFloat(String data, String field) {
        Matcher matcher = NUMBER_FIELD.matcher(data);
        while (matcher.find()) {
            if (field.equals(matcher.group(1))) {
                return Float.parseFloat(matcher.group(2));
            }
        }
        return 0.0F;
    }

    @Override
    public void handlePlacement(Level level, int turns, BlockPos pos) {
        if (!(level instanceof ServerLevel) || pos == null) {
            return;
        }
        Entity entity = createLoadedEntity(level, turns, pos);
        if (entity == null) {
            if (!failureReason.startsWith("skip:")) {
                LOGGER.warn("Could not place rule {} ({}) at {}: {}", getRuleNumber(),
                        registryName == null ? "no mobID" : registryName, pos, failureReason);
            }
            return;
        }
        if (entity instanceof Enemy) {
            entity.addTag(EventHandler.NO_SPAWN_PREVENTION_TAG);
        }
        if (!level.addFreshEntity(entity)) {
            LOGGER.warn("Could not add rule {} ({}) at {} to the level", getRuleNumber(),
                    registryName == null ? "no mobID" : registryName, entity.position());
        }
    }

    /**
     * Creates, loads and positions the rule entity without adding it to the world. GameTests use
     * this for dry runs; placement uses it too so both paths behave identically.
     */
    public Entity createLoadedEntity(Level level, int turns, BlockPos pos) {
        failureReason = "";
        try {
            tag = upgradeEntityData(tag, level.registryAccess(), registryName);
            Entity entity = createEntity(level);
            if (entity == null) {
                return null;
            }
            CompoundTag data = isSubstituted() ? filterForSubstitutedEntity(tag) : tag;
            entity.load(sanitizeEntityData(data, entity));
            updateEntityOnPlacement(level, entity, turns, pos);
            return entity;
        } catch (Exception e) {
            failureReason = e.toString();
            return null;
        }
    }

    /**
     * Upgrades the entity payload before it is loaded. Item stacks are upgraded first so their AW
     * ids and custom data are remapped; the resulting stacks already use the modern count/components
     * form and are not re-processed by the vanilla entity fixer. Only minecraft entities go through
     * the vanilla fixer, since warhost NPCs/vehicles keep their own NBT shape.
     */
    public static CompoundTag upgradeEntityData(@Nullable CompoundTag source, HolderLookup.Provider registries,
                                                @Nullable ResourceLocation entityId) {
        CompoundTag upgraded = LegacyItemStacks.upgradeCompound(source, registries);
        if (upgraded == null || entityId == null || !MINECRAFT_NAMESPACE.equals(entityId.getNamespace())) {
            return upgraded;
        }
        CompoundTag fixed = upgraded.copy();
        boolean injectedId = false;
        if (!fixed.contains(ID_TAG, Tag.TAG_STRING)) {
            fixed.putString(ID_TAG, entityId.toString());
            injectedId = true;
        }
        try {
            int currentVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            Dynamic<Tag> dynamic = DataFixers.getDataFixer().update(References.ENTITY,
                    new Dynamic<>(NbtOps.INSTANCE, fixed), LEGACY_DATA_VERSION, currentVersion);
            if (dynamic.getValue() instanceof CompoundTag result) {
                fixed = result;
            }
        } catch (Exception e) {
            LOGGER.debug("Entity DataFixer failed for {}: {}", entityId, e.toString());
        }
        if (injectedId) {
            fixed.remove(ID_TAG);
        }
        return fixed;
    }

    private boolean isSubstituted() {
        return registryName != null
                && LegacySpawnerEntityIds.resolve(registryName).outcome() == LegacySpawnerEntityIds.Outcome.SUBSTITUTED;
    }

    protected Entity createEntity(Level level) {
        if (registryName == null) {
            failureReason = "skip: no mobID";
            return null;
        }
        LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(registryName);
        if (resolved.isNpc()) {
            failureReason = "skip: NPC mobID " + registryName;
            return null;
        }
        if (resolved.isRemoved()) {
            failureReason = "skip: removed mobID " + registryName;
            return null;
        }
        EntityType<?> type = resolved.entityType().orElse(null);
        if (type == null) {
            failureReason = "skip: unknown mobID " + registryName;
            return null;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            failureReason = "skip: could not create " + registryName;
        }
        return entity;
    }

    protected void updateEntityOnPlacement(Level level, Entity entity, int turns, BlockPos pos) {
        float rx = BlockTools.rotateFloatX(xOffset, zOffset, turns);
        float rz = BlockTools.rotateFloatZ(xOffset, zOffset, turns);
        entity.moveTo(pos.getX() + rx, pos.getY() + yOffset, pos.getZ() + rz,
                (rotation + 90.0f * turns) % 360.0f, 0.0f);
    }

    public String getFailureReason() {
        return failureReason;
    }

    protected void setFailureReason(String reason) {
        this.failureReason = reason;
    }

    @Override
    public int getRuleNumber() {
        return ruleNumber;
    }

    @Override
    public void setRuleNumber(int number) {
        this.ruleNumber = number;
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }
}
