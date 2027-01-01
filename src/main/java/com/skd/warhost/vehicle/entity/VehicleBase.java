package com.skd.warhost.vehicle.entity;

import com.skd.warhost.core.owner.IOwnable;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.MathUtils;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFactionSiegeEngineer;
import com.skd.warhost.vehicle.VehicleVarHelpers.DummyVehicleHelper;
import com.skd.warhost.vehicle.armors.IVehicleArmor;
import com.skd.warhost.vehicle.entity.materials.IVehicleMaterial;
import com.skd.warhost.vehicle.entity.types.VehicleType;
import com.skd.warhost.vehicle.helpers.VehicleAmmoHelper;
import com.skd.warhost.vehicle.helpers.VehicleFiringHelper;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.helpers.VehicleMoveHelper;
import com.skd.warhost.vehicle.helpers.VehicleUpgradeHelper;
import com.skd.warhost.vehicle.inventory.VehicleInventory;
import com.skd.warhost.vehicle.missiles.AmmoHwachaRocket;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.pathing.Navigator;
import com.skd.warhost.vehicle.pathing.Node;
import com.skd.warhost.vehicle.pathing.PathWorldAccessEntity;
import com.skd.warhost.vehicle.registry.VehicleRegistry;
import com.skd.warhost.vehicle.upgrades.IVehicleUpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VehicleBase extends Entity implements IEntityAdditionalSpawnData, IMissileHitCallback, IPathableEntity, IOwnable {
    private static final EntityDataAccessor<Float> VEHICLE_HEALTH =
            SynchedEntityData.defineId(VehicleBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> FORWARD_INPUT =
            SynchedEntityData.defineId(VehicleBase.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> STRAFE_INPUT =
            SynchedEntityData.defineId(VehicleBase.class, EntityDataSerializers.BYTE);

    public float baseForwardSpeed;
    public float baseStrafeSpeed;
    public float basePitchMin;
    public float basePitchMax;
    private float baseTurretRotationMax;
    private float baseLaunchSpeedMax;
    public float baseHealth = 100;
    private float baseAccuracy = 1.f;
    public float baseWeight = 1000;
    private int baseReloadTicks = 100;
    private float baseGenericResist = 0.f;
    private float baseFireResist = 0.f;
    private float baseExplosionResist = 0.f;
    private int hurtInvulTicks = 0;

    public float currentForwardSpeedMax = 0.42f;
    public float currentStrafeSpeedMax = 2.0f;
    public int currentReloadTicks = 100;
    public float currentTurretPitchMin = 0.f;
    public float currentTurretPitchMax = 90.f;
    public float currentLaunchSpeedPowerMax = 32.321f;
    public float currentGenericResist = 0.f;
    public float currentFireResist = 0.f;
    public float currentExplosionResist = 0.f;
    public float currentWeight = 1000.f;
    public float currentTurretPitchSpeed = 0.f;
    public float currentTurretYawSpeed = 0.f;
    public float currentAccuracy = 1.f;
    public float currentTurretRotationMax = 45.f;

    public float localTurretRotationHome = 0.f;
    public float localTurretRotation = 0.f;
    public float localTurretDestRot = 0.f;
    private float localTurretRotInc = 1.f;
    public float localTurretPitch = 45.f;
    public float localTurretDestPitch = 45.f;
    private float localTurretPitchInc = 1.f;
    public float localLaunchPower = 31.321f;

    public float wheelRotation = 0.f;
    public float wheelRotationPrev = 0.f;

    private boolean isSettingUp = false;
    public int hitAnimationTicks = 0;

    @Nullable
    private NpcBase assignedRider = null;

    public VehicleAmmoHelper ammoHelper;
    public VehicleUpgradeHelper upgradeHelper;
    public VehicleMoveHelper moveHelper;
    public VehicleFiringHelper firingHelper;
    public VehicleFiringVarsHelper firingVarsHelper;
    public VehicleInventory inventory;
    public Navigator nav;
    public PathWorldAccessEntity worldAccess;
    public IVehicleType vehicleType = VehicleRegistry.CATAPULT_STAND_FIXED;
    public int vehicleMaterialLevel = 0;
    private Owner owner = Owner.EMPTY;
    private boolean dropsSpawned = false;

    public VehicleBase(EntityType<? extends VehicleBase> type, Level level) {
        super(type, level);
        this.upgradeHelper = new VehicleUpgradeHelper(this);
        this.moveHelper = new VehicleMoveHelper(this);
        this.ammoHelper = new VehicleAmmoHelper(this);
        this.firingHelper = new VehicleFiringHelper(this);
        this.firingVarsHelper = new DummyVehicleHelper(this);
        this.inventory = new VehicleInventory(this);
        this.worldAccess = new PathWorldAccessEntity(level, this);
        this.nav = new Navigator(this);
        this.nav.setStuckCheckTicks(100);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VEHICLE_HEALTH, 100f);
        builder.define(FORWARD_INPUT, (byte) 0);
        builder.define(STRAFE_INPUT, (byte) 0);
    }

    @Override
    public ItemStack getPickResult() {
        return this.vehicleType.getStackForLevel(vehicleMaterialLevel);
    }

    public void setHealth(float health) {
        if (health > this.baseHealth) {
            health = this.baseHealth;
        }
        this.entityData.set(VEHICLE_HEALTH, health);
    }

    public boolean canTurretTurn() {
        return !MathUtils.epsilonEquals(baseTurretRotationMax, 0);
    }

    public float getHealth() {
        return this.entityData.get(VEHICLE_HEALTH);
    }

    public void setVehicleType(IVehicleType vehicle, int materialLevel) {
        if (vehicle == null) {
            vehicle = VehicleRegistry.CATAPULT_STAND_FIXED;
        }
        this.vehicleType = vehicle;
        this.vehicleMaterialLevel = materialLevel;
        VehicleFiringVarsHelper help = vehicle.getFiringVarsHelper(this);
        if (help != null) {
            this.firingVarsHelper = help;
        }
        this.refreshDimensions();
        for (IAmmo ammo : vehicleType.getValidAmmoTypes()) {
            this.ammoHelper.addUseableAmmo(ammo);
        }
        for (IVehicleUpgradeType up : this.vehicleType.getValidUpgrades()) {
            this.upgradeHelper.addValidUpgrade(up);
        }
        for (IVehicleArmor armor : this.vehicleType.getValidArmors()) {
            this.upgradeHelper.addValidArmor(armor);
        }
        this.inventory.setInventorySizes(vehicle.getUpgradeBaySize(), vehicle.getAmmoBaySize(), vehicle.getArmorBaySize(), vehicle.getStorageBaySize());
        this.updateBaseStats();
        this.resetCurrentStats();

        if (this.localTurretPitch < currentTurretPitchMin) {
            this.localTurretPitch = currentTurretPitchMin;
        } else if (this.localTurretPitch > currentTurretPitchMax) {
            this.localTurretPitch = currentTurretPitchMax;
        }
        this.localLaunchPower = this.firingHelper.getAdjustedMaxMissileVelocity();
        if (!this.canAimRotate()) {
            this.localTurretRotation = this.getYRot();
        }
        this.nav.setCanGoOnLand(vehicleType.getMovementType() == VehicleMovementType.GROUND);
    }

    private int setupTicks = 0;

    public void setSetupState(boolean state, int ticks) {
        this.isSettingUp = state;
        this.setupTicks = state ? ticks : 0;
    }

    public void setInitialHealth() {
        this.setHealth(this.baseHealth);
    }

    private void updateBaseStats() {
        IVehicleMaterial material = vehicleType.getMaterialType();
        int level = this.vehicleMaterialLevel;
        baseForwardSpeed = vehicleType.getBaseForwardSpeed() * material.getSpeedForwardFactor(level);
        baseStrafeSpeed = vehicleType.getBaseStrafeSpeed() * material.getSpeedStrafeFactor(level);
        basePitchMin = vehicleType.getBasePitchMin();
        basePitchMax = vehicleType.getBasePitchMax();
        baseTurretRotationMax = vehicleType.getBaseTurretRotationAmount();
        baseLaunchSpeedMax = vehicleType.getBaseMissileVelocityMax();
        baseHealth = vehicleType.getBaseHealth() * material.getHPFactor(level);
        baseAccuracy = vehicleType.getBaseAccuracy() * material.getAccuracyFactor(level);
        baseWeight = vehicleType.getBaseWeight() * material.getWeightFactor(level);
        baseExplosionResist = 0.f;
        baseFireResist = 0.f;
        baseGenericResist = 0.f;
        if (getHealth() > baseHealth) {
            this.setHealth(baseHealth);
        }
    }

    private ItemStack getItemForVehicle() {
        ItemStack stack = this.vehicleType.getStackForLevel(vehicleMaterialLevel);
        CompoundTag data = com.skd.warhost.vehicle.item.VehicleItemData.getSpawnData(stack);
        data.putFloat("health", getHealth());
        com.skd.warhost.vehicle.item.VehicleItemData.putSpawnData(stack, data);
        return stack;
    }

    public boolean isAimable() {
        return !this.isSettingUp && vehicleType.isCombatEngine();
    }

    public boolean canAimRotate() {
        return !this.isSettingUp && vehicleType.canAdjustYaw();
    }

    public boolean canAimPitch() {
        return !this.isSettingUp && vehicleType.canAdjustPitch();
    }

    public boolean canAimPower() {
        return !this.isSettingUp && vehicleType.canAdjustPower();
    }

    public boolean isDrivable() {
        return !this.isSettingUp && vehicleType.isDrivable();
    }

    public boolean isMountable() {
        return !this.isSettingUp && vehicleType.isMountable();
    }

    public float getRiderVerticalOffset() {
        return vehicleType.getRiderVerticalOffest();
    }

    public float getEffectiveRange(float verticalOffset) {
        if (vehicleType == VehicleRegistry.BATTERING_RAM) {
            return 1.5f;
        }
        float angle;
        if (currentTurretPitchMin < 45 && currentTurretPitchMax > 45) {
            angle = 45;
        } else if (currentTurretPitchMin < 45 && currentTurretPitchMax < 45) {
            angle = currentTurretPitchMax;
        } else {
            angle = currentTurretPitchMin;
        }
        return getEffectiveRange(verticalOffset, angle, firingHelper.getAdjustedMaxMissileVelocity(), 0,
                ammoHelper.getCurrentAmmoType() != null && ammoHelper.getCurrentAmmoType().isRocket());
    }

    private float getEffectiveRange(float y, float angle, float velocity, int maxIterations, boolean rocket) {
        float motX = Trig.sinDegrees(angle) * velocity * 0.05f;
        float motY = Trig.cosDegrees(angle) * velocity * 0.05f;
        float rocketX = 0;
        float rocketY = 0;
        if (rocket) {
            int rocketBurnTime = (int) (velocity * AmmoHwachaRocket.BURN_TIME_FACTOR);
            float motX0 = (motX / (velocity * 0.05f)) * AmmoHwachaRocket.ACCELERATION_FACTOR;
            float motY0 = (motY / (velocity * 0.05f)) * AmmoHwachaRocket.ACCELERATION_FACTOR;
            motX = motX0;
            motY = motY0;
            while (rocketBurnTime > 0) {
                rocketX += motX;
                rocketY += motY;
                rocketBurnTime--;
                motX += motX0;
                motY += motY0;
            }
            y -= rocketY;
        }
        motX *= 20.f;
        motY *= 20.f;
        float gravity = 9.81f;
        float t = motY / gravity;
        float tQ = Mth.sqrt(((motY * motY) / (gravity * gravity)) - ((2 * y) / gravity));
        float tPlus = t + tQ;
        float tMinus = t - tQ;
        t = Math.max(tPlus, tMinus);
        return (motX * t) + rocketX;
    }

    public Vec3 getMissileOffset() {
        float x1 = this.vehicleType.getTurretPosX();
        float y1 = this.vehicleType.getTurretPosY();
        float z1 = this.vehicleType.getTurretPosZ();
        float angle = 0;
        float len = 0;
        if (x1 != 0 || z1 != 0) {
            angle = Trig.toDegrees((float) Math.atan2(z1, x1));
            len = Mth.sqrt(x1 * x1 + z1 * z1);
            angle += this.getYRot();
            x1 = Trig.cosDegrees(angle) * len;
            z1 = -Trig.sinDegrees(angle) * len;
        }
        float x = this.vehicleType.getMissileHorizontalOffset();
        float y = this.vehicleType.getMissileVerticalOffset();
        float z = this.vehicleType.getMissileForwardsOffset();
        if (x != 0 || z != 0 || y != 0) {
            angle = Trig.toDegrees((float) Math.atan2(z, x));
            len = Mth.sqrt(x * x + z * z + y * y);
            angle += this.localTurretRotation;
            x = Trig.cosDegrees(angle) * Trig.sinDegrees(localTurretPitch + getXRot()) * len;
            z = -Trig.sinDegrees(angle) * Trig.sinDegrees(localTurretPitch + getXRot()) * len;
            y = Trig.cosDegrees(localTurretPitch + getXRot()) * len;
        }
        x += x1;
        z += z1;
        y += y1;
        return new Vec3(x, y, z);
    }

    public void onFiringUpdate() {
        this.firingVarsHelper.onFiringUpdate();
    }

    public void onReloadUpdate() {
        this.firingVarsHelper.onReloadUpdate();
    }

    public void onLaunchingUpdate() {
        this.firingVarsHelper.onLaunchingUpdate();
    }

    public void resetCurrentStats() {
        this.currentForwardSpeedMax = this.baseForwardSpeed;
        this.currentStrafeSpeedMax = this.baseStrafeSpeed;
        this.currentTurretPitchMin = this.basePitchMin;
        this.currentTurretPitchMax = this.basePitchMax;
        this.currentTurretRotationMax = this.baseTurretRotationMax;
        this.currentReloadTicks = this.baseReloadTicks;
        this.currentLaunchSpeedPowerMax = this.baseLaunchSpeedMax;
        this.currentExplosionResist = this.baseExplosionResist;
        this.currentFireResist = this.baseFireResist;
        this.currentGenericResist = this.baseGenericResist;
        this.currentWeight = this.baseWeight;
        this.currentAccuracy = this.baseAccuracy;
    }

    private void dropInventories() {
        if (dropsSpawned || level().isClientSide()) {
            return;
        }
        dropsSpawned = true;
        InventoryTools.dropItemsInWorld(level(), inventory.ammoInventory, getX(), getY(), getZ());
        InventoryTools.dropItemsInWorld(level(), inventory.armorInventory, getX(), getY(), getZ());
        InventoryTools.dropItemsInWorld(level(), inventory.upgradeInventory, getX(), getY(), getZ());
        InventoryTools.dropItemsInWorld(level(), inventory.storageInventory, getX(), getY(), getZ());
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.getHealth() <= 0) {
            dropInventories();
        }
        super.remove(reason);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.onUpdateClient();
        } else {
            this.onUpdateServer();
        }
        this.updateTurretPitch();
        this.updateTurretRotation();
        this.moveHelper.onUpdate();
        this.firingHelper.onTick();
        this.firingVarsHelper.onTick();
        if (this.hitAnimationTicks > 0) {
            this.hitAnimationTicks--;
        }
        if (this.isSettingUp) {
            this.setupTicks--;
            if (this.setupTicks <= 0) {
                this.isSettingUp = false;
            }
        }
        if (this.hurtInvulTicks > 0) {
            this.hurtInvulTicks--;
        }
        if (this.assignedRider != null) {
            if (!assignedRider.isAlive() || assignedRider.getVehicle() != this || !assignedRider.isPassenger()
                    || this.distanceToSqr(assignedRider) > (AWNPCStatics.npcActionRange * AWNPCStatics.npcActionRange)) {
                this.assignedRider = null;
            }
        }
    }

    private void onUpdateClient() {
        if (getControllingPassenger() instanceof NpcBase) {
            // Rider positioning is performed by Entity#positionRider when the passenger ticks.
        }
    }

    private void onUpdateServer() {
        if (this.getControllingPassenger() instanceof Player player) {
            if (player.isShiftKeyDown()) {
                this.handleDismount(player);
            }
        }
    }

    private void handleDismount(LivingEntity rider) {
        int xMin = Mth.floor(this.getX() - this.getBbWidth() / 2);
        int zMin = Mth.floor(this.getZ() - this.getBbWidth() / 2);
        int yMin = Mth.floor(getY()) - 2;

        rider.stopRiding();

        searchLabel:
        for (int y = yMin; y <= yMin + 3; y++) {
            for (int x = xMin; x <= xMin + (int) this.getBbWidth(); x++) {
                for (int z = zMin; z <= zMin + (int) this.getBbWidth(); z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    FluidState fluid = level().getFluidState(pos);
                    if (level().getBlockState(pos).isFaceSturdy(level(), pos, net.minecraft.core.Direction.UP) || !fluid.isEmpty()) {
                        if (level().isEmptyBlock(pos.above()) && level().isEmptyBlock(pos.above(2))) {
                            rider.teleportTo(x + 0.5d, y + 1, z + 0.5d);
                            break searchLabel;
                        }
                    }
                }
            }
        }
    }

    private void updateTurretPitch() {
        float prevPitch = this.localTurretPitch;
        if (!Trig.isAngleBetween(localTurretPitch, currentTurretPitchMin, currentTurretPitchMax)) {
            localTurretPitch = currentTurretPitchMin;
        }
        if (!Trig.isAngleBetween(localTurretDestPitch, currentTurretPitchMin, currentTurretPitchMax)) {
            localTurretDestPitch = currentTurretPitchMin;
        }
        if (!canAimPitch()) {
            localTurretDestPitch = localTurretPitch;
        }
        if (!Trig.anglesEqual(localTurretPitch, localTurretDestPitch)) {
            if (Math.abs(Trig.getAngleDiffSigned(localTurretDestPitch, localTurretPitch)) < localTurretPitchInc) {
                localTurretPitch = localTurretDestPitch;
            } else {
                localTurretPitch += Trig.getAngleDiffSigned(localTurretPitch, localTurretDestPitch) > 0 ? localTurretPitchInc : -localTurretPitchInc;
            }
        }
        this.currentTurretPitchSpeed = prevPitch - this.localTurretPitch;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof NpcFactionSiegeEngineer) {
            currentTurretPitchMin = vehicleType.getBasePitchMin() - 4 * 3;
            currentTurretPitchMax = vehicleType.getBasePitchMax() + 4 * 3;
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof NpcFactionSiegeEngineer) {
            upgradeHelper.updateUpgradeStats();
        }
    }

    private void updateTurretRotation() {
        float prevYaw = this.localTurretRotation;
        this.localTurretRotationHome = Trig.wrapTo360(this.getYRot());
        if (!canAimRotate()) {
            localTurretRotation = Trig.wrapTo360(this.getYRot());
            localTurretDestRot = localTurretRotation;
        }
        if (Math.abs(localTurretDestRot - localTurretRotation) > localTurretRotInc) {
            while (localTurretRotation < 0) {
                localTurretRotation += 360;
                prevYaw += 360;
            }
            while (localTurretRotation >= 360) {
                localTurretRotation -= 360;
                prevYaw -= 360;
            }
            localTurretDestRot = Trig.wrapTo360(localTurretDestRot);
            float curMod = localTurretRotation;
            float destMod = localTurretDestRot;
            float diff = curMod > destMod ? curMod - destMod : destMod - curMod;
            float turnDir = 0;
            if (curMod > destMod) {
                turnDir = diff < 180 ? -1 : 1;
            } else if (curMod < destMod) {
                turnDir = diff < 180 ? 1 : -1;
            }
            localTurretRotation += localTurretRotInc * turnDir;
        } else {
            localTurretRotation = localTurretDestRot;
        }
        if (Math.abs(localTurretDestRot - localTurretRotation) < localTurretRotInc) {
            localTurretRotation = localTurretDestRot;
        }
        this.currentTurretYawSpeed = this.localTurretRotation - prevYaw;
        if (this.currentTurretYawSpeed > 180) {
            this.currentTurretYawSpeed -= 360.f;
        }
        if (this.currentTurretYawSpeed < -180) {
            this.currentTurretYawSpeed += 360.f;
        }
    }

    public void updateTurretAngles(float pitch, float rotation) {
        this.localTurretPitch = pitch;
        this.localTurretRotation = rotation;
        this.localTurretDestPitch = this.localTurretPitch;
        this.localTurretDestRot = this.localTurretRotation;
    }

    public void packVehicle() {
        if (!this.level().isClientSide()) {
            InventoryTools.dropItemInWorld(this.level(), getItemForVehicle(), getX(), getY(), getZ());
            dropInventories();
            this.discard();
        }
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
            if (hurtInvulTicks > 0) {
                return false;
            }
            hurtInvulTicks = 10;
        }
        if (this.level().isClientSide()) {
            hitAnimationTicks = 20;
            return false;
        }
        float adjDmg = upgradeHelper.getScaledDamage(damageSource, amount);
        this.setHealth(getHealth() - adjDmg);
        this.hurtMarked = true;
        if (getHealth() <= 0) {
            dropInventories();
            this.discard();
            return false;
        }
        return true;
    }

    @Override
    public void push(Entity entity) {
        if (entity != getControllingPassenger() && !(entity instanceof NpcBase)) {
            double xDiff = entity.getX() - this.getX();
            double zDiff = entity.getZ() - this.getZ();
            double entityDistance = Math.max(Math.abs(xDiff), Math.abs(zDiff));
            if (entityDistance >= 0.009999999776482582D) {
                entityDistance = Math.sqrt(entityDistance);
                xDiff /= entityDistance;
                zDiff /= entityDistance;
                double normalizeToDistance = 1.0D / entityDistance;
                if (normalizeToDistance > 1.0D) {
                    normalizeToDistance = 1.0D;
                }
                xDiff *= normalizeToDistance;
                zDiff *= normalizeToDistance;
                xDiff *= 0.05000000074505806D;
                zDiff *= 0.05000000074505806D;
                xDiff *= (double) (1.0F - this.entityCollisionReduction);
                zDiff *= (double) (1.0F - this.entityCollisionReduction);
                this.addDeltaMovement(new Vec3(-xDiff, 0.0D, -zDiff));
                entity.addDeltaMovement(new Vec3(xDiff, 0.0D, zDiff));
            }
        }
    }

    private static final float entityCollisionReduction = 0.9f;

    public ResourceLocation getTexture() {
        return vehicleType.getTextureForMaterialLevel(vehicleMaterialLevel);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        double posX = this.getX();
        double posY = this.getY() + this.getRiderVerticalOffset();
        double posZ = this.getZ();
        float yaw = this.vehicleType.moveRiderWithTurret() ? localTurretRotation : this.getYRot();
        posX += Trig.sinDegrees(yaw) * -this.vehicleType.getRiderForwardsOffset();
        posX += Trig.sinDegrees(yaw + 90) * this.vehicleType.getRiderHorizontalOffset();
        posZ += Trig.cosDegrees(yaw) * -this.vehicleType.getRiderForwardsOffset();
        posZ += Trig.cosDegrees(yaw + 90) * this.vehicleType.getRiderHorizontalOffset();
        moveFunction.accept(passenger, posX, posY, posZ);
        if (passenger instanceof NpcBase) {
            passenger.setYRot(180 - localTurretRotation);
            passenger.setYHeadRot(180 - localTurretRotation);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.isSettingUp) {
            if (!player.level().isClientSide()) {
                player.sendSystemMessage(Component.literal("Vehicle is currently being set-up.  It has " + setupTicks + " ticks remaining."));
            }
            return InteractionResult.FAIL;
        }
        if (!this.isMountable()) {
            return InteractionResult.PASS;
        }
        return this.firingVarsHelper.interact(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public String toString() {
        return String.format("%s::%s @ %.2f, %.2f, %.2f  -- y:%.2f p:%.2f -- m: %.2f, %.2f, %.2f",
                this.vehicleType.getDisplayName(), this.getId(), this.getX(), this.getY(), this.getZ(),
                this.getYRot(), this.getXRot(), this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements) {
    }

    public boolean shouldRiderSit() {
        return this.vehicleType.shouldRiderSit();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        IVehicleType type = this.vehicleType;
        float width = type == null ? 2.0f : Math.max(0.5f, type.getWidth());
        float height = type == null ? 2.0f : Math.max(0.5f, type.getHeight());
        return EntityDimensions.scalable(width, height).withEyeHeight(1.6f);
    }

    @Override
    public float maxUpStep() {
        return 1.12f;
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        HolderLookup.Provider provider = buffer instanceof RegistryFriendlyByteBuf registryBuffer ? registryBuffer.registryAccess() : net.minecraft.core.RegistryAccess.EMPTY;
        buffer.writeFloat(this.getHealth());
        buffer.writeVarInt(this.vehicleType.getGlobalVehicleType());
        buffer.writeVarInt(this.vehicleMaterialLevel);
        buffer.writeNbt(upgradeHelper.serializeNBT(provider));
        buffer.writeNbt(ammoHelper.serializeNBT(provider));
        buffer.writeNbt(moveHelper.serializeNBT(provider));
        buffer.writeNbt(firingHelper.serializeNBT(provider));
        buffer.writeNbt(firingVarsHelper.serializeNBT(provider));
        buffer.writeFloat(localLaunchPower);
        buffer.writeFloat(localTurretPitch);
        buffer.writeFloat(localTurretRotation);
        buffer.writeFloat(localTurretDestPitch);
        buffer.writeFloat(localTurretDestRot);
        owner.serializeToBuffer(buffer);
        buffer.writeFloat(localTurretRotationHome);
        buffer.writeBoolean(this.isSettingUp);
        if (this.isSettingUp) {
            buffer.writeInt(this.setupTicks);
        }
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        HolderLookup.Provider provider = buffer instanceof RegistryFriendlyByteBuf registryBuffer ? registryBuffer.registryAccess() : net.minecraft.core.RegistryAccess.EMPTY;
        this.setHealth(buffer.readFloat());
        IVehicleType type = VehicleType.getVehicleType(buffer.readVarInt());
        this.setVehicleType(type, buffer.readVarInt());
        this.upgradeHelper.deserializeNBT(provider, buffer.readNbt());
        this.ammoHelper.deserializeNBT(provider, buffer.readNbt());
        this.moveHelper.deserializeNBT(provider, buffer.readNbt());
        this.firingHelper.deserializeNBT(provider, buffer.readNbt());
        this.firingVarsHelper.deserializeNBT(provider, buffer.readNbt());
        this.localLaunchPower = buffer.readFloat();
        this.localTurretPitch = buffer.readFloat();
        this.localTurretRotation = buffer.readFloat();
        this.localTurretDestPitch = buffer.readFloat();
        this.localTurretDestRot = buffer.readFloat();
        this.firingHelper.clientLaunchSpeed = localLaunchPower;
        this.firingHelper.clientTurretPitch = localTurretPitch;
        this.firingHelper.clientTurretYaw = localTurretRotation;
        this.upgradeHelper.updateUpgradeStats();
        owner = new Owner(buffer);
        this.localTurretRotationHome = buffer.readFloat();
        this.isSettingUp = buffer.readBoolean();
        if (this.isSettingUp) {
            this.setupTicks = buffer.readInt();
        }
        this.refreshDimensions();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        HolderLookup.Provider provider = this.registryAccess();
        IVehicleType vehType = VehicleType.getVehicleType(tag.getInt("vehType"));
        int level = tag.getInt("matLvl");
        this.setVehicleType(vehType, level);
        this.setHealth(tag.getFloat("health"));
        this.localTurretRotationHome = tag.getFloat("turHome");
        this.inventory.readFromNBT(tag, provider);
        this.upgradeHelper.deserializeNBT(provider, tag.getCompound("upgrades"));
        this.ammoHelper.deserializeNBT(provider, tag.getCompound("ammo"));
        this.moveHelper.deserializeNBT(provider, tag.getCompound("move"));
        this.firingHelper.deserializeNBT(provider, tag.getCompound("fire"));
        this.firingVarsHelper.deserializeNBT(provider, tag.getCompound("vars"));
        this.localLaunchPower = tag.getFloat("lc");
        this.localTurretPitch = tag.getFloat("tp");
        this.localTurretDestPitch = tag.getFloat("tpd");
        this.localTurretRotation = tag.getFloat("tr");
        this.localTurretDestRot = tag.getFloat("trd");
        this.upgradeHelper.updateUpgrades();
        this.ammoHelper.updateAmmoCounts();
        owner = Owner.deserializeFromNBT(tag);
        this.isSettingUp = tag.getBoolean("setup");
        if (this.isSettingUp) {
            this.setupTicks = tag.getInt("sTick");
        }
        this.refreshDimensions();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        for (Entity passenger : getPassengers()) {
            passenger.setPos(this.getX(), this.getY(), this.getZ());
        }
        HolderLookup.Provider provider = this.registryAccess();
        tag.putInt("vehType", this.vehicleType.getGlobalVehicleType());
        tag.putInt("matLvl", this.vehicleMaterialLevel);
        tag.putFloat("health", this.getHealth());
        tag.putFloat("turHome", this.localTurretRotationHome);
        this.inventory.writeToNBT(tag, provider);
        tag.put("upgrades", this.upgradeHelper.serializeNBT(provider));
        tag.put("ammo", this.ammoHelper.serializeNBT(provider));
        tag.put("move", this.moveHelper.serializeNBT(provider));
        tag.put("fire", this.firingHelper.serializeNBT(provider));
        tag.put("vars", this.firingVarsHelper.serializeNBT(provider));
        tag.putFloat("lc", localLaunchPower);
        tag.putFloat("tp", localTurretPitch);
        tag.putFloat("tpd", localTurretDestPitch);
        tag.putFloat("tr", localTurretRotation);
        tag.putFloat("trd", localTurretDestRot);
        owner.serializeToNBT(tag);
        tag.putBoolean("setup", this.isSettingUp);
        if (this.isSettingUp) {
            tag.putInt("sTick", this.setupTicks);
        }
    }

    @Override
    public void onMissileImpact(Level level, double x, double y, double z) {
        if (getVehicle() instanceof IMissileHitCallback callback) {
            callback.onMissileImpact(level, x, y, z);
        }
    }

    @Override
    public void onMissileImpactEntity(Level level, Entity entity) {
        if (getVehicle() instanceof IMissileHitCallback callback) {
            callback.onMissileImpactEntity(level, entity);
        }
    }

    @Override
    public void setMoveTo(double x, double y, double z, float moveSpeed) {
        this.moveHelper.setMoveTo(x, y, z);
    }

    @Override
    public boolean isPathableEntityOnLadder() {
        return false;
    }

    @Override
    public Entity getEntity() {
        return this;
    }

    @Override
    public void setPath(List<Node> path) {
        this.nav.forcePath(path);
    }

    public void clearPath() {
        this.nav.clearPath();
    }

    @Override
    public float getDefaultMoveSpeed() {
        return this.currentForwardSpeedMax;
    }

    @Override
    public void onStuckDetected() {
        if (getControllingPassenger() instanceof NpcBase npc) {
            npc.onStuckDetected();
        }
    }

    @Override
    public void setOwner(Player player) {
        owner = new Owner(player);
    }

    @Override
    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    @Override
    public Owner getOwner() {
        return owner;
    }

    @Override
    public boolean isOwner(Player player) {
        return owner.isOwnerOrSameTeamOrFriend(player);
    }

    public boolean isAmmoLoaded() {
        return vehicleType.getValidAmmoTypes().stream().anyMatch(a -> ammoHelper.getCountOf(a) > 0);
    }

    public void setNextAmmo() {
        ammoHelper.setNextAmmo();
    }

    public void setPreviousAmmo() {
        ammoHelper.setPreviousAmmo();
    }

    public void setAssignedRider(@Nullable NpcBase rider) {
        this.assignedRider = rider;
    }

    @Nullable
    public NpcBase getAssignedRider() {
        return assignedRider;
    }

    public boolean isSettingUp() {
        return isSettingUp;
    }

    public int getSetupTicks() {
        return setupTicks;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling();
    }
}
