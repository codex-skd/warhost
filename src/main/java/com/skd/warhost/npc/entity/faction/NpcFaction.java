package com.skd.warhost.npc.entity.faction;

import com.google.common.primitives.Floats;
import com.skd.warhost.core.util.NBTHelper;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.entity.faction.attributes.AdditionalAttributes;
import com.skd.warhost.npc.entity.faction.attributes.IAdditionalAttribute;
import com.skd.warhost.npc.faction.FactionTracker;
import com.skd.warhost.npc.init.AWNPCSounds;
import com.skd.warhost.npc.registry.FactionNpcDefault;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.registry.StandingChanges;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.Range;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class NpcFaction extends NpcBase {
    private static final int DEATH_REVENGE_TICKS = 6000;
    private static final int HIT_REVENGE_TICKS = DEATH_REVENGE_TICKS / 20;
    private static final int REVENGE_LIST_VALIDATION_TICKS = DEATH_REVENGE_TICKS / 100;
    private static final double REVENGE_SET_RANGE = 50D;
    private static final String HEIGHT_TAG = "height";
    private static final EntityDataAccessor<String> SOUND =
            SynchedEntityData.defineId(NpcFaction.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<String> FACTION_NAME =
            SynchedEntityData.defineId(NpcFaction.class, EntityDataSerializers.STRING);

    protected String factionName = "";
    private final Map<String, Long> revengePlayers = new HashMap<>();
    private final Map<IAdditionalAttribute<?>, Object> additionalAttributes = new HashMap<>();
    private boolean canDespawn = false;

    public NpcFaction(EntityType<? extends NpcFaction> type, Level level) {
        super(type, level);
    }

    public NpcFaction(EntityType<? extends NpcFaction> type, Level level, String factionName) {
        super(type, level);
        setFactionNameAndDefaults(factionName);
    }

    @Override
    protected void addAI() {
        super.addAI();
        goalSelector.addGoal(2, new com.skd.warhost.npc.ai.faction.NpcAIFactionRestrictSun(this));
        goalSelector.addGoal(3, new com.skd.warhost.npc.ai.faction.NpcAIFactionFleeSun(this, 1.0D));
        if (getClass() == NpcFaction.class) {
            // The original base declaration was not spawnable; the port registers it as a
            // concrete entity for /warhost spawnnpc, so give it the generic town NPC task list.
            goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
            goalSelector.addGoal(0, new com.skd.warhost.npc.ai.NpcAIDoor(this, true));
            goalSelector.addGoal(4, new com.skd.warhost.npc.ai.NpcAIMoveHome(this, 50F, 5F, 30F, 5F));
            goalSelector.addGoal(101, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
            goalSelector.addGoal(102, new com.skd.warhost.npc.ai.NpcAIWander(this));
            goalSelector.addGoal(103, new com.skd.warhost.npc.ai.NpcAIWatchClosest(this, LivingEntity.class, 8.0F));
            targetSelector.addGoal(2, new com.skd.warhost.npc.ai.NpcAIAttackNearest(this, this::isHostileTowards));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SOUND, "none");
        builder.define(FACTION_NAME, "");
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FACTION_NAME.equals(key)) {
            factionName = entityData.get(FACTION_NAME);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return canDespawn;
    }

    private void setDeathRevengePlayer(String playerName) {
        revengePlayers.put(playerName, level().getGameTime() + DEATH_REVENGE_TICKS);
    }

    public void setCanDespawn() {
        canDespawn = true;
    }

    public void setAdditionalAttribute(IAdditionalAttribute<?> attribute, Object value) {
        additionalAttributes.put(attribute, value);
    }

    public <T> Optional<T> getAdditionalAttributeValue(IAdditionalAttribute<T> attribute) {
        return Optional.ofNullable(attribute.getValueClass().cast(additionalAttributes.get(attribute)));
    }

    public boolean burnsInSun() {
        return getAdditionalAttributeValue(AdditionalAttributes.BURNS_IN_SUN).orElse(false);
    }

    public boolean isUndead() {
        return getAdditionalAttributeValue(AdditionalAttributes.UNDEAD).orElse(false);
    }

    @Override
    public void aiStep() {
        doSunBurn();
        super.aiStep();
    }

    private void doSunBurn() {
        if (burnsInSun() && level().isDay() && !level().isClientSide()) {
            float brightness = level().getBrightness(LightLayer.SKY, blockPosition()) / 15F;
            BlockPos pos = blockPosition();
            if (brightness > 0.5F && getRandom().nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F && level().canSeeSky(pos)) {
                ItemStack helmet = getItemBySlot(EquipmentSlot.HEAD);
                if (helmet.isEmpty()) {
                    setRemainingFireTicks(8);
                } else {
                    damageHelmet(helmet);
                }
            }
        }
    }

    private void damageHelmet(ItemStack helmet) {
        if (helmet.isDamageableItem()) {
            helmet.setDamageValue(helmet.getDamageValue() + getRandom().nextInt(2));
            if (helmet.getDamageValue() >= helmet.getMaxDamage()) {
                setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect().is(MobEffects.POISON) && getFaction().equals("lizardman|coven")) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    public void setFactionNameAndDefaults(String factionName) {
        this.factionName = factionName;
        entityData.set(FACTION_NAME, factionName == null ? "" : factionName);
        FactionNpcDefault npcDefault = NpcDefaultsRegistry.getFactionNpcDefault(this);
        if (npcDefault == null) {
            return;
        }
        applyFactionNpcSettings(npcDefault);
        if (!getCustomEquipmentOverride()) {
            npcDefault.applyEquipment(this);
        }

        float dropRate = AWNPCStatics.vanillaEquipmentDropRate ? 0.085f : 1.0f;
        java.util.Arrays.fill(this.armorDropChances, dropRate);
        java.util.Arrays.fill(this.handDropChances, dropRate);

        Range<Float> heightRange = npcDefault.getHeightRange();
        float newHeight = heightRange.getMinimum() + getRandom().nextFloat() * (heightRange.getMaximum() - heightRange.getMinimum());
        float newWidth = (newHeight / 1.8f) * 0.6f * npcDefault.getThinness();
        setNpcSize(newWidth, newHeight);
    }

    @Override
    public void setNpcSize(float width, float height) {
        super.setNpcSize(Floats.constrainToRange(width, 0.1f, 10f), Floats.constrainToRange(height, 0.1f, 40f));
    }

    private void applyFactionNpcSettings(FactionNpcDefault npcDefault) {
        npcDefault.applyAttributes(this);
        npcDefault.applyAdditionalAttributes(this);
        npcDefault.applyPathSettings((GroundPathNavigation) getNavigation());
        String sound = getAdditionalAttributeValue(AdditionalAttributes.ENTITY_SOUND).orElse("none");
        setSound(sound);
    }

    @Override
    public int getMaxFallDistance() {
        int i = super.getMaxFallDistance();
        if (i > 4) {
            i += level().getDifficulty().getId() * getMaxHealth() / 5;
        }
        if (i >= getHealth()) {
            return (int) getHealth();
        }
        return i;
    }

    @Override
    protected boolean tryCommand(Player player) {
        return player.isCreative() && super.tryCommand(player);
    }

    @Override
    public boolean hasCommandPermissions(UUID playerUuid, String playerName) {
        return false;
    }

    @Override
    public Component getName() {
        if (hasCustomName()) {
            return getCustomName();
        }
        String fullType = getNpcFullType();
        if (fullType.startsWith(".")) {
            // NPC without faction (e.g. /summon or /warhost spawnnpc): use the generic "faction" name keys
            // instead of the nonexistent "entity.warhost..<type>.name" / "entity.warhost.<type>.name"
            fullType = "faction" + fullType;
        }
        return Component.translatable("entity.warhost." + fullType + ".name");
    }

    @Override
    protected float getLitBlockWeight(BlockPos pos) {
        return burnsInSun() ? 1F - level().getBrightness(LightLayer.SKY, pos) / 15F : super.getLitBlockWeight(pos);
    }

    @Override
    public String getNpcFullType() {
        return factionName + "." + super.getNpcFullType();
    }

    @Override
    public boolean isHostileTowards(Entity entity) {
        if (entity instanceof Player || entity instanceof NpcPlayerOwned) {
            String playerName;
            UUID playerUUID;
            if (entity instanceof Player player) {
                playerName = player.getName().getString();
                playerUUID = player.getUUID();
            } else {
                playerName = ((NpcBase) entity).getOwner().getName();
                playerUUID = ((NpcBase) entity).getOwner().getUUID();
            }
            return revengePlayers.containsKey(playerName)
                    || FactionTracker.INSTANCE.isHostileToPlayer(level(), playerUUID, playerName, getFaction());
        } else if (entity instanceof NpcFaction npc) {
            return !npc.getFaction().equals(factionName)
                    && FactionRegistry.getFaction(getFaction()).isHostileTowards(npc.getFaction());
        } else {
            return FactionRegistry.getFaction(factionName).isTarget(entity) || com.skd.warhost.npc.ai.AIHelper.isAdditionalEntityToTarget(entity);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().getGameTime() % REVENGE_LIST_VALIDATION_TICKS == 0) {
            Iterator<Map.Entry<String, Long>> it = revengePlayers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Long> playerRevengeTime = it.next();
                if (level().getGameTime() > playerRevengeTime.getValue()) {
                    it.remove();
                    setTarget(null);
                    setLastHurtByMob(null);
                }
            }
        }
    }

    private String getSound() {
        return entityData.get(SOUND);
    }

    public void setSound(String sound) {
        entityData.set(SOUND, sound == null ? "none" : sound);
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return getSound().equals("none") ? SoundEvents.GENERIC_HURT : AWNPCSounds.getSoundEventFromString(getSound() + "_hurt");
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return getSound().equals("none") ? SoundEvents.GENERIC_DEATH : AWNPCSounds.getSoundEventFromString(getSound() + "_death");
    }

    protected void playAttackSound() {
        if (!getSound().equals("none")) {
            SoundEvent sound = AWNPCSounds.getSoundEventFromString(getSound() + "_attack");
            if (sound != null) {
                playSound(sound, 1.0F, 1.2F / (getRandom().nextFloat() * 0.2F + 0.9F));
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        boolean result = super.hurt(source, damage);
        Entity attacker = source.getEntity();
        if (attacker instanceof Player player) {
            revengePlayers.put(player.getName().getString(), level().getGameTime() + HIT_REVENGE_TICKS);
        } else if (attacker instanceof NpcBase npc) {
            revengePlayers.put(npc.getOwner().getName(), level().getGameTime() + HIT_REVENGE_TICKS);
        }
        return result;
    }

    @Override
    public boolean canTarget(Entity entity) {
        if (entity instanceof NpcFaction faction) {
            return !faction.getFaction().equals(getFaction());
        }
        return entity instanceof LivingEntity;
    }

    @Override
    public boolean canBeAttackedBy(Entity entity) {
        return !(entity instanceof NpcFaction faction) || !getFaction().equals(faction.getFaction());
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (Math.random() < 0.2) {
            playAttackSound();
        }
        return super.doHurtTarget(target);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        Entity killer = source.getEntity();
        if (killer instanceof Player || killer instanceof NpcPlayerOwned) {
            String playerName = killer instanceof Player player ? player.getName().getString()
                    : ((NpcBase) killer).getOwner().getName();
            FactionTracker.INSTANCE.adjustStandingFor(level(), playerName, getFaction(),
                    FactionRegistry.getFaction(getFaction()).getStandingSettings().getStandingChange(StandingChanges.KILL));

            setDeathRevengePlayer(playerName);
            AABB area = new AABB(blockPosition()).inflate(REVENGE_SET_RANGE);
            level().getEntitiesOfClass(NpcFaction.class, area).forEach(factionNpc -> {
                if (factionNpc.getFaction().equals(getFaction())) {
                    factionNpc.setDeathRevengePlayer(playerName);
                }
            });
        }
    }

    @Override
    public String getNpcSubType() {
        return "";
    }

    @Override
    public String getNpcType() {
        return "base";
    }

    public String getFaction() {
        return factionName;
    }

    @Override
    public net.minecraft.world.scores.PlayerTeam getTeam() {
        return null;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        factionName = tag.getString("factionName");
        entityData.set(FACTION_NAME, factionName);
        FactionNpcDefault npcDefault = NpcDefaultsRegistry.getFactionNpcDefault(this);
        if (npcDefault != null) {
            applyFactionNpcSettings(npcDefault);
        }
        canDespawn = tag.getBoolean("canDespawn");
        revengePlayers.clear();
        revengePlayers.putAll(NBTHelper.getMap(tag.getList("revengePlayers", Tag.TAG_COMPOUND),
                t -> t.getString("playerName"), t -> t.getLong("time")));
        if (tag.contains(HEIGHT_TAG)) {
            setNpcSize(tag.getFloat("width"), tag.getFloat(HEIGHT_TAG));
        } else {
            setFactionNameAndDefaults(factionName);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (factionName != null) {
            tag.putString("factionName", factionName);
        }
        tag.putBoolean("canDespawn", canDespawn);
        tag.put("revengePlayers", NBTHelper.mapToCompoundList(revengePlayers,
                (t, playerName) -> t.putString("playerName", playerName), (t, time) -> t.putLong("time", time)));
        tag.putFloat(HEIGHT_TAG, getNpcHeight() > 0 ? getNpcHeight() : getBbHeight());
        tag.putFloat("width", getNpcWidth() > 0 ? getNpcWidth() : getBbWidth());
    }

    public float getRenderSizeModifier() {
        return (getNpcHeight() > 0 ? getNpcHeight() : getBbHeight()) / 1.8f;
    }

    public float getWidthModifier() {
        return (getNpcWidth() > 0 ? getNpcWidth() : getBbWidth()) / 0.6f;
    }
}
