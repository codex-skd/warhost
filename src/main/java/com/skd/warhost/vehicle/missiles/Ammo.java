package com.skd.warhost.vehicle.missiles;

import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class Ammo implements IAmmo {
    int entityDamage;
    int vehicleDamage;
    private static final float GRAVITY_FACTOR = 9.81f * 0.05f * 0.05f;
    String configName = "none";
    ResourceLocation modelTexture = ResourceLocation.fromNamespaceAndPath("minecraft", "missingno");
    boolean isRocket = false;
    boolean isArrow = false;
    boolean isPersistent = false;
    boolean isFlaming = false;
    boolean isProximityAmmo = false;
    boolean isCraftable = true;
    boolean isEnabled = true;
    float groundProximity = 0.f;
    float entityProximity = 0.f;
    float ammoWeight = 10;
    float renderScale = 1.f;
    int secondaryAmmoCount = 0;

    private final ResourceLocation registryName;

    public Ammo(String regName) {
        registryName = ResourceLocation.fromNamespaceAndPath("warhost", regName);
    }

    @Override
    public ResourceLocation getRegistryName() {
        return registryName;
    }

    @Override
    public void setEntityDamage(int damage) {
        this.entityDamage = Math.max(damage, 0);
    }

    @Override
    public void setVehicleDamage(int damage) {
        this.vehicleDamage = Math.max(damage, 0);
    }

    @Override
    public String getConfigName() {
        return configName;
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }

    @Override
    public void setEnabled(boolean val) {
        this.isEnabled = val;
    }

    @Override
    public ResourceLocation getModelTexture() {
        return modelTexture;
    }

    @Override
    public boolean isRocket() {
        return isRocket;
    }

    @Override
    public boolean isPersistent() {
        return isPersistent;
    }

    @Override
    public boolean updateAsArrow() {
        return isArrow;
    }

    @Override
    public boolean isAvailableAsItem() {
        return this.isCraftable;
    }

    @Override
    public float getAmmoWeight() {
        return ammoWeight;
    }

    @Override
    public boolean isAmmoValidFor(VehicleBase vehicle) {
        return true;
    }

    @Override
    public float getRenderScale() {
        return renderScale;
    }

    @Override
    public float getGravityFactor() {
        return GRAVITY_FACTOR;
    }

    @Override
    public int getEntityDamage() {
        return entityDamage;
    }

    @Override
    public int getVehicleDamage() {
        return vehicleDamage;
    }

    @Override
    public boolean isFlaming() {
        return isFlaming;
    }

    @Override
    public boolean isPenetrating() {
        return false;
    }

    @Override
    public IAmmo getSecondaryAmmoType() {
        return null;
    }

    @Override
    public int getSecondaryAmmoTypeCount() {
        return secondaryAmmoCount;
    }

    @Override
    public boolean hasSecondaryAmmo() {
        return false;
    }

    @Override
    public boolean isProximityAmmo() {
        return isProximityAmmo;
    }

    @Override
    public float entityProximity() {
        return entityProximity;
    }

    @Override
    public float groundProximity() {
        return groundProximity;
    }

    private void breakBlockAndDrop(Level level, BlockPos pos) {
        if (!AWVehicleStatics.generalSettings.shotsDestroysBlocks) {
            return;
        }
        BlockTools.breakBlockAndDrop(level, pos);
    }

    protected void igniteBlock(Level level, int x, int y, int z, int maxSearch) {
        if (!AWVehicleStatics.generalSettings.blockFires) {
            return;
        }
        for (int i = 0; i < maxSearch && y - i >= 1; i++) {
            BlockPos curPos = new BlockPos(x, y - i, z);
            if (!level.isEmptyBlock(curPos) && level.isEmptyBlock(curPos.above())) {
                level.setBlockAndUpdate(curPos.above(), Blocks.FIRE.defaultBlockState());
            }
        }
    }

    public static boolean shouldEffectEntity(Level level, Entity entity, MissileBase missile) {
        if (!AWVehicleStatics.generalSettings.allowFriendlyFire && missile.getShooterLiving() instanceof NpcBase npc) {
            if (entity instanceof NpcBase targetNpc) {
                Owner targetNpcOwner = targetNpc.getOwner();
                return !npc.getOwner().isOwnerOrSameTeamOrFriend(level, targetNpcOwner.getUUID(), targetNpcOwner.getName());
            } else if (entity instanceof Player player) {
                return !npc.getOwner().isOwnerOrSameTeamOrFriend(level, player.getUUID(), player.getName().getString());
            }
        }
        return true;
    }

    protected void setBlockToLava(Level level, int x, int y, int z, int maxSearch) {
        if (!AWVehicleStatics.generalSettings.blockFires) {
            return;
        }
        for (int i = 0; i < maxSearch && y - i >= 1; i++) {
            BlockPos curPos = new BlockPos(x, y - i, z);
            if (!level.isEmptyBlock(curPos)) {
                if (level.isEmptyBlock(curPos.above())) {
                    level.setBlockAndUpdate(curPos.above(), Blocks.LAVA.defaultBlockState());
                }
                break;
            }
        }
    }

    protected void createExplosion(Level level, @Nullable MissileBase missile, float x, float y, float z, float power) {
        boolean destroyBlocks = AWVehicleStatics.generalSettings.shotsDestroysBlocks;
        boolean fires = AWVehicleStatics.generalSettings.blockFires;
        level.explode(missile, x, y, z, power, fires,
                destroyBlocks ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
    }

    protected void spawnGroundBurst(Level level, BlockHitResult hit, float maxVelocity, IAmmo type, int count, float minPitch, Entity shooter) {
        Vec3 dirVec = new Vec3(hit.getDirection().getStepX(), hit.getDirection().getStepY(), hit.getDirection().getStepZ());
        Vec3 hitVec = hit.getLocation().add(dirVec.x * 0.2f, dirVec.y * 0.2f, dirVec.z * 0.2f);
        spawnBurst(level, maxVelocity, type, count, minPitch, shooter, hit.getDirection(), (float) hitVec.x, (float) hitVec.y, (float) hitVec.z);
    }

    private void spawnBurst(Level level, float maxVelocity, IAmmo type, int count, float minPitch, Entity shooter, Direction sideHit, float x, float y, float z) {
        level.explode(null, x, y, z, 0.25f, false, Level.ExplosionInteraction.BLOCK);
        createExplosion(level, null, x, y, z, 1.f);
        float randRange = 90 - minPitch;
        if (type.hasSecondaryAmmo()) {
            count = type.getSecondaryAmmoTypeCount();
            type = type.getSecondaryAmmoType();
        }
        for (int i = 0; i < count; i++) {
            float yaw;
            float pitch;
            float randVelocity;
            float velocity;
            if (sideHit.getAxis().isVertical()) {
                pitch = 90 - (level.random.nextFloat() * randRange);
                yaw = level.random.nextFloat() * 360.f;
                randVelocity = level.random.nextFloat();
                randVelocity = randVelocity < 0.5f ? 0.5f : randVelocity;
                velocity = maxVelocity * randVelocity;
            } else {
                float minYaw = getMinYaw(sideHit);
                float maxYaw = getMaxYaw(sideHit);
                if (minYaw > maxYaw) {
                    float tmp = maxYaw;
                    maxYaw = minYaw;
                    minYaw = tmp;
                }
                float yawRange = maxYaw - minYaw;
                pitch = 90 - (level.random.nextFloat() * randRange);
                yaw = minYaw + (level.random.nextFloat() * yawRange);
                randVelocity = level.random.nextFloat();
                randVelocity = randVelocity < 0.5f ? 0.5f : randVelocity;
                velocity = maxVelocity * randVelocity;
            }
            MissileBase missile = getMissileByType(type, level, x, y, z, yaw, pitch, velocity, shooter);
            level.addFreshEntity(missile);
        }
    }

    private float getMinYaw(Direction side) {
        return switch (side) {
            case NORTH -> 360f - 45f;
            case SOUTH -> 180f - 45f;
            case WEST -> 90f - 45f;
            case EAST -> 270f - 45f;
            default -> 0;
        };
    }

    private float getMaxYaw(Direction side) {
        return switch (side) {
            case NORTH -> 360f + 45f;
            case SOUTH -> 180f + 45f;
            case WEST -> 90f + 45f;
            case EAST -> 270f + 45f;
            default -> 0;
        };
    }

    protected void spawnAirBurst(Level level, float x, float y, float z, float maxVelocity, IAmmo type, int count, Entity shooter) {
        spawnBurst(level, maxVelocity, type, count, -90, shooter, Direction.DOWN, x, y, z);
    }

    protected void breakAroundOnLevel(Level level, BlockPos origin, BlockPos center, float maxHardness) {
        affectBlock(level, origin, center, maxHardness);
        affectBlock(level, origin, center.north(), maxHardness);
        affectBlock(level, origin, center.east(), maxHardness);
        affectBlock(level, origin, center.west(), maxHardness);
        affectBlock(level, origin, center.south(), maxHardness);
        affectBlock(level, origin, center.north().east(), maxHardness);
        affectBlock(level, origin, center.east().south(), maxHardness);
        affectBlock(level, origin, center.south().west(), maxHardness);
        affectBlock(level, origin, center.west().north(), maxHardness);
    }

    private void affectBlock(Level level, BlockPos origin, BlockPos pos, float maxHardness) {
        double distanceAdjustedHardness = maxHardness - Math.sqrt(origin.distSqr(pos)) * 15;
        BlockState state = level.getBlockState(pos);
        if (distanceAdjustedHardness > 0 && distanceAdjustedHardness > state.getDestroySpeed(level, pos)) {
            breakBlockAndDrop(level, pos);
        }
    }

    private MissileBase getMissileByType(IAmmo type, Level level, float x, float y, float z, float yaw, float pitch, float velocity, Entity shooter) {
        MissileBase missile = MissileBase.create(level);
        missile.setShooter(shooter);
        missile.setMissileParams2(type, x, y, z, yaw, pitch, velocity);
        return missile;
    }

    protected void dropBlock(Level level, BlockPos pos) {
        if (level instanceof ServerLevel) {
            breakBlockAndDrop(level, pos);
        }
    }
}
