package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/**
 * Invisible, no-gravity rider anchor created when a player uses the lower half of a chair.
 * It removes itself as soon as it has no passenger or its chair block is gone.
 */
public class ChairSeatEntity extends Entity {
    public ChairSeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    /**
     * Creates a seat at {@code pos} and makes {@code rider} ride it. Returns null when the rider is
     * already riding, is sneaking, or the block already has a seat.
     */
    public static ChairSeatEntity sit(Level level, BlockPos pos, Entity rider) {
        if (level.isClientSide() || rider.isPassenger() || rider.isShiftKeyDown()) return null;

        AABB seatArea = new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0).inflate(0.1);
        if (!level.getEntitiesOfClass(ChairSeatEntity.class, seatArea).isEmpty()) return null;

        ChairSeatEntity seat = new ChairSeatEntity(Registration.CHAIR_SEAT.get(), level);
        seat.setPos(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
        if (!level.addFreshEntity(seat) || !rider.startRiding(seat)) {
            seat.discard();
            return null;
        }
        return seat;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (!this.isVehicle()) {
            this.discard();
            return;
        }
        // Cheap periodic validation so a seat never survives its chair block.
        if (this.tickCount % 10 == 0) {
            BlockState state = level().getBlockState(this.blockPosition());
            boolean valid = state.getBlock() instanceof BlockChair
                    && state.getValue(BlockChair.HALF) == DoubleBlockHalf.LOWER;
            if (!valid) this.discard();
        }
    }

    /** The seat must never be persisted; it is recreated on demand by the block. */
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
