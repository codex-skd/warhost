package com.skd.warhost.vehicle.helpers;

import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.network.PacketVehicleBase;
import com.skd.warhost.vehicle.network.PacketVehicleMove;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class VehicleMoveHelper implements INBTSerializable<CompoundTag> {
    private static final int VEHICLE_MOVE_UPDATE_FREQUENCY = 3;

    byte forwardInput;
    byte turnInput;
    byte powerInput;
    byte rotationInput;

    double destX;
    double destY;
    double destZ;
    float destYaw;
    float destPitch;

    int moveTicks = 0;
    int rotationTicks = 0;
    int pitchTicks = 0;

    public float forwardMotion = 0.f;
    protected float verticalMotion = 0.f;
    protected float turnMotion = 0.f;
    protected float pitchMotion = 0.f;
    protected float strafeMotion = 0.f;
    public float throttle = 0.f;

    protected float groundDrag = 0.96f;
    protected float groundStop = 0.02f;
    protected float rotationDrag = 0.94f;
    protected float rotationStop = 0.2f;

    protected float rotationSpeed = 0.f;
    protected float pitchSpeed = 0.f;

    protected boolean wasOnGround = true;

    protected final VehicleBase vehicle;

    public VehicleMoveHelper(VehicleBase vehicle) {
        this.vehicle = vehicle;
    }

    public float getRotationSpeed() {
        return this.rotationSpeed;
    }

    public void setForwardInput(byte in) {
        this.forwardInput = in;
    }

    public void setStrafeInput(byte in) {
        this.turnInput = in;
    }

    public void updateMoveData(double posX, double posY, double posZ, boolean air, float motion, float yaw, float pitch) {
        this.pitchTicks = VEHICLE_MOVE_UPDATE_FREQUENCY + 1;
        this.rotationTicks = VEHICLE_MOVE_UPDATE_FREQUENCY + 1;
        this.moveTicks = VEHICLE_MOVE_UPDATE_FREQUENCY + 1;
        this.destPitch = pitch;
        this.destYaw = yaw;
        this.destX = posX;
        this.destY = posY;
        this.destZ = posZ;
        if (air) {
            this.throttle = motion;
        } else {
            this.forwardMotion = motion;
        }
    }

    public void handleInputData(byte forwardInput, byte turnInput, byte powerInput, byte rotationInput) {
        this.forwardInput = forwardInput;
        this.turnInput = turnInput;
        this.powerInput = powerInput;
        this.rotationInput = rotationInput;
    }

    public void onUpdate() {
        if (vehicle.level().isClientSide()) {
            onUpdateClient();
        } else {
            if (this.vehicle.getControllingPassenger() == null) {
                this.clearInputFromDismount();
            }
            onUpdateServer();
            this.vehicle.nav.onMovementUpdate();
        }
    }

    protected void onUpdateClient() {
        vehicle.noPhysics = true;
        vehicle.setDeltaMovement(Vec3.ZERO);
        rotationSpeed = 0;
        pitchSpeed = 0;
        if (this.rotationTicks > 0) {
            rotationSpeed = (this.destYaw - vehicle.getYRot()) / rotationTicks;
            vehicle.setYRot(vehicle.getYRot() + this.rotationSpeed);
            this.rotationTicks--;
        }
        if (this.pitchTicks > 0) {
            pitchSpeed = (this.destPitch - vehicle.getXRot()) / pitchTicks;
            vehicle.setXRot(vehicle.getXRot() + this.pitchSpeed);
            this.pitchTicks--;
        }
        if (moveTicks > 0) {
            vehicle.setDeltaMovement(this.destX - vehicle.getX(), this.destY - vehicle.getY(), this.destZ - vehicle.getZ());
            moveTicks--;
        }
        vehicle.wheelRotationPrev = vehicle.wheelRotation;
        if (vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR1 || vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR2) {
            vehicle.wheelRotation += throttle;
        } else if (vehicle.vehicleType.getMovementType() == VehicleMovementType.WATER || vehicle.vehicleType.getMovementType() == VehicleMovementType.WATER2) {
            vehicle.wheelRotation += forwardMotion * 64;
        } else {
            vehicle.wheelRotation += forwardMotion * 60;
        }
        Vec3 motion = vehicle.getDeltaMovement();
        this.vehicle.move(MoverType.SELF, motion);
    }

    protected void onUpdateServer() {
        VehicleMovementType move = vehicle.vehicleType.getMovementType();
        switch (move) {
            case GROUND -> this.applyGroundMotion();
            case WATER -> this.applyWaterMotion();
            default -> {
            }
        }
        if (move == VehicleMovementType.AIR1 || move == VehicleMovementType.AIR2) {
            vehicle.fallDistance = 0.f;
            if (vehicle.getControllingPassenger() != null) {
                vehicle.getControllingPassenger().fallDistance = 0.f;
            }
        }
        vehicle.setDeltaMovement(Trig.sinDegrees(vehicle.getYRot()) * -forwardMotion, vehicle.getDeltaMovement().y,
                Trig.cosDegrees(vehicle.getYRot()) * -forwardMotion);
        this.vehicle.move(MoverType.SELF, vehicle.getDeltaMovement());
        this.wasOnGround = vehicle.onGround();
        if (vehicle.horizontalCollision) {
            forwardMotion *= 0.65f;
        }
        this.tearUpGrass();
        boolean sendUpdate = (vehicle.getDeltaMovement().x != 0 || vehicle.getDeltaMovement().y != 0 || vehicle.getDeltaMovement().z != 0
                || vehicle.getYRot() != vehicle.yRotO || vehicle.getXRot() != vehicle.xRotO);
        sendUpdate = sendUpdate || vehicle.getControllingPassenger() != null;
        sendUpdate = sendUpdate || this.vehicle.tickCount % 60 == 0;
        if (sendUpdate) {
            boolean air = move == VehicleMovementType.AIR1 || move == VehicleMovementType.AIR2;
            float motion = air ? throttle : forwardMotion;
            PacketVehicleBase pkt = new PacketVehicleMove(vehicle, vehicle.getX(), vehicle.getY(), vehicle.getZ(), air,
                    motion, vehicle.getYRot(), vehicle.getXRot());
            com.skd.warhost.core.network.NetworkHandler.sendToAllTracking(vehicle, pkt);
        }
    }

    protected void applyGroundMotion() {
        this.applyTurnInput(0.05f);
        this.applyForwardInput(0.0125f, true);
        Vec3 motion = vehicle.getDeltaMovement();
        vehicle.setDeltaMovement(motion.x, motion.y - 9.81 * 0.05f * 0.05f, motion.z);
    }

    protected void applyWaterMotion() {
        this.applyTurnInput(0.05f);
        if (this.handleBoatBob(true) < 0) {
            this.forwardMotion *= 0.85f;
            this.strafeMotion *= 0.85f;
        }
        this.applyForwardInput(0.0125f, false);
    }

    protected void applyForwardInput(float inputFactor, boolean slowReverse) {
        if (vehicle.currentForwardSpeedMax <= 0.f) {
            forwardMotion = 0.f;
            return;
        }
        float weightAdjust = 1.f;
        if (vehicle.currentWeight > vehicle.baseWeight) {
            weightAdjust = vehicle.baseWeight / vehicle.currentWeight;
        }
        if (forwardInput != 0) {
            boolean reverse = (forwardInput == -1 && forwardMotion > 0) || (forwardInput == 1 && forwardMotion < 0);
            float maxSpeed = vehicle.currentForwardSpeedMax * weightAdjust;
            float maxReverse = -maxSpeed * (slowReverse ? 0.6f : 1.f);
            float percent = 1 - (forwardMotion >= 0 ? (forwardMotion / maxSpeed) : (forwardMotion / maxReverse));
            percent = Math.min(percent, 0.25f);
            percent = reverse ? 0.25f : percent;
            float changeFactor = percent * forwardInput * inputFactor;
            if (reverse) {
                changeFactor *= 2;
            }
            forwardMotion += changeFactor;
            if (forwardMotion > maxSpeed) {
                forwardMotion = maxSpeed;
            }
            if (forwardMotion < maxReverse) {
                forwardMotion = maxReverse;
            }
        } else {
            forwardMotion *= groundDrag;
        }
        if (Math.abs(forwardMotion) < groundStop && forwardInput == 0) {
            forwardMotion = 0.f;
        }
    }

    protected void applyTurnInput(float inputFactor) {
        float weightAdjust = 1.f;
        if (vehicle.currentWeight > vehicle.baseWeight) {
            weightAdjust = vehicle.baseWeight / vehicle.currentWeight;
        }
        if (turnInput != 0) {
            boolean reverse = (turnInput == -1 && turnMotion > 0) || (turnInput == 1 && turnMotion < 0);
            float maxSpeed = vehicle.currentStrafeSpeedMax * weightAdjust;
            float percent = 1 - (Math.abs(turnMotion) / maxSpeed);
            percent = reverse ? 1.f : percent;
            float changeFactor = percent * (turnInput * 2) * inputFactor;
            if (reverse) {
                changeFactor *= 2;
            }
            turnMotion += changeFactor;
            if (turnMotion > maxSpeed) {
                turnMotion = maxSpeed;
            }
            if (turnMotion < -maxSpeed) {
                turnMotion = -maxSpeed;
            }
        } else {
            turnMotion *= rotationDrag;
        }
        if (Math.abs(turnMotion) < rotationStop && turnInput == 0) {
            turnMotion = 0.f;
        }
        vehicle.setYRot(vehicle.getYRot() - this.turnMotion);
    }

    protected int handleBoatBob(boolean floats) {
        float bitHeight = vehicle.getBbHeight() * 0.2f;
        int submergedBits = 0;
        for (int i = 0; i < 5; i++) {
            AABB bb = new AABB(vehicle.getBoundingBox().minX, vehicle.getBoundingBox().minY + (i * bitHeight), vehicle.getBoundingBox().minZ,
                    vehicle.getBoundingBox().maxX, vehicle.getBoundingBox().minY + ((1 + i) * bitHeight), vehicle.getBoundingBox().maxZ);
            if (isWaterInAABB(bb)) {
                submergedBits++;
            } else {
                break;
            }
        }
        submergedBits -= 2;
        if (!floats && submergedBits > 0) {
            submergedBits = 0;
        }
        Vec3 motion = vehicle.getDeltaMovement();
        if (submergedBits < 0) {
            vehicle.setDeltaMovement(motion.x, motion.y - 9.81f * 0.05f * 0.05f, motion.z);
        } else {
            vehicle.setDeltaMovement(motion.x, (motion.y + (float) submergedBits * 0.02f) * 0.8f, motion.z);
        }
        return submergedBits;
    }

    private boolean isWaterInAABB(AABB bb) {
        BlockPos min = BlockPos.containing(bb.minX, bb.minY, bb.minZ);
        BlockPos max = BlockPos.containing(bb.maxX, bb.maxY, bb.maxZ);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (vehicle.level().getFluidState(pos).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    protected void tearUpGrass() {
        if (vehicle.level().isClientSide() || !vehicle.onGround() || !AWVehicleStatics.generalSettings.vehiclesTearUpGrass) {
            return;
        }
        for (int i = 0; i < 4; ++i) {
            int x = Mth.floor(vehicle.getX() + ((double) (i % 2) - 0.5D) * 0.8D);
            int y = Mth.floor(vehicle.getY());
            int z = Mth.floor(vehicle.getZ() + ((double) (i / 2) - 0.5D) * 0.8D);
            BlockPos breakPos = new BlockPos(x, y, z);
            BlockState state = vehicle.level().getBlockState(breakPos);
            if (isTrampable(state)) {
                com.skd.warhost.core.util.BlockTools.breakBlockAndDrop(vehicle.level(), breakPos);
            }
            BlockPos below = breakPos.below();
            if (vehicle.level().getBlockState(below).getBlock() == Blocks.GRASS_BLOCK) {
                vehicle.level().setBlock(below, Blocks.DIRT.defaultBlockState(), 3);
            }
        }
    }

    private boolean isTrampable(BlockState state) {
        return state.getBlock() instanceof BushBlock
                || state.is(Blocks.SNOW) || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.DANDELION) || state.is(Blocks.POPPY)
                || state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM);
    }

    public void setMoveTo(double x, double y, double z) {
        float yawDiff = Trig.getYawTowardsTarget(vehicle.getX(), vehicle.getZ(), x, z, vehicle.getYRot());
        byte fMot = 0;
        byte sMot = 0;
        if (Math.abs(yawDiff) > 5) {
            sMot = (byte) (yawDiff < 0 ? 1 : -1);
        }
        if (Math.abs(yawDiff) < 10 && Trig.getVelocity(x - vehicle.getX(), y - vehicle.getY(), z - vehicle.getZ()) >= 0.25f) {
            fMot = 1;
        }
        this.forwardInput = fMot;
        this.turnInput = sMot;
    }

    public void stopMotion() {
        this.clearInputFromDismount();
        vehicle.setDeltaMovement(Vec3.ZERO);
        turnMotion = 0;
    }

    public void clearInputFromDismount() {
        this.forwardInput = 0;
        this.turnInput = 0;
        this.powerInput = 0;
        this.rotationInput = 0;
        this.throttle = 0;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putByte("fi", forwardInput);
        tag.putByte("si", turnInput);
        tag.putByte("pi", powerInput);
        tag.putByte("ri", rotationInput);
        tag.putFloat("tr", throttle);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.forwardInput = tag.getByte("fi");
        this.turnInput = tag.getByte("si");
        this.powerInput = tag.getByte("pi");
        this.rotationInput = tag.getByte("ri");
        this.throttle = tag.getFloat("tr");
    }
}
