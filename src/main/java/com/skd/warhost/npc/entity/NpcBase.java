package com.skd.warhost.npc.entity;

import com.skd.warhost.core.interfaces.IEntityPacketHandler;
import com.skd.warhost.core.owner.IOwnable;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.ai.NpcAIBlockWithShield;
import com.skd.warhost.npc.ai.NpcNavigator;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.item.ItemNpcSpawner;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import com.skd.warhost.npc.registry.NpcDefault;
import com.skd.warhost.npc.skin.NpcSkinSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import com.skd.warhost.core.inventory.compat.PlayerMainInvWrapper;

public abstract class NpcBase extends PathfinderMob implements IEntityPacketHandler, IOwnable {
    private static final EntityDataAccessor<Integer> AI_TASKS =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHIELD_DISABLED_TICK =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> BED_POS =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Direction> BED_DIRECTION =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Boolean> IS_SLEEPING =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SWINGING_ARMS =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> SKIN_SETTINGS =
            SynchedEntityData.defineId(NpcBase.class, EntityDataSerializers.STRING);

    private static final String SLOT_NUM_TAG = "slotNum";
    private static final String BED_DIRECTION_TAG = "bedDirection";
    private static final String IS_SLEEPING_TAG = "isSleeping";
    private static final String CACHED_BED_POS_TAG = "cachedBedPos";
    private static final String BED_POS_TAG = "bedPos";
    private static final String FOUND_BED_TAG = "foundBed";
    private static final String ORDERS_STACK_TAG = "ordersStack";
    private static final String UPKEEP_STACK_TAG = "upkeepStack";
    private static final String LEVELING_STATS_TAG = "levelingStats";
    private static final String MAX_HEALTH_TAG = "maxHealth";
    private static final String HEALTH_TAG = "health";
    private static final String ATTACK_DAMAGE_OVERRIDE_TAG = "attackDamageOverride";
    private static final String ARMOR_VALUE_OVERRIDE_TAG = "armorValueOverride";
    private static final String AI_ENABLED_TAG = "aiEnabled";
    private static final String HAS_CUSTOM_EQUIPMENT_TAG = "hasCustomEquipment";
    private static final String ATTACK_TARGET_TAG = "attackTarget";

    public static final int ORDER_SLOT = 6;
    public static final int UPKEEP_SLOT = 7;

    public ItemStack ordersStack = ItemStack.EMPTY;
    public ItemStack upkeepStack = ItemStack.EMPTY;
    public Set<Entity> nearbyHostiles = new LinkedHashSet<>();

    public boolean doNotPursue = false;

    private Owner owner = Owner.EMPTY;
    private String followingPlayerName;
    private final NpcLevelingStats levelingStats;
    private NpcSkinSettings skinSettings = new NpcSkinSettings();

    private boolean aiEnabled = true;
    private boolean hasCustomEquipment = false;
    private int attackDamage = -1;
    private int armorValue = -1;
    private int maxHealthOverride = -1;

    private BlockPos cachedBedPos;
    private boolean foundBed = false;
    private boolean rainedOn = false;
    private float originalWidth;
    private float originalHeight;
    private float npcWidth = -1;
    private float npcHeight = -1;

    private int stopAIControlFlags = 0;
    private NpcAIBlockWithShield shieldBlockAI = null;

    protected NpcBase(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.levelingStats = new NpcLevelingStats(this);
        setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, 0);
        setPersistenceRequired();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new NpcNavigator(this, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                // Read by NpcAIAttackMeleeLongRange.getCoolDown(); absent by default on mobs in 1.21
                .add(Attributes.ATTACK_SPEED, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 35.0D);
    }

    /**
     * Goal wiring hook. Each concrete NPC type adds its original 1.12 task list here; the
     * entity constructor runs this through {@link #registerGoals()} exactly once.
     */
    protected void addAI() {
    }

