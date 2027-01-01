package com.skd.warhost.vehicle.helpers;

import com.mojang.datafixers.util.Pair;
import com.skd.warhost.core.util.MathUtils;
import com.skd.warhost.core.util.Trig;
import com.skd.warhost.npc.entity.vehicle.ITarget;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.missiles.MissileBase;
import com.skd.warhost.vehicle.network.PacketAimUpdate;
import com.skd.warhost.vehicle.network.PacketFireUpdate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.Optional;
import java.util.Random;

public class VehicleFiringHelper implements INBTSerializable<CompoundTag> {
    private static final int TRAJECTORY_ITERATIONS_CLIENT = 20;

    protected static final Random rng = new Random();

    public float clientHitRange = 0.f;
    public float clientHitPosX = 0.f;
    public float clientHitPosY = 0.f;
    public float clientHitPosZ = 0.f;

    public float clientTurretYaw = 0.f;
    public float clientTurretPitch = 0.f;
    public float clientLaunchSpeed = 0.f;

    public Vec3 targetPos = null;

    private boolean isFiring = false;
    private boolean isLaunching = false;
    private boolean isReloading = false;
    private int reloadingTicks = 0;

    private final VehicleBase vehicle;

    public VehicleFiringHelper(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public void spawnMissilesByWeightCount(float ox, float oy, float oz) {
        int count = getMissileLaunchCount();
        for (int i = 0; i < count; i++) {
            spawnMissile(ox, oy, oz);
        }
    }

    public void spawnMissile(float ox, float oy, float oz) {
        if (vehicle.level().isClientSide()) {
            return;
        }
        IAmmo ammo = vehicle.ammoHelper.getCurrentAmmoType();
        if (ammo == null) {
            return;
        }
        if (vehicle.ammoHelper.getCurrentAmmoCount() > 0) {
            vehicle.ammoHelper.decreaseCurrentAmmo();
            Vec3 off = vehicle.getMissileOffset();
            float x = (float) (vehicle.getX() + off.x + ox);
            float y = (float) (vehicle.getY() + off.y + oy);
            float z = (float) (vehicle.getZ() + off.z + oz);

            int count = ammo.hasSecondaryAmmo() ? ammo.getSecondaryAmmoTypeCount() : 1;
            for (int i = 0; i < count; i++) {
                float maxPower = getAdjustedMaxMissileVelocity();
                float power = Math.min(vehicle.localLaunchPower, maxPower);
                float yaw = vehicle.localTurretRotation;
                float pitch = vehicle.localTurretPitch + vehicle.getXRot();
                if (AWVehicleStatics.clientSettings.adjustMissilesForAccuracy) {
                    float accuracy = getAccuracyAdjusted();
                    yaw += (float) rng.nextGaussian() * (1.f - accuracy) * 10.f;
                    if (vehicle.canAimPower() && !ammo.isRocket()) {
                        power += (float) rng.nextGaussian() * (1.f - accuracy) * 2.5f;
                        if (power < 1.f) {
                            power = 1.f;
                        }
                    } else if (vehicle.canAimPitch()) {
                        pitch += (float) rng.nextGaussian() * (1.f - accuracy) * 10.f;
                    } else if (ammo.isRocket()) {
                        power += power / vehicle.currentLaunchSpeedPowerMax;
                        pitch += (rng.nextFloat() * 2.f - 1.f) * (1.f - accuracy) * 50.f;
                    }
                }
                MissileBase missile = getMissile2(x, y, z, yaw, pitch, power);
                if (missile != null) {
                    if (vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR1
                            || vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR2) {
                        missile.setDeltaMovement(missile.getDeltaMovement().add(vehicle.getDeltaMovement()));
                    }
                    vehicle.level().addFreshEntity(missile);
                }
            }
        }
    }

    MissileBase getMissile2(float x, float y, float z, float yaw, float pitch, float velocity) {
        IAmmo ammo = vehicle.ammoHelper.getCurrentAmmoType();
        if (ammo != null) {
            MissileBase missile = MissileBase.create(vehicle.level());
            if (ammo.hasSecondaryAmmo()) {
                ammo = ammo.getSecondaryAmmoType();
            }
            missile.setMissileParams2(ammo, x, y, z, yaw, pitch, velocity);
            missile.setMissileCallback(vehicle);
            missile.setLaunchingEntity(vehicle);
            missile.setShooter(vehicle.getControllingPassenger());
            return missile;
        }
        return null;
    }

    public void onTick() {
        if (this.isReloading) {
            this.vehicle.onReloadUpdate();
            if (this.reloadingTicks <= 0) {
                this.setFinishedReloading();
                this.vehicle.firingVarsHelper.onReloadingFinished();
            }
            this.reloadingTicks--;
        }
        if (this.isFiring) {
            vehicle.onFiringUpdate();
        }
        if (this.isLaunching) {
            vehicle.onLaunchingUpdate();
        }
        if (vehicle.level().isClientSide()) {
            if (!vehicle.canAimPitch()) {
                this.clientTurretPitch = vehicle.localTurretPitch;
            }
            if (!vehicle.canAimPower()) {
                this.clientLaunchSpeed = vehicle.localLaunchPower;
            }
            if (!vehicle.canAimRotate()) {
                this.clientTurretYaw = vehicle.getYRot();
            }
        }
        if (!vehicle.canAimPower()) {
            vehicle.localLaunchPower = vehicle.currentLaunchSpeedPowerMax;
        }
        if (vehicle.canAimRotate()) {
            float diff = vehicle.getYRot() - vehicle.yRotO;
            vehicle.localTurretRotation += diff;
            this.clientTurretYaw += diff;
        }
    }

    public int getMissileLaunchCount() {
        IAmmo ammo = vehicle.ammoHelper.getCurrentAmmoType();
        int missileCount = 1;
        if (ammo != null) {
            missileCount = (int) (vehicle.vehicleType.getMaxMissileWeight() / ammo.getAmmoWeight());
            if (missileCount < 1) {
                missileCount = 1;
            }
        }
        return missileCount;
    }

    public float getAdjustedMaxMissileVelocity() {
        float velocity = vehicle.currentLaunchSpeedPowerMax;
        IAmmo ammo = vehicle.ammoHelper.getCurrentAmmoType();
        if (ammo != null) {
            float missileWeight = ammo.getAmmoWeight();
            float maxWeight = vehicle.vehicleType.getMaxMissileWeight();
            if (missileWeight > maxWeight) {
                float totalWeight = missileWeight + maxWeight;
                float temp = maxWeight / totalWeight;
                temp *= 2;
                velocity *= temp;
            }
        }
        return velocity;
    }

    private float getAccuracyAdjusted() {
        return vehicle.currentAccuracy;
    }

    private void initiateLaunchSequence() {
        if (!this.isFiring && !this.isLaunching && this.reloadingTicks <= 0) {
            this.isFiring = true;
            this.isLaunching = false;
            this.isReloading = false;
            vehicle.vehicleType.playFiringSound(vehicle);
        }
    }

    private void setFinishedReloading() {
        this.isFiring = false;
        this.isReloading = false;
        this.isLaunching = false;
        this.reloadingTicks = 0;
    }

    public void startLaunching() {
        this.isFiring = false;
        this.isLaunching = true;
        this.isReloading = false;
    }

    public void setFinishedLaunching() {
        this.isFiring = false;
        this.isReloading = true;
        this.isLaunching = false;
        this.reloadingTicks = vehicle.currentReloadTicks;
        vehicle.vehicleType.playReloadSound(vehicle);
    }

    public void handleFireUpdate() {
        if (reloadingTicks <= 0 || vehicle.level().isClientSide()) {
            boolean shouldFire = vehicle.ammoHelper.getCurrentAmmoCount() > 0 || vehicle.ammoHelper.doesntUseAmmo();
            if (shouldFire) {
                if (!vehicle.level().isClientSide()) {
                    com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, new PacketFireUpdate(vehicle));
                }
                this.initiateLaunchSequence();
            }
        }
    }

