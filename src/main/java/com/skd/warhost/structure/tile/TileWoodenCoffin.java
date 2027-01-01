package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.block.BlockWoodenCoffin;
import com.skd.warhost.structure.init.AWStructureSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Set;

public class TileWoodenCoffin extends TileCoffin {
    private static final int TOTAL_OPEN_TIME = 20;
    private BlockWoodenCoffin.Variant variant = BlockWoodenCoffin.Variant.OAK;
    private boolean upright = false;

    public TileWoodenCoffin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWoodenCoffin(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.WOODEN_COFFIN_BE.get(), pos, state);
    }

    @Override
    protected int getTotalOpenTime() {
        return TOTAL_OPEN_TIME;
    }

    @Override
    public Set<BlockPos> getAdditionalPositions(BlockState state) {
        Direction facing = direction.getFacing();
        return upright ? Set.of(worldPosition.above(), worldPosition.above(2))
                : Set.of(worldPosition.relative(facing), worldPosition.relative(facing, 2));
    }

    public void setVariant(BlockWoodenCoffin.Variant variant) {
        this.variant = variant;
    }

    @Override
    public BlockWoodenCoffin.Variant getVariant() {
        return getValueFromMain(TileWoodenCoffin.class, TileWoodenCoffin::getVariant, variant, () -> BlockWoodenCoffin.Variant.OAK);
    }

    @Override
    public void setPlacementDirection(Level world, BlockPos pos, BlockState state, Direction horizontalFacing, float rotationYaw) {
        setDirection(upright ? BlockCoffin.CoffinDirection.fromYaw(rotationYaw) : BlockCoffin.CoffinDirection.fromFacing(horizontalFacing));
    }


    @Override
    protected void readNBT(CompoundTag compound) {
        super.readNBT(compound);
        upright = compound.getBoolean("upright");
        variant = BlockWoodenCoffin.Variant.fromName(compound.getString("variant"));
    }

    @Override
    protected void writeNBT(CompoundTag compound) {
        super.writeNBT(compound);
        compound.putBoolean("upright", upright);
        compound.putString("variant", variant.getName());
    }

    @Override
    protected void playSound() {
        if (getLevel() != null) {
            getLevel().playSound(null, worldPosition, AWStructureSounds.COFFIN_OPENS.get(), SoundSource.BLOCKS, 1, 1);
        }
    }

    public void setUpright(boolean upright) {
        this.upright = upright;
    }

    public boolean getUpright() {
        return upright;
    }
}