    @Override
    protected void registerGoals() {
        addAI();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AI_TASKS, 0);
        builder.define(BED_POS, BlockPos.ZERO);
        builder.define(BED_DIRECTION, Direction.NORTH);
        builder.define(IS_SLEEPING, false);
        builder.define(SWINGING_ARMS, false);
        builder.define(SHIELD_DISABLED_TICK, 0);
        builder.define(SKIN_SETTINGS, "");
    }

    public void stopAIControlFlag(int flag) {
        stopAIControlFlags |= flag;
    }

    public void startAIControlFlag(int flag) {
        stopAIControlFlags &= ~flag;
    }

    public boolean isAIFlagStopped(int flag) {
        return (stopAIControlFlags & flag) > 0;
    }

    private ItemStack getShieldStack() {
        return getOffhandItem();
    }

    public void setShieldStack(ItemStack stack) {
        setItemSlot(EquipmentSlot.OFFHAND, stack);
    }

    public int getMaxHealthOverride() {
        return maxHealthOverride;
    }

    public void setMaxHealthOverride(int maxHealthOverride) {
        this.maxHealthOverride = maxHealthOverride;
        if (maxHealthOverride > 0 && getAttribute(Attributes.MAX_HEALTH) != null) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealthOverride);
            if (getHealth() < getMaxHealth()) {
                setHealth(getMaxHealth());
            }
        }
    }

    public void setAttackDamageOverride(int attackDamage) {
        this.attackDamage = attackDamage;
        if (getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(attackDamage);
        }
    }

    public void setArmorValueOverride(int armorValue) {
        this.armorValue = armorValue;
    }

    public int getArmorValueOverride() {
        return armorValue;
    }

    public int getAttackDamageOverride() {
        return attackDamage;
    }

    public void setCustomEquipmentOverride(boolean val) {
        hasCustomEquipment = val;
    }

    public boolean getCustomEquipmentOverride() {
        return hasCustomEquipment;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            ItemStack stack = getMainHandItem();
            if (!stack.isEmpty()) {
                stack.getItem().hurtEnemy(stack, living, this);
            }
        }
        return hit;
    }

    public final double getYOffset() {
        return -0.35D;
    }

    /**
     * 1.21 entity dimensions are final per Pose; the original 1.12 code rescaled the hitbox
     * directly. The stored faction width/height are applied through the overridable default
     * dimensions hook instead.
     */
    public void setNpcSize(float width, float height) {
        this.npcWidth = width;
        this.npcHeight = height;
        refreshDimensions();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        if (npcWidth > 0 && npcHeight > 0) {
            return EntityDimensions.scalable(npcWidth, npcHeight);
        }
        return super.getDefaultDimensions(pose);
    }

    public double getDefaultMoveSpeed() {
        return getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    public float getNpcWidth() {
        return npcWidth;
    }

    public float getNpcHeight() {
        return npcHeight;
    }

    @Override
    public int getMaxFallDistance() {
        return getTarget() == null ? 4 : 4 + (int) (getHealth() / 3);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) {
        BlockState stateBelow = level.getBlockState(pos.below());
        if (stateBelow.getFluidState().is(FluidTags.LAVA) || stateBelow.is(Blocks.CACTUS)) {
            return -10;
        } else if (!stateBelow.getFluidState().isEmpty()) {
            return 0;
        }
        float light = getLitBlockWeight(pos);
        if (light < 0) {
            return 0;
        }
        return light + (stateBelow.isFaceSturdy(level, pos.below(), Direction.UP) ? 1 : 0);
    }

    protected float getLitBlockWeight(BlockPos pos) {
        return level().getBrightness(LightLayer.BLOCK, pos) / 15F;
    }

    public double getDistanceSqFromHome() {
        if (!hasRestriction()) {
            return 0;
        }
        BlockPos home = getRestrictCenter();
        return distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D);
    }

    public Optional<BlockPos> getTownHallPosition() {
        return Optional.empty();
    }

    public void setHomeAreaAtCurrentPosition() {
        restrictTo(blockPosition(), getHomeRange());
    }

    public int getHomeRange() {
        return hasRestriction() ? Mth.floor(getRestrictRadius()) : 5;
    }

    public boolean shouldBeAtHome() {
        if (getTarget() != null || !hasRestriction()) {
            return false;
        }
        if (level().isRainingAt(blockPosition())) {
            setRainedOn(true);
        }
        return shouldSleep() || isWaitingForRainToStop();
    }

    private boolean isWaitingForRainToStop() {
        if (worksInRain() || !level().isRaining()) {
            setRainedOn(false);
            return false;
        }
        return rainedOn;
    }

    public boolean worksInRain() {
        return false;
    }

    public boolean isPassive() {
        return true;
    }

    private void setRainedOn(boolean rainedOn) {
        this.rainedOn = rainedOn;
    }

    public void setIsAIEnabled(boolean val) {
        aiEnabled = val;
    }

    public boolean getIsAIEnabled() {
        return aiEnabled && !AWNPCStatics.npcAIDebugMode;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return tryCommand(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public void openGUI(Player player) {
        com.skd.warhost.npc.init.AWNPCMenus.openNpc(player, this, com.skd.warhost.npc.init.AWNPCMenus.GUI_NPC_INVENTORY);
    }

    public void openAltGui(Player player) {
        // The original base implementation was empty; subtypes override this.
    }

    public boolean hasAltGui() {
        return false;
    }

    protected boolean tryCommand(Player player) {
        boolean baton = !EntityTools.getItemFromEitherHand(player, ItemCommandBaton.class).isEmpty();
        if (!baton) {
            if (!level().isClientSide()) {
                if (player.isShiftKeyDown()) {
                    if (followingPlayerName != null && followingPlayerName.equals(player.getName().getString())) {
                        followingPlayerName = null;
                    } else {
                        followingPlayerName = player.getName().getString();
                    }
                } else {
                    openGUI(player);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (isSleeping()) {
            return false;
        }
        Entity trueSource = source.getEntity();
        if (trueSource != null && !canBeAttackedBy(trueSource)) {
            return false;
        }
        if (!level().isClientSide() && shieldBlockAI != null) {
            shieldBlockAI.onPreDamage(source, damage);
        }
        return super.hurt(source, damage);
    }

    @Override
    public void aiStep() {
        if (isUsingItem() && !isPassenger()) {
            setSpeed(getSpeed() * 0.2F);
            setSprinting(false);
        }
        super.aiStep();
    }

    public final ItemStack getItemStackFromSlot(int slot) {
        if (slot == ORDER_SLOT) {
            return ordersStack;
        } else if (slot == UPKEEP_SLOT) {
            return upkeepStack;
        } else if (slot >= 0 && slot < EquipmentSlot.values().length) {
            return getItemBySlot(EquipmentSlot.values()[slot]);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (slot == EquipmentSlot.MAINHAND) {
            onWeaponInventoryChanged();
        }
        if (slot == EquipmentSlot.OFFHAND) {
            onOffhandInventoryChanged();
        }
    }

    public final void setItemStackToSlot(int slot, ItemStack stack) {
        if (slot >= 0 && slot < EquipmentSlot.values().length) {
            setItemSlot(EquipmentSlot.values()[slot], stack);
        } else if (slot == UPKEEP_SLOT) {
            upkeepStack = stack;
        } else if (slot == ORDER_SLOT) {
            ordersStack = stack;
            onOrdersInventoryChanged();
        }
    }

    public int getAITasks() {
        return entityData.get(AI_TASKS);
    }

    public final void addAITask(int task) {
        int tasks = getAITasks();
        if (tasks != (tasks | task)) {
            entityData.set(AI_TASKS, tasks | task);
        }
    }

    public final void removeAITask(int task) {
        int tasks = getAITasks();
        if (tasks != (tasks & ~task)) {
            entityData.set(AI_TASKS, tasks & ~task);
        }
    }

    public final void addExperience(int amount) {
        getLevelingStats().addExperience(amount);
    }

    public void readAdditionalItemData(CompoundTag tag) {
        ListTag equipmentList = tag.getList("equipment", Tag.TAG_COMPOUND);
        for (int i = 0; i < equipmentList.size(); i++) {
            CompoundTag equipmentTag = equipmentList.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(registryAccess(), equipmentTag);
            if (equipmentTag.contains(SLOT_NUM_TAG)) {
                setItemStackToSlot(equipmentTag.getInt(SLOT_NUM_TAG), stack);
            }
        }
        readBaseTags(tag);
    }

    public void writeAdditionalItemData(CompoundTag tag) {
        ListTag equipmentList = new ListTag();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag equipmentTag = (CompoundTag) stack.save(registryAccess());
            equipmentTag.putInt(SLOT_NUM_TAG, slot.ordinal());
            equipmentList.add(equipmentTag);
        }
        tag.put("equipment", equipmentList);
        writeBaseTags(tag);
    }

    public boolean isValidOrdersStack(ItemStack stack) {
        return false;
    }

    public void onOrdersInventoryChanged() {
    }

    public void onWeaponInventoryChanged() {
    }

    public void onOffhandInventoryChanged() {
        if (!level().isClientSide()) {
            ItemStack mainhandStack = getMainHandItem();
            ItemStack offhandStack = getOffhandItem();
            if (offhandStack.is(Items.SHIELD) && !isBow(mainhandStack.getItem())) {
                if (shieldBlockAI != null) {
                    goalSelector.removeGoal(shieldBlockAI);
                }
                shieldBlockAI = initShieldAI();
                goalSelector.addGoal(3, shieldBlockAI);
            } else {
                if (shieldBlockAI != null) {
                    goalSelector.removeGoal(shieldBlockAI);
                }
                shieldBlockAI = null;
            }
        }
    }

    private NpcAIBlockWithShield initShieldAI() {
        if (shieldBlockAI == null) {
            shieldBlockAI = new NpcAIBlockWithShield(this);
        }
        return shieldBlockAI;
    }

    public abstract String getNpcSubType();

    public abstract String getNpcType();

    public String getNpcFullType() {
        String type = getNpcType();
        if (type == null || type.isEmpty()) {
            throw new IllegalStateException("Type must not be null or empty");
        }
        String sub = getNpcSubType();
        if (sub == null) {
            throw new IllegalStateException("Subtype must not be null...type: " + type);
        }
        return sub.isEmpty() ? type : type + "." + sub;
    }

    @Override
    public Component getName() {
        Component name = Component.translatable("entity.warhost." + getNpcFullType() + ".name");
        if (hasCustomName()) {
            return Component.literal(name.getString() + " : " + getCustomName().getString());
        }
        return name;
    }

    public final NpcLevelingStats getLevelingStats() {
        return levelingStats;
    }

    @Override
    public ItemStack getPickResult() {
        return ItemNpcSpawner.getSpawnerItemForNpc(this);
    }

    public final long getIDForSkin() {
        return getUUID().getLeastSignificantBits();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setItemSlot(slot, ItemStack.EMPTY);
        }
        super.readAdditionalSaveData(tag);
        if (tag.contains("home")) {
            restrictTo(BlockPos.of(tag.getLong("home")), tag.getInt("homeRange"));
        }
        if (tag.contains(BED_DIRECTION_TAG)) {
            setBedDirection(Direction.from3DDataValue(tag.getByte(BED_DIRECTION_TAG)));
        }
        if (tag.contains(IS_SLEEPING_TAG)) {
            setSleeping(tag.getBoolean(IS_SLEEPING_TAG));
        }
        if (tag.contains(CACHED_BED_POS_TAG)) {
            cachedBedPos = BlockPos.of(tag.getLong(CACHED_BED_POS_TAG));
        }
        if (tag.contains(BED_POS_TAG)) {
            setBedPosition(BlockPos.of(tag.getLong(BED_POS_TAG)));
        }
        if (tag.contains(FOUND_BED_TAG)) {
            foundBed = tag.getBoolean(FOUND_BED_TAG);
        }
        originalWidth = tag.getFloat("originalWidth");
        originalHeight = tag.getFloat("originalHeight");
        readBaseTags(tag);
        onWeaponInventoryChanged();
        onOffhandInventoryChanged();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!hasRestriction()) {
            Optional<BlockPos> position = getTownHallPosition();
            if (position.isPresent()) {
                restrictTo(position.get(), getHomeRange());
            } else {
                setHomeAreaAtCurrentPosition();
            }
        }
        tag.putLong("home", getRestrictCenter().asLong());
        tag.putInt("homeRange", getHomeRange());
        tag.putByte(BED_DIRECTION_TAG, (byte) getBedDirection().get3DDataValue());
        tag.putBoolean(IS_SLEEPING_TAG, isSleeping());
        if (cachedBedPos != null) {
            tag.putLong(CACHED_BED_POS_TAG, cachedBedPos.asLong());
        }
        tag.putLong(BED_POS_TAG, getBedPosition().asLong());
        tag.putBoolean(FOUND_BED_TAG, foundBed);
        tag.putFloat("originalWidth", originalWidth);
        tag.putFloat("originalHeight", originalHeight);
        writeBaseTags(tag);
    }

    private void readBaseTags(CompoundTag tag) {
        if (tag.contains(ORDERS_STACK_TAG)) {
            setItemStackToSlot(ORDER_SLOT, ItemStack.parseOptional(registryAccess(), tag.getCompound(ORDERS_STACK_TAG)));
        }
        if (tag.contains(UPKEEP_STACK_TAG)) {
            setItemStackToSlot(UPKEEP_SLOT, ItemStack.parseOptional(registryAccess(), tag.getCompound(UPKEEP_STACK_TAG)));
        }
        if (tag.contains(LEVELING_STATS_TAG)) {
            getLevelingStats().readFromNBT(tag.getCompound(LEVELING_STATS_TAG));
        }
        if (tag.contains(MAX_HEALTH_TAG) && getAttribute(Attributes.MAX_HEALTH) != null) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(tag.getFloat(MAX_HEALTH_TAG));
        }
        if (tag.contains(HEALTH_TAG)) {
            setHealth(tag.getFloat(HEALTH_TAG));
        }
        if (tag.contains("name")) {
            setCustomName(Component.literal(tag.getString("name")));
        }
        if (tag.contains("food")) {
            setFoodRemaining(tag.getInt("food"));
        }
        if (tag.contains(ATTACK_DAMAGE_OVERRIDE_TAG)) {
            setAttackDamageOverride(tag.getInt(ATTACK_DAMAGE_OVERRIDE_TAG));
        }
        if (tag.contains(ARMOR_VALUE_OVERRIDE_TAG)) {
            setArmorValueOverride(tag.getInt(ARMOR_VALUE_OVERRIDE_TAG));
        }
        if (tag.contains(AI_ENABLED_TAG)) {
            setIsAIEnabled(tag.getBoolean(AI_ENABLED_TAG));
        }
        if (tag.contains("donotpursue")) {
            setDoNotPursue(tag.getBoolean("donotpursue"));
        }
        if (tag.contains(HAS_CUSTOM_EQUIPMENT_TAG)) {
            setCustomEquipmentOverride(tag.getBoolean(HAS_CUSTOM_EQUIPMENT_TAG));
        }
        setSkinSettings(NpcSkinSettings.deserializeNBT(tag.getCompound("skinSettings")).minimizeData());
        owner = Owner.deserializeFromNBT(tag);
    }

    private void writeBaseTags(CompoundTag tag) {
        if (!ordersStack.isEmpty()) {
            tag.put(ORDERS_STACK_TAG, ordersStack.save(registryAccess()));
        }
        if (!upkeepStack.isEmpty()) {
            tag.put(UPKEEP_STACK_TAG, upkeepStack.save(registryAccess()));
        }
        tag.put(LEVELING_STATS_TAG, getLevelingStats().writeToNBT(new CompoundTag()));
        tag.putFloat(MAX_HEALTH_TAG, getMaxHealth());
        tag.putFloat(HEALTH_TAG, getHealth());
        if (hasCustomName()) {
            tag.putString("name", getCustomName().getString());
        }
        tag.putInt("food", getFoodRemaining());
        tag.putInt(ATTACK_DAMAGE_OVERRIDE_TAG, attackDamage);
        tag.putInt(ARMOR_VALUE_OVERRIDE_TAG, armorValue);
        tag.putBoolean(AI_ENABLED_TAG, aiEnabled);
        tag.putBoolean("donotpursue", doNotPursue);
        tag.putBoolean(HAS_CUSTOM_EQUIPMENT_TAG, hasCustomEquipment);
        tag.put("skinSettings", skinSettings.serializeNBT());
        owner.serializeToNBT(tag);
    }

    public final ResourceLocation getTexture() {
        return skinSettings.getTexture(this);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("ownerName")) {
            owner = Owner.deserializeFromNBT(tag);
        } else if (tag.contains(NpcSkinSettings.PACKET_TAG_NAME)) {
            skinSettings.handlePacketData(tag);
        } else if (tag.contains(ATTACK_TARGET_TAG)) {
            Entity entity = level().getEntity(tag.getInt(ATTACK_TARGET_TAG));
            if (entity instanceof LivingEntity living) {
                setTarget(living);
            }
        }
    }

    public double getDistanceSq(BlockPos pos) {
        return distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
    }

    public double getDistanceSq(double x, double y, double z) {
        return distanceToSqr(x, y, z);
    }

    public double getDistanceSq(net.minecraft.world.entity.Entity entity) {
        return distanceToSqr(entity);
    }

    @Nullable
    public BlockPos findBed() {
        if (!foundBed) {
            int originX = Mth.floor(getX());
            int originY = Mth.floor(getY());
            int originZ = Mth.floor(getZ());
            int maxSearchRange = 6;
            List<BlockPos> foundBeds = new ArrayList<>();
            for (int x = originX - maxSearchRange; x <= originX + maxSearchRange; x++) {
                for (int y = originY - maxSearchRange; y <= originY + maxSearchRange; y++) {
                    for (int z = originZ - maxSearchRange; z <= originZ + maxSearchRange; z++) {
                        BlockState state = level().getBlockState(new BlockPos(x, y, z));
                        if (state.getBlock() instanceof BedBlock) {
                            if (state.getValue(BedBlock.PART) != BedPart.FOOT) {
                                continue;
                            }
                            if (!state.getValue(BedBlock.OCCUPIED)) {
                                foundBeds.add(new BlockPos(x, y, z));
                            }
                        }
                    }
                }
            }

            int closestBedIndex = -1;
            for (int i = 0; i < foundBeds.size(); i++) {
                double bedDistance = foundBeds.get(i).distToCenterSqr(originX, originY, originZ);
                if (closestBedIndex == -1
                        || bedDistance < foundBeds.get(closestBedIndex).distToCenterSqr(originX, originY, originZ)) {
                    closestBedIndex = i;
                }
            }
            if (closestBedIndex == -1) {
                foundBed = false;
                return null;
            }
            foundBed = true;
            cachedBedPos = foundBeds.get(closestBedIndex);
        }

        BlockState state = level().getBlockState(cachedBedPos);
        if (state.getBlock() instanceof BedBlock) {
            return cachedBedPos;
        }
        foundBed = false;
        return null;
    }

    public boolean lieDown(BlockPos pos) {
        if (!foundBed) {
            return false;
        }
        if (level().isLoaded(pos) && level().getBlockState(pos).getBlock() instanceof BedBlock) {
            BlockState state = level().getBlockState(pos);
            if (state.getValue(BedBlock.OCCUPIED)) {
                foundBed = false;
                return false;
            }
            state = state.setValue(BedBlock.OCCUPIED, true);
            level().setBlockAndUpdate(pos, state);
            setBedPosition(pos);
            setBedDirection(state.getValue(BedBlock.FACING));
            setSleeping(true);
            originalHeight = getBbHeight();
            originalWidth = getBbWidth();
            setNpcSize(0.2F, 0.2F);
            setPositionToBed();
            return true;
        }
        return false;
    }

    public void wakeUp() {
        setSleeping(false);
        BlockPos bedPos = getBedPosition();
        BlockState bedState = level().getBlockState(bedPos);
        if (bedState.getBlock() instanceof BedBlock) {
            level().setBlock(bedPos, bedState.setValue(BedBlock.OCCUPIED, false), 4);
        }

        Direction bedDirection = getBedDirection();
        setNpcSize(originalWidth, originalHeight);

        if (tryMovingToBedside(bedPos.relative(bedDirection.getClockWise()))) {
            return;
        }
        if (tryMovingToBedside(bedPos.relative(bedDirection.getCounterClockWise()))) {
            return;
        }
        BlockPos offsetPos = bedPos.relative(bedDirection.getOpposite());
        if (tryMovingToBedside(offsetPos)) {
            return;
        }
        if (tryMovingToBedside(offsetPos.relative(bedDirection.getClockWise()))) {
            return;
        }
        tryMovingToBedside(offsetPos.relative(bedDirection.getCounterClockWise()));
    }

    private boolean tryMovingToBedside(BlockPos posToMove) {
        if (level().getBlockState(posToMove).blocksMotion()) {
            return false;
        }
        if (level().getBlockState(posToMove.above()).blocksMotion()) {
            return false;
        }
        if (!level().getBlockState(posToMove.below()).blocksMotion()) {
            return false;
        }
        aiEnabled = false;
        setPos(posToMove.getX() + 0.5, posToMove.getY() + 0.5, posToMove.getZ() + 0.5);
        aiEnabled = true;
        return true;
    }

    private BlockPos getBedPosition() {
        return entityData.get(BED_POS);
    }

    private void setBedPosition(BlockPos pos) {
        entityData.set(BED_POS, pos);
    }

    public void setPositionToBed() {
        if (cachedBedPos != null) {
            setPos(cachedBedPos.getX() + 0.5F, cachedBedPos.getY() + 0.6F, cachedBedPos.getZ() + 0.5F);
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isSleeping()) {
            super.travel(Vec3.ZERO);
        } else {
            super.travel(travelVector);
        }
    }

    public boolean isBedCacheValid() {
        return cachedBedPos != null && level().getBlockState(cachedBedPos).getBlock() instanceof BedBlock;
    }

    @Override
    public void playerTouch(Player player) {
        if (!isSleeping()) {
            super.playerTouch(player);
        }
    }

    @Override
    public boolean isPushable() {
        return !isSleeping();
    }

    private void setSleeping(boolean sleeping) {
        entityData.set(IS_SLEEPING, sleeping);
    }

    public boolean isSleeping() {
        return entityData.get(IS_SLEEPING);
    }

    private void setBedDirection(Direction direction) {
        entityData.set(BED_DIRECTION, direction);
    }

    public Direction getBedDirection() {
        return entityData.get(BED_DIRECTION);
    }

    public boolean shouldSleep() {
        return !com.skd.warhost.core.util.WorldTools.isDaytimeInDimension(level());
    }

    public float getBedOrientationInDegrees() {
        BlockPos bedLocation = getBedPosition();
        BlockState state = bedLocation == null ? null : level().getBlockState(bedLocation);
        if (state != null && state.getBlock() instanceof BedBlock) {
            Direction facing = state.getValue(BedBlock.FACING);
            switch (facing) {
                case SOUTH:
                    return 90.0F;
                case WEST:
                    return 0.0F;
                case NORTH:
                    return 270.0F;
                case EAST:
                    return 180.0F;
                default:
                    return 0.0F;
            }
        }
        return 0.0F;
    }

    public boolean isSwingingArms() {
        return entityData.get(SWINGING_ARMS);
    }

    public void setSwingingArms(boolean swingingArms) {
        entityData.set(SWINGING_ARMS, swingingArms);
    }

    public int getShieldDisabledTick() {
        return entityData.get(SHIELD_DISABLED_TICK);
    }

    public void setShieldDisabledTick(int count) {
        entityData.set(SHIELD_DISABLED_TICK, count);
    }

    public void decrementShieldDisabledTick() {
        entityData.set(SHIELD_DISABLED_TICK, getShieldDisabledTick() - 1);
    }

    public boolean isFemale() {
        return false;
    }

    public NpcSkinSettings getSkinSettings() {
        return skinSettings;
    }

    public void setSkinSettings(NpcSkinSettings skinSettings) {
        this.skinSettings = skinSettings;
        this.skinSettings.onNpcSet(this);
        if (!level().isClientSide()) {
            entityData.set(SKIN_SETTINGS, this.skinSettings.serializeNBT().toString());
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SKIN_SETTINGS.equals(key)) {
            String data = entityData.get(SKIN_SETTINGS);
            if (!data.isEmpty()) {
                try {
                    this.skinSettings = NpcSkinSettings.deserializeNBT(
                            net.minecraft.nbt.TagParser.parseTag(data));
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ignored) {
                    // Keep the previous settings when a malformed tag arrives.
                }
            }
        }
    }

    public boolean isBow(Item item) {
        return item instanceof BowItem || item == Items.BOW;
    }

    @Override
    public void setOwner(Player player) {
        owner = new Owner(player);
    }

    @Override
    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public void setOwnerName(String name) {
        owner = new Owner(level(), name);
    }

    @Override
    public boolean isOwner(Player player) {
        return owner.isOwnerOrSameTeamOrFriend(player);
    }

    @Override
    public Owner getOwner() {
        return owner;
    }

    @Override
    public net.minecraft.world.scores.PlayerTeam getTeam() {
        return level().getScoreboard().getPlayersTeam(owner.getName());
    }

    public boolean hasCommandPermissions(Owner owner) {
        return hasCommandPermissions(owner.getUUID(), owner.getName());
    }

    public boolean hasCommandPermissions(UUID playerId, String playerName) {
        return owner.playerHasCommandPermissions(level(), playerId, playerName);
    }

    public abstract boolean isHostileTowards(Entity e);

    public abstract boolean canTarget(Entity e);

    public abstract boolean canBeAttackedBy(Entity e);

    @Nullable
    public final LivingEntity getFollowingEntity() {
        if (followingPlayerName == null) {
            return null;
        }
        return level().players().stream()
                .filter(p -> p.getName().getString().equals(followingPlayerName))
                .findFirst().orElse(null);
    }

    public final void setFollowingEntity(LivingEntity entity) {
        if (entity instanceof Player player && hasCommandPermissions(entity.getUUID(), entity.getName().getString())) {
            followingPlayerName = player.getName().getString();
        }
    }

    public final void clearFollowingEntity() {
        followingPlayerName = null;
    }

    public void setDoNotPursue(boolean val) {
        doNotPursue = val;
    }

    public boolean getDoNotPursue() {
        return doNotPursue;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    public final void repackEntity(Player player) {
        if (AWNPCStatics.repackCreativeOnly && !player.isCreative()) {
            return;
        }
        if (!player.level().isClientSide() && isAlive()) {
            onRepack();
            ItemStack item = com.skd.warhost.core.util.InventoryTools.mergeItemStack(
                    new PlayerMainInvWrapper(player.getInventory()), getItemToSpawn());
            if (!item.isEmpty()) {
                player.drop(item, false);
            }
        }
        discard();
    }

    private ItemStack getItemToSpawn() {
        return ItemNpcSpawner.getSpawnerItemForNpc(this);
    }

    protected void onRepack() {
    }

    public int getFoodRemaining() {
        return 0;
    }

    public void setFoodRemaining(int food) {
    }

    public boolean requiresUpkeep() {
        return this instanceof IKeepFood;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
    }

    public void updateDamageFromLevel() {
        if (getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getLeveledAttack());
        }
    }

    private double getLeveledAttack() {
        double dmg = getBaseAttack();
        int level = getLevelingStats().getLevel();
        return dmg * (1 + level * AWNPCStatics.npcLevelDamageMultiplier);
    }

    private double getBaseAttack() {
        NpcDefault npcDefault;
        if (this instanceof NpcFaction faction) {
            npcDefault = NpcDefaultsRegistry.getFactionNpcDefault(faction);
        } else if (this instanceof NpcPlayerOwned owned) {
            npcDefault = NpcDefaultsRegistry.getOwnedNpcDefault(owned);
        } else {
            npcDefault = null;
        }
        return npcDefault == null ? 1D : npcDefault.getBaseAttack();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return super.canBeAffected(effect);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GENERIC_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    public void rideTick() {
        super.rideTick();
        // Mounted NPCs follow the body yaw of their mount (otherwise they face away from it).
        if (getVehicle() instanceof net.minecraft.world.entity.LivingEntity mount) {
            this.yBodyRot = mount.yBodyRot;
            this.yBodyRotO = mount.yBodyRotO;
        }
    }

    @Override
    public void tick() {
        if (getShieldDisabledTick() > 0) {
            decrementShieldDisabledTick();
        }
        if (tickCount % 200 == 0 && getHealth() < getMaxHealth() && isAlive()
                && (!requiresUpkeep() || getFoodRemaining() > 0)) {
            setHealth(getHealth() + 1);
        }
        super.tick();
    }

    public void onStuckDetected() {
    }
}
