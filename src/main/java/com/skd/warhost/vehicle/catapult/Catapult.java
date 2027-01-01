package com.skd.warhost.vehicle.catapult;

import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.missile.Missile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Catapult extends VehicleBase {
    private boolean loaded = false;

    public Catapult(EntityType<? extends VehicleBase> type, Level level) {
        super(type, level);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    public void load() {
        this.loaded = true;
    }

    public boolean isLoaded() {
        return loaded;
    }

    public void fire(Vec3 direction) {
        if (!loaded) return;
        com.skd.warhost.vehicle.missile.BasicMissile missile = com.skd.warhost.core.Registration.BASIC_MISSILE.get().create(level());
        if (missile != null) {
            missile.moveTo(getX(), getY() + 1.0, getZ(), getYRot(), 0.0f);
            missile.setDeltaMovement(direction.scale(1.5));
            level().addFreshEntity(missile);
        }
        loaded = false;
    }

    @Override
    public void tick() {
        super.tick();
    }
}
