package com.skd.warhost.structure.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Optional;

public class TileStake extends BlockEntity implements com.skd.warhost.structure.builder.TemplateDataReceiver {
    private final EntityStatueInfo entityStatueInfo = new EntityStatueInfo();
    private boolean burns = true;

    public TileStake(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileStake(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.STAKE_BE.get(), pos, state);
    }

    public Optional<Entity> getRenderEntity() {
        return entityStatueInfo.getRenderEntity(getLevel());
    }

    public boolean isEntityOnFire() {
        return entityStatueInfo.isEntityOnFire();
    }

    public boolean burns() {
        return burns;
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        readNBT(compound);
    }

    public void readFromNBT(CompoundTag compound) {
        readNBT(compound);
        setChanged();
    }

    public CompoundTag writeToNBT(CompoundTag compound) {
        return writeNBT(compound);
    }

    private void readNBT(CompoundTag compound) {
        entityStatueInfo.deserializeNBT(compound);
        burns = compound.getBoolean("burns");
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        writeNBT(compound);
    }

    private CompoundTag writeNBT(CompoundTag compound) {
        entityStatueInfo.serializeNBT(compound);
        compound.putBoolean("burns", burns);
        return compound;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        writeNBT(tag);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        readNBT(pkt.getTag());
    }

    public void resetEntityName() {
        entityStatueInfo.resetEntityName();
        setChanged();
    }

    public ResourceLocation getEntityName() {
        return entityStatueInfo.getEntityName();
    }

    public void setEntityName(ResourceLocation entityName) {
        entityStatueInfo.setEntityName(entityName);
        setChanged();
    }

    public void setEntityOnFire(boolean entityOnFire) {
        entityStatueInfo.setEntityOnFire(entityOnFire);
        setChanged();
    }

    public void setBurns(boolean burns) {
        this.burns = burns;
        setChanged();
    }


    @Override
    public void applyTemplateData(CompoundTag teData) {
        readNBT(teData);
        setChanged();
    }
}
