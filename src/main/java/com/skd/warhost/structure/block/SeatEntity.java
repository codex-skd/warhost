package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Invisible seat anchor used by all ordinary Ancient Warfare seats (1.12 EntitySeat). */
public class SeatEntity extends Entity {
    private BlockPos seatPos = BlockPos.ZERO;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static SeatEntity sit(Level level, BlockPos pos, double offsetY, Entity rider) {
        if (level.isClientSide() || rider.isPassenger() || rider.isShiftKeyDown()) {
            return null;
        }
        AABB seatArea = new AABB(pos).inflate(1.0);
        for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, seatArea)) {
            if (seat.getSeatPos().equals(pos) && seat.isVehicle()) {
                return null;
            }
        }
        SeatEntity seat = new SeatEntity(Registration.STRUCTURE_SEAT.get(), level);
        seat.seatPos = pos;
        seat.setPos(pos.getX() + 0.5, pos.getY() + offsetY, pos.getZ() + 0.5);
        if (!level.addFreshEntity(seat) || !rider.startRiding(seat)) {
            seat.discard();
            return null;
        }
        return seat;
    }

    public BlockPos getSeatPos() {
        return seatPos;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        if (!this.isVehicle() || !(level().getBlockState(seatPos).getBlock() instanceof BlockSeat)) {
            this.discard();
        }
    }

    @Override
    public boolean save(CompoundTag tag) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
