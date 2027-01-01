package com.skd.warhost.structure.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileStatue extends BlockEntity implements IDirectional, com.skd.warhost.structure.builder.TemplateDataReceiver {
    private final EntityStatueInfo entityStatueInfo = new EntityStatueInfo();
    private Direction facing = Direction.NORTH;

    public TileStatue(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        entityStatueInfo.setRenderType(EntityStatueInfo.RenderType.MODEL);
    }

    public TileStatue(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.STATUE_BE.get(), pos, state);
    }

    public EntityStatueInfo getEntityStatueInfo() {
        return entityStatueInfo;
    }


    @Override
    public Direction getFacing() {
        return facing;
    }

    @Override
    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        facing = Direction.from3DDataValue(compound.getByte("facing"));
        entityStatueInfo.deserializeNBT(compound.getCompound("entityStatueInfo"));
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.putByte("facing", (byte) facing.get3DDataValue());
        compound.put("entityStatueInfo", entityStatueInfo.serializeNBT(new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putByte("facing", (byte) facing.get3DDataValue());
        tag.put("entityStatueInfo", entityStatueInfo.serializeNBT(new CompoundTag()));
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        if (teData.contains("entityStatueInfo")) {
            entityStatueInfo.deserializeNBT(teData.getCompound("entityStatueInfo"));
        }
        setChanged();
    }
}