    public void updateAim(Optional<Float> pitch, Optional<Float> yaw, Optional<Float> power) {
        boolean sendReply = false;
        if (pitch.isPresent()) {
            sendReply = true;
            vehicle.localTurretDestPitch = pitch.get();
        }
        if (yaw.isPresent()) {
            sendReply = true;
            vehicle.localTurretDestRot = yaw.get();
        }
        if (power.isPresent()) {
            sendReply = true;
            vehicle.localLaunchPower = power.get();
        }
        if (!vehicle.level().isClientSide() && sendReply) {
            com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, new PacketAimUpdate(vehicle, pitch, yaw, power));
        }
    }

    public void handleFireInput() {
        if (isReadyToFire()) {
            com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketFireUpdate(vehicle));
        }
    }

    public boolean isReadyToFire() {
        return !isFiring && !isLaunching && !isReloading && hasAmmo();
    }

    private boolean hasAmmo() {
        return vehicle.ammoHelper.doesntUseAmmo()
                || (vehicle.ammoHelper.getCurrentAmmoCount() > 0 && vehicle.ammoHelper.getCurrentAmmoType() != null);
    }

    public void handleAimKeyInput(float pitch, float yaw) {
        boolean pitchUpdated = false;
        boolean powerUpdated = false;
        boolean yawUpdated = false;
        if (vehicle.canAimPitch()) {
            float pitchTest = this.clientTurretPitch + pitch;
            if (pitchTest < vehicle.currentTurretPitchMin) {
                pitchTest = vehicle.currentTurretPitchMin;
            } else if (pitchTest > vehicle.currentTurretPitchMax) {
                pitchTest = vehicle.currentTurretPitchMax;
            }
            if (!MathUtils.epsilonEquals(pitchTest, this.clientTurretPitch)) {
                pitchUpdated = true;
                this.clientTurretPitch = pitchTest;
            }
        } else if (vehicle.canAimPower()) {
            float powerTest = clientLaunchSpeed + pitch;
            if (powerTest < 0) {
                powerTest = 0;
            } else if (powerTest > getAdjustedMaxMissileVelocity()) {
                powerTest = getAdjustedMaxMissileVelocity();
            }
            if (!MathUtils.epsilonEquals(clientLaunchSpeed, powerTest)) {
                powerUpdated = true;
                this.clientLaunchSpeed = powerTest;
            }
        }
        if (vehicle.canAimRotate()) {
            yawUpdated = true;
            this.clientTurretYaw += yaw;
        }
        if (powerUpdated || pitchUpdated || yawUpdated) {
            Optional<Float> turretPitch = pitchUpdated ? Optional.of(clientTurretPitch) : Optional.empty();
            Optional<Float> turretYaw = yawUpdated ? Optional.of(clientTurretYaw) : Optional.empty();
            Optional<Float> power = powerUpdated ? Optional.of(clientLaunchSpeed) : Optional.empty();
            com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketAimUpdate(vehicle, turretPitch, turretYaw, power));
        }
    }

    public void handleAimInput(Vec3 target) {
        boolean updated = false;
        boolean updatePitch = false;
        boolean updatePower = false;
        boolean updateYaw = false;
        Vec3 offset = vehicle.getMissileOffset();
        float x = (float) (vehicle.getX() + offset.x);
        float y = (float) (vehicle.getY() + offset.y);
        float z = (float) (vehicle.getZ() + offset.z);
        float tx = (float) (target.x - x);
        float ty = (float) (target.y - y);
        float tz = (float) (target.z - z);
        float range = (float) Math.sqrt(tx * tx + tz * tz);
        if (vehicle.canAimPitch()) {
            Pair<Float, Float> angles = Trig.getLaunchAngleToHit(tx, ty, tz, vehicle.localLaunchPower);
            if (angles.getFirst().isNaN() || angles.getSecond().isNaN()) {
            } else if (Trig.isAngleBetween(angles.getSecond(), vehicle.currentTurretPitchMin, vehicle.currentTurretPitchMax)) {
                if (!MathUtils.epsilonEquals(this.clientTurretPitch, angles.getSecond())) {
                    this.clientTurretPitch = angles.getSecond();
                    updated = true;
                    updatePitch = true;
                }
            } else if (Trig.isAngleBetween(angles.getFirst(), vehicle.currentTurretPitchMin, vehicle.currentTurretPitchMax)) {
                if (!MathUtils.epsilonEquals(clientTurretPitch, angles.getFirst())) {
                    this.clientTurretPitch = angles.getFirst();
                    updated = true;
                    updatePitch = true;
                }
            }
        } else if (vehicle.canAimPower()) {
            float power = Trig.iterativeSpeedFinder(tx, ty, tz, vehicle.localTurretPitch + vehicle.getXRot(),
                    TRAJECTORY_ITERATIONS_CLIENT, (vehicle.ammoHelper.getCurrentAmmoType() != null && vehicle.ammoHelper.getCurrentAmmoType().isRocket()));
            if (!MathUtils.epsilonEquals(clientLaunchSpeed, power) && power < getAdjustedMaxMissileVelocity()) {
                this.clientLaunchSpeed = power;
                updated = true;
                updatePower = true;
            }
        }
        if (vehicle.canAimRotate()) {
            float yaw = getAimYaw(target.x, target.z);
            if (!MathUtils.epsilonEquals(yaw, clientTurretYaw) && (vehicle.currentTurretRotationMax >= 180 || Trig
                    .isAngleBetween(yaw, vehicle.localTurretRotationHome - vehicle.currentTurretRotationMax,
                            vehicle.localTurretRotationHome + vehicle.currentTurretRotationMax))) {
                if (Math.abs(yaw - clientTurretYaw) > 0.25f) {
                    this.clientTurretYaw = yaw;
                    updated = true;
                    updateYaw = true;
                }
            }
        }
        if (updated) {
            this.clientHitRange = range;
            Optional<Float> turretPitch = updatePitch ? Optional.of(clientTurretPitch) : Optional.empty();
            Optional<Float> turretYaw = updateYaw ? Optional.of(clientTurretYaw) : Optional.empty();
            Optional<Float> power = updatePower ? Optional.of(clientLaunchSpeed) : Optional.empty();
            com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketAimUpdate(vehicle, turretPitch, turretYaw, power));
        }
    }

    public boolean isAtTarget() {
        return isAtTarget(0.35f);
    }

    private boolean isAtTarget(float range) {
        float yaw = Trig.wrapTo360(vehicle.localTurretRotation);
        float dest = Trig.wrapTo360(vehicle.localTurretDestRot);
        return MathUtils.epsilonEquals(vehicle.localTurretDestPitch, vehicle.localTurretPitch) && Math.abs(yaw - dest) < range;
    }

    public boolean isNearTarget() {
        return isAtTarget(5f);
    }

    public void handleSoldierTargetInput(double targetX, double targetY, double targetZ) {
        boolean updated = false;
        boolean updatePitch = false;
        boolean updatePower = false;
        boolean updateYaw = false;
        Vec3 offset = vehicle.getMissileOffset();
        float x = (float) (vehicle.getX() + offset.x);
        float y = (float) (vehicle.getY() + offset.y);
        float z = (float) (vehicle.getZ() + offset.z);
        float tx = (float) (targetX - x);
        float ty = (float) (targetY - y);
        float tz = (float) (targetZ - z);
        if (vehicle.canAimPitch()) {
            Pair<Float, Float> angles = Trig.getLaunchAngleToHit(tx, ty, tz, vehicle.localLaunchPower);
            if (angles.getFirst().isNaN() || angles.getSecond().isNaN()) {
            } else if (Trig.isAngleBetween(angles.getSecond(), vehicle.currentTurretPitchMin, vehicle.currentTurretPitchMax)) {
                if (!MathUtils.epsilonEquals(vehicle.localTurretDestPitch, angles.getSecond())) {
                    vehicle.localTurretDestPitch = angles.getSecond();
                    updated = true;
                    updatePitch = true;
                }
            } else if (Trig.isAngleBetween(angles.getFirst(), vehicle.currentTurretPitchMin, vehicle.currentTurretPitchMax)) {
                if (!MathUtils.epsilonEquals(vehicle.localTurretDestPitch, angles.getFirst())) {
                    vehicle.localTurretDestPitch = angles.getFirst();
                    updated = true;
                    updatePitch = true;
                }
            }
        } else if (vehicle.canAimPower()) {
            float power = Trig.iterativeSpeedFinder(tx, ty, tz, vehicle.localTurretPitch + vehicle.getXRot(),
                    TRAJECTORY_ITERATIONS_CLIENT, (vehicle.ammoHelper.getCurrentAmmoType() != null && vehicle.ammoHelper.getCurrentAmmoType().isRocket()));
            if (!MathUtils.epsilonEquals(vehicle.localLaunchPower, power) && power < getAdjustedMaxMissileVelocity()) {
                this.vehicle.localLaunchPower = power;
                updated = true;
                updatePower = true;
            }
        }
        if (vehicle.canAimRotate()) {
            float yaw = getAimYaw(targetX, targetZ);
            if (!MathUtils.epsilonEquals(yaw, vehicle.localTurretDestRot) && (vehicle.currentTurretRotationMax >= 180 || Trig
                    .isAngleBetween(yaw, vehicle.localTurretRotationHome - vehicle.currentTurretRotationMax,
                            vehicle.localTurretRotationHome + vehicle.currentTurretRotationMax))) {
                this.vehicle.localTurretDestRot = yaw;
                updated = true;
                updateYaw = true;
            }
        }
        if (updated && !vehicle.level().isClientSide()) {
            Optional<Float> turretPitch = updatePitch ? Optional.of(vehicle.localTurretDestPitch) : Optional.empty();
            Optional<Float> turretYaw = updateYaw ? Optional.of(vehicle.localTurretDestRot) : Optional.empty();
            Optional<Float> power = updatePower ? Optional.of(vehicle.localLaunchPower) : Optional.empty();
            com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, new PacketAimUpdate(vehicle, turretPitch, turretYaw, power));
        }
    }

    private float getAimYaw(double targetX, double targetZ) {
        Vec3 offset = vehicle.getMissileOffset();
        float vecX = (float) (vehicle.getX() + (vehicle.canTurretTurn() ? offset.x : 0) - targetX);
        float vecZ = (float) (vehicle.getZ() + (vehicle.canTurretTurn() ? offset.z : 0) - targetZ);
        return Trig.wrapTo360(Trig.toDegrees((float) Math.atan2(vecX, vecZ)));
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("rt", reloadingTicks);
        tag.putBoolean("f", this.isFiring);
        tag.putBoolean("r", this.isReloading);
        tag.putBoolean("l", this.isLaunching);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.reloadingTicks = tag.getInt("rt");
        this.isFiring = tag.getBoolean("f");
        this.isReloading = tag.getBoolean("r");
        this.isLaunching = tag.getBoolean("l");
    }

    private static final float NEGLIGIBLE_ANGLE_DIFFERENCE = 0.35f;

    public boolean isAimedAt(ITarget target) {
        return isPitchPointedAt(target) && isYawPointedAt(target) && isPowerSetToPointAt(target);
    }

    private boolean isYawPointedAt(ITarget target) {
        float minYaw = getAimYaw(target.getBoundigBox().minX, target.getBoundigBox().minZ);
        float maxYaw = getAimYaw(target.getBoundigBox().maxX, target.getBoundigBox().maxZ);
        if (minYaw > maxYaw) {
            float temp = minYaw;
            minYaw = maxYaw;
            maxYaw = temp;
        }
        float vehicleRotation = vehicle.canAimRotate() ? vehicle.localTurretRotation : vehicle.getYRot();
        return Trig.isAngleBetween(vehicleRotation, minYaw, maxYaw);
    }

    private boolean isPitchPointedAt(ITarget target) {
        if (!vehicle.canAimPitch()) {
            return true;
        }
        Vec3 offset = vehicle.getMissileOffset();
        float targetX = (float) target.getBoundigBox().minX - (float) (vehicle.getX() + offset.x);
        float targetY = (float) target.getBoundigBox().minY - (float) (vehicle.getY() + offset.y);
        float targetZ = (float) target.getBoundigBox().minZ - (float) (vehicle.getZ() + offset.z);
        Pair<Float, Float> anglesMin = Trig.getLaunchAngleToHit(targetX, targetY, targetZ, vehicle.localLaunchPower);
        if (Math.abs(anglesMin.getSecond() - vehicle.localTurretPitch) < NEGLIGIBLE_ANGLE_DIFFERENCE
                || Math.abs(anglesMin.getFirst() - vehicle.localTurretPitch) < NEGLIGIBLE_ANGLE_DIFFERENCE) {
            return true;
        }
        targetX = (float) target.getBoundigBox().maxX - (float) (vehicle.getX() + offset.x);
        targetY = (float) target.getBoundigBox().maxY - (float) (vehicle.getY() + offset.y);
        targetZ = (float) target.getBoundigBox().maxZ - (float) (vehicle.getZ() + offset.z);
        Pair<Float, Float> anglesMax = Trig.getLaunchAngleToHit(targetX, targetY, targetZ, vehicle.localLaunchPower);
        if (Math.abs(anglesMax.getSecond() - vehicle.localTurretPitch) < NEGLIGIBLE_ANGLE_DIFFERENCE
                || Math.abs(anglesMax.getFirst() - vehicle.localTurretPitch) < NEGLIGIBLE_ANGLE_DIFFERENCE) {
            return true;
        }
        return Trig.isAngleBetween(vehicle.localTurretPitch, anglesMin.getFirst(), anglesMax.getFirst())
                || Trig.isAngleBetween(vehicle.localTurretPitch, anglesMin.getSecond(), anglesMax.getSecond());
    }

    private boolean isPowerSetToPointAt(ITarget target) {
        if (!vehicle.canAimPower()) {
            return true;
        }
        Vec3 offset = vehicle.getMissileOffset();
        float x = (float) (vehicle.getX() + offset.x);
        float y = (float) (vehicle.getY() + offset.y);
        float z = (float) (vehicle.getZ() + offset.z);
        float minDistY;
        float maxDistY;
        if (Math.abs(target.getBoundigBox().minY - y) < Math.abs(target.getBoundigBox().maxY - y)) {
            minDistY = (float) (target.getBoundigBox().minY - y);
            maxDistY = (float) (target.getBoundigBox().maxY - y);
        } else {
            minDistY = (float) (target.getBoundigBox().maxY - y);
            maxDistY = (float) (target.getBoundigBox().minY - y);
        }
        float powerMin = getPowerFor((float) target.getBoundigBox().minX - x, minDistY, (float) target.getBoundigBox().minZ - z);
        float powerMax = getPowerFor((float) target.getBoundigBox().maxX - x, maxDistY, (float) target.getBoundigBox().maxZ - z);
        if (powerMin > powerMax) {
            float temp = powerMin;
            powerMin = powerMax;
            powerMax = temp;
        }
        return vehicle.localLaunchPower >= powerMin && vehicle.localLaunchPower <= powerMax;
    }

    private float getPowerFor(float distX, float distY, float distZ) {
        return Trig.iterativeSpeedFinder(distX, distY, distZ, vehicle.localTurretPitch + vehicle.getXRot(),
                TRAJECTORY_ITERATIONS_CLIENT, (vehicle.ammoHelper.getCurrentAmmoType() != null && vehicle.ammoHelper.getCurrentAmmoType().isRocket()));
    }

    public float getAimYaw(ITarget target) {
        return getAimYaw(target.getX(), target.getZ());
    }
}
