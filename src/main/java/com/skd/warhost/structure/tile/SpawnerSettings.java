package com.skd.warhost.structure.tile;

import com.mojang.logging.LogUtils;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.util.LegacyItemStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Port of the 1.12 advanced spawner settings. */
public class SpawnerSettings {
    private static final Logger LOG = LogUtils.getLogger();
    private static final Set<String> UNKNOWN_ENTITY_IDS_LOGGED = ConcurrentHashMap.newKeySet();
    private static final String RESPOND_TO_REDSTONE_TAG = "respondToRedstone";
    private static final String REDSTONE_MODE_TAG = "redstoneMode";
    private static final String PREV_REDSTONE_STATE_TAG = "prevRedstoneState";
    private static final String MIN_DELAY_TAG = "minDelay";
    private static final String MAX_DELAY_TAG = "maxDelay";
    private static final String SPAWN_DELAY_TAG = "spawnDelay";
    private static final String PLAYER_RANGE_TAG = "playerRange";
    private static final String MOB_RANGE_TAG = "mobRange";
    private static final String SPAWN_RANGE_TAG = "spawnRange";
    private static final String MAX_NEARBY_MONSTERS_TAG = "maxNearbyMonsters";
    private static final String XP_TO_DROP_TAG = "xpToDrop";
    private static final String LIGHT_SENSITIVE_TAG = "lightSensitive";
    private static final String TRANSPARENT_TAG = "transparent";
    private static final String DEBUG_MODE_TAG = "debugMode";
    private static final String SPAWN_GROUPS_TAG = "spawnGroups";
    private static final String INVENTORY_TAG = "inventory";
    private static final String SPAWN_Y_OFFSET_TAG = "spawnYOffset";

    private final List<EntitySpawnGroup> spawnGroups = new ArrayList<>();
    private final ItemStackHandler inventory = new ItemStackHandler(9);
    private CompoundTag inventoryTag = new CompoundTag();

    private boolean debugMode;
    private boolean transparent;
    private boolean respondToRedstone;
    private boolean redstoneMode;
    private boolean prevRedstoneState;

    private int playerRange;
    private int mobRange;
    private int range = 4;

    private int maxDelay = 20 * 20;
    private int minDelay = 20 * 10;
    private int spawnDelay = maxDelay;
    private int maxNearbyMonsters;
    private boolean lightSensitive;
    private int xpToDrop;
    private int spawnYOffset = 0;
    private boolean isOneShotSpawner;
    private String factionName = "";

    float blockHardness = 2.f;

    private Level world;
    private BlockPos pos;

    public boolean hasWorld() {
        return world != null;
    }

    public static SpawnerSettings getDefaultSettings() {
        SpawnerSettings settings = new SpawnerSettings();
        settings.playerRange = 16;
        settings.mobRange = 4;
        settings.maxNearbyMonsters = 8;
        EntitySpawnGroup group = new EntitySpawnGroup(settings);
        group.addSpawnSetting(new EntitySpawnSettings(group));
        settings.addSpawnGroup(group);
        return settings;
    }

    public void setWorld(Level world, BlockPos pos) {
        this.world = world;
        this.pos = pos;
    }

    public void onUpdate() {
        if (!respondToRedstone) {
            updateNormalMode();
        } else if (redstoneMode) {
            updateRedstoneModePulse();
        } else {
            updateRedstoneModeToggle();
        }
        if (spawnGroups.isEmpty() && world != null && pos != null) {
            world.removeBlock(pos, false);
        }
    }

    private void updateRedstoneModeToggle() {
        prevRedstoneState = world.hasNeighborSignal(pos);
        if (respondToRedstone && !redstoneMode && !prevRedstoneState) {
            return;
        }
        updateNormalMode();
    }

    private void updateRedstoneModePulse() {
        boolean powered = world.hasNeighborSignal(pos);
        if (!prevRedstoneState && powered) {
            spawnEntities();
        }
        prevRedstoneState = powered;
    }

    private void updateNormalMode() {
        if (spawnDelay > 0) {
            spawnDelay--;
        }
        if (spawnDelay <= 0) {
            int delayRange = maxDelay - minDelay;
            spawnDelay = minDelay + (delayRange <= 0 ? 0 : world.getRandom().nextInt(delayRange));
            spawnEntities();
        }
    }

