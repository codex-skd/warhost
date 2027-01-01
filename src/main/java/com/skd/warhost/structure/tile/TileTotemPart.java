package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.block.BlockTotemPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Set;

public class TileTotemPart extends TileMulti implements com.skd.warhost.structure.builder.TemplateDataReceiver {
    private static final String VARIANT_TAG = "variant";
    private BlockTotemPart.Variant variant = BlockTotemPart.Variant.BASE;
    private BlockTotemPart.Variant dropVariant = BlockTotemPart.Variant.BASE;

    public TileTotemPart(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileTotemPart(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.TOTEM_PART_BE.get(), pos, state);
    }

    public void setVariant(BlockTotemPart.Variant variant) {
        this.variant = variant;
        this.dropVariant = variant;
    }

    public BlockTotemPart.Variant getVariant() {
        return variant;
    }

    @Override
    public void setMainBlockPos(BlockPos mainBlockPos) {
        super.setMainBlockPos(mainBlockPos);
        getMainBlockPos().flatMap(mainPos -> getLevel() != null && getLevel().getBlockEntity(mainPos) instanceof TileTotemPart te
                ? java.util.Optional.of(te) : java.util.Optional.<TileTotemPart>empty()).ifPresent(te -> dropVariant = te.getVariant());
    }

    @Override
    protected void readNBT(CompoundTag compound) {
        super.readNBT(compound);
        variant = BlockTotemPart.Variant.fromId(compound.getByte(VARIANT_TAG));
        dropVariant = variant;
    }

    @Override
    protected void writeNBT(CompoundTag compound) {
        super.writeNBT(compound);
        compound.putByte(VARIANT_TAG, (byte) variant.getId());
    }

    @Override
    public Set<BlockPos> getAdditionalPositions(BlockState state) {
        Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
        return getVariant().getAdditionalPartPositions(worldPosition, facing);
    }

    public BlockTotemPart.Variant getDropVariant() {
        return dropVariant;
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        readNBT(teData);
        setChanged();
    }
}
