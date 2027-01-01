package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.block.BlockStoneCoffin;
import com.skd.warhost.structure.init.AWStructureSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TileStoneCoffin extends TileCoffin {
    private static final int TOTAL_OPEN_TIME = 60;
    private BlockStoneCoffin.Variant variant = BlockStoneCoffin.Variant.STONE;

    public TileStoneCoffin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileStoneCoffin(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.STONE_COFFIN_BE.get(), pos, state);
    }

    public void setVariant(BlockStoneCoffin.Variant variant) {
        this.variant = variant;
    }

    @Override
    public BlockStoneCoffin.Variant getVariant() {
        return getValueFromMain(TileStoneCoffin.class, TileStoneCoffin::getVariant, variant, () -> BlockStoneCoffin.Variant.STONE);
    }

    @Override
    public Set<BlockPos> getAdditionalPositions(BlockState state) {
        return Set.of(
                worldPosition.relative(direction.getFacing()),
                worldPosition.relative(direction.getFacing(), 2),
                worldPosition.relative(direction.getFacing(), 3),
                worldPosition.relative(direction.getFacing().getCounterClockWise()),
                worldPosition.relative(direction.getFacing().getCounterClockWise()).relative(direction.getFacing()),
                worldPosition.relative(direction.getFacing().getCounterClockWise()).relative(direction.getFacing(), 2),
                worldPosition.relative(direction.getFacing().getCounterClockWise()).relative(direction.getFacing(), 3));
    }

    private static final Map<BlockCoffin.IVariant, SoundEvent> COFFIN_SOUNDS = new HashMap<>();

    static {
        COFFIN_SOUNDS.put(BlockStoneCoffin.Variant.STONE, AWStructureSounds.STONE_COFFIN_OPENS.get());
        COFFIN_SOUNDS.put(BlockStoneCoffin.Variant.SANDSTONE, AWStructureSounds.SANDSTONE_SARCOPHAGUS_OPENS.get());
        COFFIN_SOUNDS.put(BlockStoneCoffin.Variant.PRISMARINE, AWStructureSounds.PRISMARINE_COFFIN_OPENS.get());
        COFFIN_SOUNDS.put(BlockStoneCoffin.Variant.DEMONIC, AWStructureSounds.DEMONIC_COFFIN_OPENS.get());
    }

    @Override
    protected void playSound() {
        if (getLevel() != null) {
            getLevel().playSound(null, worldPosition, COFFIN_SOUNDS.get(variant), SoundSource.BLOCKS, 1, 1);
        }
    }

    @Override
    protected int getTotalOpenTime() {
        return TOTAL_OPEN_TIME;
    }


    @Override
    protected void readNBT(CompoundTag compound) {
        super.readNBT(compound);
        variant = BlockStoneCoffin.Variant.fromName(compound.getString("variant"));
    }

    @Override
    protected void writeNBT(CompoundTag compound) {
        super.writeNBT(compound);
        compound.putString("variant", variant.getName());
    }
}