    private void spawnEntities() {
        if (checkSpawnConditions()) {
            return;
        }
        int totalWeight = 0;
        for (EntitySpawnGroup group : spawnGroups) {
            totalWeight += group.groupWeight;
        }
        int rand = totalWeight == 0 ? 0 : world.getRandom().nextInt(totalWeight);
        int check = 0;
        EntitySpawnGroup toSpawn = null;
        int index = 0;
        for (EntitySpawnGroup group : spawnGroups) {
            check += group.groupWeight;
            if (rand < check) {
                toSpawn = group;
                break;
            }
            index++;
        }
        if (toSpawn != null) {
            toSpawn.spawnEntities(world, pos, index, spawnYOffset, range);
            if (toSpawn.shouldRemove()) {
                spawnGroups.remove(toSpawn);
            }
        }
    }

    private boolean checkSpawnConditions() {
        if (checkLight()) {
            return true;
        }
        if (!checkPlayerConditions()) {
            return true;
        }
        return checkNearbyMobs();
    }

    private boolean checkLight() {
        if (lightSensitive) {
            return world.getMaxLocalRawBrightness(pos) >= 8;
        }
        return false;
    }

    private boolean checkNearbyMobs() {
        if (maxNearbyMonsters > 0 && mobRange > 0) {
            int nearbyCount = world.getEntitiesOfClass(LivingEntity.class,
                    new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos), net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(1, 1, 1))).inflate(mobRange, mobRange, mobRange)).size();
            if (nearbyCount >= maxNearbyMonsters) {
                LOG.debug("skipping spawning because of too many nearby entities");
                return true;
            }
        }
        return false;
    }

    private boolean checkPlayerConditions() {
        if (playerRange > 0) {
            List<Player> nearbyPlayers = getPlayersWithinAABB();
            if (nearbyPlayers.isEmpty()) {
                return false;
            }
            for (Player player : nearbyPlayers) {
                if ((debugMode || (!player.isCreative() && !player.isSpectator())) && !isContinuousSpawnerOfFriendlyFaction(player)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isContinuousSpawnerOfFriendlyFaction(Player player) {
        // FactionTracker is not part of the ported NPC module yet; hostile-by-default is preserved.
        return false;
    }

    private List<Player> getPlayersWithinAABB() {
        List<Player> players = new ArrayList<>();
        AABB area = new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos), net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(1, 1, 1))).inflate(playerRange, playerRange, playerRange);
        for (Player player : world.players()) {
            if (player.getBoundingBox().intersects(area)) {
                players.add(player);
            }
        }
        return players;
    }

    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putBoolean(RESPOND_TO_REDSTONE_TAG, respondToRedstone);
        if (respondToRedstone) {
            tag.putBoolean(REDSTONE_MODE_TAG, redstoneMode);
            tag.putBoolean(PREV_REDSTONE_STATE_TAG, prevRedstoneState);
        }
        tag.putInt(MIN_DELAY_TAG, minDelay);
        tag.putInt(MAX_DELAY_TAG, maxDelay);
        tag.putInt(SPAWN_DELAY_TAG, spawnDelay);
        tag.putInt(PLAYER_RANGE_TAG, playerRange);
        tag.putInt(MOB_RANGE_TAG, mobRange);
        tag.putInt(SPAWN_RANGE_TAG, range);
        tag.putInt(MAX_NEARBY_MONSTERS_TAG, maxNearbyMonsters);
        tag.putInt(XP_TO_DROP_TAG, xpToDrop);
        tag.putBoolean(LIGHT_SENSITIVE_TAG, lightSensitive);
        tag.putBoolean(TRANSPARENT_TAG, transparent);
        tag.putBoolean(DEBUG_MODE_TAG, debugMode);
        ListTag groupList = new ListTag();
        for (EntitySpawnGroup group : spawnGroups) {
            CompoundTag groupTag = new CompoundTag();
            group.writeToNBT(groupTag);
            groupList.add(groupTag);
        }
        tag.put(SPAWN_GROUPS_TAG, groupList);
        tag.putInt(SPAWN_Y_OFFSET_TAG, spawnYOffset);
        return tag;
    }

    public void readFromNBT(CompoundTag tag) {
        spawnGroups.clear();
        respondToRedstone = tag.getBoolean(RESPOND_TO_REDSTONE_TAG);
        if (respondToRedstone) {
            redstoneMode = tag.getBoolean(REDSTONE_MODE_TAG);
            prevRedstoneState = tag.getBoolean(PREV_REDSTONE_STATE_TAG);
        }
        minDelay = Math.max(tag.getInt(MIN_DELAY_TAG), 10);
        maxDelay = Math.max(tag.getInt(MAX_DELAY_TAG), 10);
        spawnDelay = tag.getInt(SPAWN_DELAY_TAG);
        playerRange = tag.getInt(PLAYER_RANGE_TAG);
        mobRange = tag.getInt(MOB_RANGE_TAG);
        range = tag.getInt(SPAWN_RANGE_TAG);
        maxNearbyMonsters = tag.getInt(MAX_NEARBY_MONSTERS_TAG);
        xpToDrop = tag.getInt(XP_TO_DROP_TAG);
        lightSensitive = tag.getBoolean(LIGHT_SENSITIVE_TAG);
        transparent = tag.getBoolean(TRANSPARENT_TAG);
        debugMode = tag.getBoolean(DEBUG_MODE_TAG);
        ListTag groupList = tag.getList(SPAWN_GROUPS_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < groupList.size(); i++) {
            EntitySpawnGroup group = new EntitySpawnGroup(this);
            group.readFromNBT(groupList.getCompound(i));
            spawnGroups.add(group);
        }
        if (tag.contains(INVENTORY_TAG)) {
            // The 1.12 inventory payload is kept in the tag for S2; GUI inventory is not exposed yet.
            inventoryTag = tag.getCompound(INVENTORY_TAG).copy();
        }
        if (tag.contains(SPAWN_Y_OFFSET_TAG)) {
            spawnYOffset = tag.getInt(SPAWN_Y_OFFSET_TAG);
        }
        updateSpawnProperties();
    }

    public void updateSpawnProperties() {
        if (world == null || world.isClientSide) {
            return;
        }
        isOneShotSpawner = false;
        factionName = "";
        if (spawnGroups.size() == 1 && spawnGroups.get(0).entitiesToSpawn.size() == 1) {
            EntitySpawnSettings entitySettings = spawnGroups.get(0).entitiesToSpawn.get(0);
            if (entitySettings.maxToSpawn == 1 && entitySettings.minToSpawn == 1 && entitySettings.remainingSpawnCount == 1) {
                isOneShotSpawner = true;
            }
            Entity entity = createEntity(world, entitySettings.entityId, entitySettings.customTag);
            factionName = entity instanceof NpcFaction
                    ? entitySettings.customTag == null ? "" : entitySettings.customTag.getString("factionName") : "";
        }
    }

    private static void logUnknownEntityId(ResourceLocation id) {
        if (UNKNOWN_ENTITY_IDS_LOGGED.add(id.toString())) {
            LOG.debug("Spawner entity id {} is neither a 1.12 NPC, a renamed vanilla id nor a registered entity; applying the AW2 fallback", id);
        }
    }

    @Nullable
    static Entity createEntity(Level world, ResourceLocation id) {
        return createEntity(world, id, null);
    }

    @Nullable
    public static Entity createEntity(Level world, ResourceLocation id, @Nullable CompoundTag customTag) {
        if (id == null || world == null) {
            return null;
        }
        try {
            LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(id);
            if (resolved.isNpc()) {
                return LegacySpawnerEntityIds.createNpc(world, resolved, customTag);
            }
            return resolved.entityType().map(type -> type.create(world)).orElse(null);
        } catch (Exception e) {
            LOG.debug("Could not create spawner entity {}: {}", id, e.getMessage());
            return null;
        }
    }

    public void addSpawnGroup(EntitySpawnGroup group) {
        spawnGroups.add(group);
    }

    public List<EntitySpawnGroup> getSpawnGroups() {
        return spawnGroups;
    }

    public boolean isLightSensitive() {
        return lightSensitive;
    }

    public void toggleLightSensitive() {
        this.lightSensitive = !lightSensitive;
    }

    public boolean isRespondToRedstone() {
        return respondToRedstone;
    }

    public void toggleRespondToRedstone() {
        this.respondToRedstone = !respondToRedstone;
    }

    public boolean getRedstoneMode() {
        return redstoneMode;
    }

    public void toggleRedstoneMode() {
        this.redstoneMode = !redstoneMode;
    }

    public int getPlayerRange() {
        return playerRange;
    }

    public void setPlayerRange(int playerRange) {
        this.playerRange = playerRange;
    }

    public int getMobRange() {
        return mobRange;
    }

    public void setMobRange(int mobRange) {
        this.mobRange = mobRange;
    }

    public int getSpawnRange() {
        return range;
    }

    public void setSpawnRange(int range) {
        this.range = range;
    }

    public int getMaxDelay() {
        return maxDelay;
    }

    public void setMaxDelay(int maxDelay) {
        if (minDelay > maxDelay) {
            minDelay = maxDelay;
        }
        this.maxDelay = maxDelay;
    }

    public int getMinDelay() {
        return minDelay;
    }

    public void setMinDelay(int minDelay) {
        if (minDelay > maxDelay) {
            maxDelay = minDelay;
        }
        this.minDelay = minDelay;
    }

    public int getSpawnDelay() {
        return spawnDelay;
    }

    public void setSpawnDelay(int spawnDelay) {
        if (spawnDelay > maxDelay) {
            maxDelay = spawnDelay;
        }
        if (spawnDelay < minDelay) {
            minDelay = spawnDelay;
        }
        this.spawnDelay = spawnDelay;
    }

    public int getMaxNearbyMonsters() {
        return maxNearbyMonsters;
    }

    public void setMaxNearbyMonsters(int maxNearbyMonsters) {
        this.maxNearbyMonsters = maxNearbyMonsters;
    }

    public void setXpToDrop(int xp) {
        this.xpToDrop = xp;
    }

    public void setBlockHardness(float hardness) {
        this.blockHardness = hardness;
    }

    public int getXpToDrop() {
        return xpToDrop;
    }

    public float getBlockHardness() {
        return blockHardness;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isDebugMode() {
        return debugMode;
    }

    public void toggleDebugMode() {
        debugMode = !debugMode;
    }

    public boolean isTransparent() {
        return transparent;
    }

    public void toggleTransparent() {
        this.transparent = !transparent;
    }

    public void setPos(BlockPos posIn) {
        this.pos = posIn;
    }

    public int getSpawnYOffset() {
        return spawnYOffset;
    }

    public void setSpawnYOffset(int spawnYOffset) {
        this.spawnYOffset = spawnYOffset;
    }

    public static boolean spawnsHostileNpcs(SpawnerSettings spawnerSettings) {
        return spawnsEntity(spawnerSettings, spawnerSettings::isHostileNpc);
    }

    private boolean isHostileNpc(Class<?> entityClass) {
        return NpcFaction.class.isAssignableFrom(entityClass);
    }

    private static boolean spawnsEntity(SpawnerSettings settings, Predicate<Class<?>> isEntityOfType) {
        List<EntitySpawnGroup> groups = settings.getSpawnGroups();
        if (groups.isEmpty()) {
            return false;
        }
        List<EntitySpawnSettings> spawnEntities = groups.get(0).getEntitiesToSpawn();
        if (spawnEntities.isEmpty()) {
            return false;
        }
        EntitySpawnSettings spawn = spawnEntities.get(0);
        LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(spawn.getEntityId());
        Class<?> entityClass = null;
        if (resolved.isNpc()) {
            AWNPCEntities.NpcDeclaration declaration = AWNPCEntities.getNpcDeclaration(resolved.npcType());
            if (declaration != null) {
                entityClass = declaration.getEntityClass();
            }
        } else {
            Optional<EntityType<?>> type = resolved.entityType();
            if (type.isPresent()) {
                entityClass = type.get().getBaseClass();
            }
        }
        return entityClass != null && isEntityOfType.test(entityClass);
    }

    public static final class EntitySpawnGroup {
        private int groupWeight = 1;
        private final List<EntitySpawnSettings> entitiesToSpawn = new ArrayList<>();
        private final SpawnerSettings settings;

        public EntitySpawnGroup(SpawnerSettings settings) {
            this.settings = settings;
        }

        public SpawnerSettings getParentSettings() {
            return settings;
        }

        public void setWeight(int weight) {
            this.groupWeight = weight <= 0 ? 1 : weight;
        }

        public void addSpawnSetting(EntitySpawnSettings setting) {
            entitiesToSpawn.add(setting);
        }

        private void spawnEntities(Level world, BlockPos spawnPos, int grpIndex, int yOffset, int range) {
            BlockPos offsetPos = spawnPos.above(yOffset);
            Iterator<EntitySpawnSettings> it = entitiesToSpawn.iterator();
            while (it.hasNext()) {
                EntitySpawnSettings entitySpawnSettings = it.next();
                entitySpawnSettings.spawnEntities(world, offsetPos, range);
                if (entitySpawnSettings.shouldRemove()) {
                    it.remove();
                }
            }
        }

        private boolean shouldRemove() {
            return entitiesToSpawn.isEmpty();
        }

        public List<EntitySpawnSettings> getEntitiesToSpawn() {
            return entitiesToSpawn;
        }

        public int getWeight() {
            return groupWeight;
        }

        public void writeToNBT(CompoundTag tag) {
            tag.putInt("groupWeight", groupWeight);
            ListTag settingsList = new ListTag();
            for (EntitySpawnSettings setting : entitiesToSpawn) {
                CompoundTag settingTag = new CompoundTag();
                setting.writeToNBT(settingTag);
                settingsList.add(settingTag);
            }
            tag.put("settingsList", settingsList);
        }

        public void readFromNBT(CompoundTag tag) {
            groupWeight = tag.getInt("groupWeight");
            ListTag settingsList = tag.getList("settingsList", Tag.TAG_COMPOUND);
            for (int i = 0; i < settingsList.size(); i++) {
                EntitySpawnSettings setting = new EntitySpawnSettings(this);
                setting.readFromNBT(settingsList.getCompound(i));
                if (!setting.shouldRemove()) {
                    entitiesToSpawn.add(setting);
                }
            }
        }
    }

    public static final class EntitySpawnSettings {
        private static final String ENTITY_ID_TAG = "entityId";
        private static final String CUSTOM_TAG = "customTag";
        private static final String MIN_TO_SPAWN_TAG = "minToSpawn";
        private static final String MAX_TO_SPAWN_TAG = "maxToSpawn";
        private static final String REMAINING_SPAWN_COUNT_TAG = "remainingSpawnCount";
        private static final String CUSTOM_NAME_TAG = "CustomName";
        private static final String HOSTILE_TAG = "hostile";
        private ResourceLocation entityId = ResourceLocation.withDefaultNamespace("pig");
        private CompoundTag customTag;
        private int minToSpawn = 2;
        private int maxToSpawn = 4;
        int remainingSpawnCount = -1;
        private boolean hostile = true;
        private boolean substituted;
        private final EntitySpawnGroup group;

        public EntitySpawnSettings(EntitySpawnGroup group) {
            this.group = group;
        }

        private EntitySpawnGroup getParentSettings() {
            return group;
        }

        public void writeToNBT(CompoundTag tag) {
            tag.putBoolean(HOSTILE_TAG, hostile);
            tag.putString(ENTITY_ID_TAG, entityId.toString());
            if (customTag != null) {
                tag.put(CUSTOM_TAG, customTag);
            }
            tag.putInt(MIN_TO_SPAWN_TAG, minToSpawn);
            tag.putInt(MAX_TO_SPAWN_TAG, maxToSpawn);
            tag.putInt(REMAINING_SPAWN_COUNT_TAG, remainingSpawnCount);
        }

        public void readFromNBT(CompoundTag tag) {
            hostile = !tag.contains(HOSTILE_TAG) || tag.getBoolean(HOSTILE_TAG);
            remainingSpawnCount = tag.getInt(REMAINING_SPAWN_COUNT_TAG);
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(ENTITY_ID_TAG));
            setEntityToSpawn(id == null ? ResourceLocation.withDefaultNamespace("pig") : id);
            if (tag.contains(CUSTOM_TAG)) {
                customTag = tag.getCompound(CUSTOM_TAG);
            }
            minToSpawn = tag.getInt(MIN_TO_SPAWN_TAG);
            maxToSpawn = tag.getInt(MAX_TO_SPAWN_TAG);
        }

        public void setEntityToSpawn(Entity entity) {
            hostile = !(entity instanceof net.minecraft.world.entity.AgeableMob);
            ResourceLocation registryName = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if (registryName != null) {
                setEntityToSpawn(registryName);
            }
        }

        public void setEntityToSpawn(ResourceLocation entityId) {
            this.entityId = entityId;
            this.substituted = false;
            LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(entityId);
            if (resolved.outcome() == LegacySpawnerEntityIds.Outcome.RENAMED_VANILLA
                    || resolved.outcome() == LegacySpawnerEntityIds.Outcome.MAPPED_MOD) {
                this.entityId = resolved.resolvedId();
            } else if (resolved.isSubstituted()) {
                this.entityId = resolved.resolvedId();
                this.substituted = true;
            } else if (resolved.isRemoved()) {
                // A removed entry is disabled regardless of its hostile flag.
                remainingSpawnCount = 0;
            } else if (resolved.isUnknown()) {
                logUnknownEntityId(entityId);
                if (hostile) {
                    this.entityId = ResourceLocation.withDefaultNamespace("zombie");
                } else {
                    remainingSpawnCount = 0;
                }
            }
        }

        public void setCustomSpawnTag(@Nullable CompoundTag tag) {
            this.customTag = tag;
        }

        public void setSpawnCountMin(int min) {
            this.minToSpawn = min;
        }

        public void setSpawnCountMax(int max) {
            this.maxToSpawn = Math.max(minToSpawn, max);
        }

        public void setSpawnLimitTotal(int total) {
            this.remainingSpawnCount = total;
        }

        private boolean shouldRemove() {
            return remainingSpawnCount == 0;
        }

        public ResourceLocation getEntityId() {
            return entityId;
        }

        public String getEntityName() {
            String name = entityId.toString();
            if (customTag != null && customTag.contains("factionName")) {
                return name.replace("faction", customTag.getString("factionName"));
            }
            return name;
        }

        public Optional<String> getCustomName() {
            if (customTag != null && customTag.contains(CUSTOM_NAME_TAG)) {
                return Optional.of(customTag.getString(CUSTOM_NAME_TAG));
            }
            return Optional.empty();
        }

        public int getSpawnMin() {
            return minToSpawn;
        }

        public int getSpawnMax() {
            return maxToSpawn;
        }

        public int getSpawnTotal() {
            return remainingSpawnCount;
        }

        public CompoundTag getCustomTag() {
            return customTag;
        }

        private int getNumToSpawn(RandomSource rand) {
            int randRange = maxToSpawn - minToSpawn;
            int toSpawn = randRange <= 0 ? minToSpawn : minToSpawn + rand.nextInt(randRange);
            if (remainingSpawnCount >= 0 && toSpawn > remainingSpawnCount) {
                toSpawn = remainingSpawnCount;
            }
            return toSpawn;
        }

        private void spawnEntities(Level world, BlockPos spawnPos, int range) {
            int toSpawn = getNumToSpawn(world.getRandom());
            for (int i = 0; i < toSpawn; i++) {
                Entity e = createEntity(world, entityId, customTag);
                if (e == null) {
                    return;
                }
                if (findAndSetSpawnLocation(world, spawnPos, range, e)) {
                    spawnEntityAt(e, world);
                    if (remainingSpawnCount > 0) {
                        remainingSpawnCount--;
                    }
                }
            }
        }

        private boolean findAndSetSpawnLocation(Level world, BlockPos spawnPos, int range, Entity e) {
            int spawnTry = 0;
            while (spawnTry < range + 5) {
                int x = spawnPos.getX() - range + world.getRandom().nextInt(range * 2 + 1);
                int z = spawnPos.getZ() - range + world.getRandom().nextInt(range * 2 + 1);
                for (int y = spawnPos.getY() - range; y <= spawnPos.getY() + range; y++) {
                    e.moveTo(x + 0.5d, y, z + 0.5d, world.getRandom().nextFloat() * 360, 0);
                    if (range == 0 || world.noCollision(e)) {
                        return true;
                    }
                }
                spawnTry++;
            }
            return false;
        }

        private void spawnEntityAt(Entity e, Level world) {
            setDataFromTag(e);
            world.addFreshEntity(e);
            setDataFromTag(e);
        }

        private void setDataFromTag(Entity e) {
            if (customTag != null) {
                customTag = LegacyItemStacks.upgradeCompound(customTag, e.registryAccess());
                if (customTag == null) {
                    return;
                }
                CompoundTag source = substituted
                        ? TemplateRuleEntityBase.filterForSubstitutedEntity(customTag) : customTag;
                CompoundTag temp = new CompoundTag();
                e.saveWithoutId(temp);
                for (String key : source.getAllKeys()) {
                    Tag value = source.get(key);
                    if (value != null) {
                        temp.put(key, value.copy());
                    }
                }
                TemplateRuleEntityBase.normalizeCustomName(temp, e);
                e.load(temp);
            }
        }
    }
}
