package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.entity.IMissileHitCallback;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class MissileBase extends Entity implements IEntityAdditionalSpawnData {
    public IAmmo ammoType = AmmoRegistry.ammoArrow;
    @Nullable
    public Entity launcher = null;
    @Nullable
    public Entity shooterLiving;
    @Nullable
    private IMissileHitCallback shooter = null;
    private int rocketBurnTime = 0;

    private boolean inGround = false;
    private boolean hasImpacted = false;
    private BlockPos persistentBlockPos = BlockPos.ZERO;
    private BlockState persistentBlock = Blocks.AIR.defaultBlockState();

    private float mX;
    private float mY;
    private float mZ;

    public MissileBase(EntityType<? extends MissileBase> type, Level level) {
        super(type, level);
        this.setNoGravity(false);
    }

    public static MissileBase create(Level level) {
        MissileBase missile = AWVehicleEntities.MISSILE.get().create(level);
        if (missile == null) {
            throw new IllegalStateException("Missile entity type is not registered");
        }
        return missile;
    }

    private void setMissileParams(IAmmo type, float x, float y, float z, float mx, float my, float mz) {
        this.ammoType = type;
        this.setPos(x, y, z);
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.setDeltaMovement(mx, my, mz);
        this.mX = mx;
        this.mY = my;
        this.mZ = mz;
        if (this.ammoType.updateAsArrow()) {
            this.onUpdateArrowRotation();
        }
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
        if (this.ammoType.isRocket()) {
            float temp = Mth.sqrt(mx * mx + my * my + mz * mz);
            this.rocketBurnTime = (int) (temp * 20.f * AmmoHwachaRocket.BURN_TIME_FACTOR);
            this.mX = (float) (this.getDeltaMovement().x / temp) * AmmoHwachaRocket.ACCELERATION_FACTOR;
            this.mY = (float) (this.getDeltaMovement().y / temp) * AmmoHwachaRocket.ACCELERATION_FACTOR;
            this.mZ = (float) (this.getDeltaMovement().z / temp) * AmmoHwachaRocket.ACCELERATION_FACTOR;
            this.setDeltaMovement(mX, mY, mZ);
        }
    }

    public void setMissileParams2(IAmmo ammo, float x, float y, float z, float yaw, float angle, float velocity) {
        float vX = -Trig.sinDegrees(yaw) * Trig.cosDegrees(angle) * velocity * 0.05f;
        float vY = Trig.sinDegrees(angle) * velocity * 0.05f;
        float vZ = -Trig.cosDegrees(yaw) * Trig.cosDegrees(angle) * velocity * 0.05f;
        this.setMissileParams(ammo, x, y, z, vX, vY, vZ);
    }

    public void setShooter(@Nullable Entity shooter) {
        this.shooterLiving = shooter;
    }

    public void setLaunchingEntity(@Nullable Entity ent) {
        this.launcher = ent;
    }

    public void setMissileCallback(IMissileHitCallback shooter) {
        this.shooter = shooter;
    }

    @Nullable
    public Entity getShooterLiving() {
        return shooterLiving;
    }

    public void onImpactEntity(Entity ent, float x, float y, float z) {
        if (Ammo.shouldEffectEntity(level(), ent, this)) {
            this.ammoType.onImpactEntity(level(), ent, x, y, z, this);
            if (this.shooter != null) {
                this.shooter.onMissileImpactEntity(level(), ent);
            }
        }
    }

    public void onImpactWorld(BlockHitResult hit) {
        this.ammoType.onImpactWorld(level(), hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ(), this, hit);
        if (this.shooter != null) {
            this.shooter.onMissileImpact(level(), hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void tick() {
        super.tick();
        this.onMovementTick();
        if (!level().isClientSide() && this.tickCount > 6000) {
            this.discard();
        }
    }

    private void checkProximity() {
        if (this.getDeltaMovement().y > 0) {
            return;
        }
        int groundDiff = 0;
        int x = Mth.floor(this.getX());
        int y = Mth.floor(this.getY());
        int z = Mth.floor(this.getZ());
        boolean impacted = false;
        if (ammoType.groundProximity() > 0) {
            while (groundDiff <= ammoType.groundProximity()) {
                groundDiff++;
                if (!level().isEmptyBlock(new BlockPos(x, y - groundDiff, z))) {
                    this.onImpactWorld(new BlockHitResult(new Vec3(x, y, z), Direction.DOWN, new BlockPos(x, y, z), false));
                    impacted = true;
                    break;
                }
            }
        }
        if (!impacted && ammoType.entityProximity() > 0) {
            float entProx = ammoType.entityProximity();
            List<Entity> entities = level().getEntities(this, new AABB(
                    this.getX() - entProx, this.getY() - entProx, this.getZ() - entProx,
                    this.getX() + entProx, this.getY() + entProx, this.getZ() + entProx));
            for (Entity ent : entities) {
                if (ent != null && ent.getClass() != MissileBase.class) {
                    float foundDist = this.distanceTo(ent);
                    if (foundDist < entProx) {
                        this.onImpactEntity(ent, (float) this.getX(), (float) this.getY(), (float) this.getZ());
                        break;
                    }
                }
            }
        }
    }

    private void onMovementTick() {
        if (this.inGround && persistentBlock != level().getBlockState(persistentBlockPos)) {
            this.setDeltaMovement(Vec3.ZERO);
            this.inGround = false;
        }
        if (this.inGround) {
            return;
        }
        Vec3 positionVector = new Vec3(this.getX(), this.getY(), this.getZ());
        Vec3 motion = this.getDeltaMovement();
        Vec3 moveVector = positionVector.add(motion);
        BlockHitResult hitPosition = level().clip(new ClipContext(positionVector, moveVector,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Entity hitEntity = null;
        if (!level().isClientSide()) {
            List<Entity> nearbyEntities = level().getEntities(this,
                    this.getBoundingBox().expandTowards(motion).inflate(1.0D, 1.0D, 1.0D));
            double closestHit = 0.0D;
            for (Entity curEnt : nearbyEntities) {
                if (!curEnt.isPickable()) {
                    continue;
                }
                if (this.launcher != null) {
                    if (curEnt == this.launcher || curEnt == this.launcher.getControllingPassenger()
                            || curEnt == this.shooterLiving || curEnt == this.shooter) {
                        continue;
                    }
                }
                AABB box = curEnt.getBoundingBox().inflate(0.3F);
                Optional<Vec3> intercept = box.clip(positionVector, moveVector);
                if (intercept.isPresent()) {
                    double hitDistance = positionVector.distanceTo(intercept.get());
                    if (hitDistance < closestHit || closestHit == 0.0D) {
                        hitEntity = curEnt;
                        closestHit = hitDistance;
                    }
                }
            }
        }
        if (hitEntity != null) {
            this.onImpactEntity(hitEntity, (float) this.getX(), (float) this.getY(), (float) this.getZ());
            this.hasImpacted = true;
            if (!this.ammoType.isPenetrating() && !level().isClientSide()) {
                this.discard();
                return;
            } else if (this.ammoType.isPenetrating()) {
                this.setDeltaMovement(motion.scale(0.65f));
            }
        } else if (hitPosition != null) {
            this.onImpactWorld(hitPosition);
            this.hasImpacted = true;
            if (!this.ammoType.isPenetrating()) {
                Vec3 hitVec = hitPosition.getLocation();
                Vec3 diff = new Vec3(hitVec.x - this.getX(), hitVec.y - this.getY(), hitVec.z - this.getZ());
                this.setDeltaMovement(diff);
                float len = Mth.sqrt((float) (diff.x * diff.x + diff.y * diff.y + diff.z * diff.z));
                if (len > 0) {
                    this.setPos(this.getX() - diff.x / len * 0.05000000074505806D,
                            this.getY() - diff.y / len * 0.05000000074505806D,
                            this.getZ() - diff.z / len * 0.05000000074505806D);
                }
                this.inGround = true;
                if (!this.ammoType.isPersistent() && !level().isClientSide()) {
                    this.discard();
                    return;
                } else if (this.ammoType.isPersistent()) {
                    persistentBlockPos = hitPosition.getBlockPos();
                    persistentBlock = level().getBlockState(persistentBlockPos);
                }
            } else {
                this.setDeltaMovement(motion.scale(0.65f));
            }
        }

        if (this.ammoType.isProximityAmmo() && this.tickCount > 20) {
            checkProximity();
            if (this.isRemoved()) {
                return;
            }
        }

        motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);

        if (this.ammoType.isRocket() && this.rocketBurnTime > 0) {
            this.rocketBurnTime--;
            this.setDeltaMovement(motion.x + mX, motion.y + mY, motion.z + mZ);
            if (level().isClientSide()) {
                level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                        this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        } else {
            this.setDeltaMovement(motion.x, motion.y - this.ammoType.getGravityFactor(), motion.z);
        }
        if (this.ammoType.updateAsArrow()) {
            this.onUpdateArrowRotation();
        }
    }

    private void onUpdateArrowRotation() {
        Vec3 motion = this.getDeltaMovement();
        double motionSpeed = Mth.sqrt((float) (motion.x * motion.x + motion.z * motion.z));
        this.setYRot(Trig.toDegrees((float) Math.atan2(motion.x, motion.z)) - 90);
        this.setXRot(Trig.toDegrees((float) Math.atan2(motion.y, motionSpeed)) - 90);
        while (this.getXRot() - this.xRotO < -180.0F) {
            this.xRotO -= 360.0F;
        }
        while (this.getXRot() - this.xRotO >= 180.0F) {
            this.xRotO += 360.0F;
        }
        while (this.getYRot() - this.yRotO < -180.0F) {
            this.yRotO -= 360.0F;
        }
        while (this.getYRot() - this.yRotO >= 180.0F) {
            this.yRotO += 360.0F;
        }
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
    }

    public ResourceLocation getTexture() {
        return ammoType.getModelTexture();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.ammoType = AmmoRegistry.getAmmo(ResourceLocation.parse(tag.getString("ammoRegistryName")));
        this.inGround = tag.getBoolean("inGround");
        persistentBlockPos = BlockPos.of(tag.getLong("persistentBlockPos"));
        persistentBlock = NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("persistentBlock"));
        this.tickCount = tag.getInt("ticks");
        this.mX = tag.getFloat("mX");
        this.mY = tag.getFloat("mY");
        this.mZ = tag.getFloat("mZ");
        if (this.ammoType == null) {
            this.ammoType = AmmoRegistry.ammoArrow;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("ammoRegistryName", ammoType.getRegistryName().toString());
        tag.putBoolean("inGround", this.inGround);
        tag.putLong("persistentBlockPos", persistentBlockPos.asLong());
        tag.put("persistentBlock", NbtUtils.writeBlockState(persistentBlock));
        tag.putInt("ticks", this.tickCount);
        tag.putFloat("mX", this.mX);
        tag.putFloat("mY", this.mY);
        tag.putFloat("mZ", this.mZ);
    }

    @Override
    public void writeSpawnData(net.minecraft.network.FriendlyByteBuf data) {
        data.writeResourceLocation(ammoType.getRegistryName());
        data.writeFloat(this.getYRot());
        data.writeFloat(this.getXRot());
        data.writeBoolean(inGround);
        data.writeLong(persistentBlockPos.asLong());
        data.writeVarInt(Block.getId(persistentBlock));
        data.writeInt(rocketBurnTime);
        data.writeBoolean(this.launcher != null);
        if (this.launcher != null) {
            data.writeVarInt(this.launcher.getId());
        }
    }

    @Override
    public void readSpawnData(net.minecraft.network.FriendlyByteBuf data) {
        ammoType = AmmoRegistry.getAmmo(data.readResourceLocation());
        if (ammoType == null) {
            ammoType = AmmoRegistry.ammoArrow;
        }
        this.yRotO = this.getYRot();
        this.setYRot(data.readFloat());
        this.xRotO = this.getXRot();
        this.setXRot(data.readFloat());
        this.inGround = data.readBoolean();
        persistentBlockPos = BlockPos.of(data.readLong());
        persistentBlock = Block.stateById(data.readVarInt());
        this.rocketBurnTime = data.readInt();
        if (data.readBoolean()) {
            this.launcher = level().getEntity(data.readVarInt());
        }
    }
}
