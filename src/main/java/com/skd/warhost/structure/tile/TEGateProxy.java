package com.skd.warhost.structure.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Optional;
import java.util.UUID;

/**
 * Gate proxy block entity. EntityGate itself belongs to the (not yet ported) entity/gates package,
 * so the owner UUID is stored and resolved when the entity is present.
 */
public class TEGateProxy extends BlockEntity {
    private static final String RENDER_TAG = "render";
    private UUID entityID = null;
    private int clientEntityID = 0;
    private boolean render = false;

    public TEGateProxy(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TEGateProxy(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.GATE_PROXY_BE.get(), pos, state);
    }

    public void setOwner(UUID ownerId) {
        entityID = ownerId;
        setChanged();
    }

    public UUID getEntityID() {
        return entityID;
    }

    private java.util.Optional<com.skd.warhost.structure.entity.EntityGate> getGate() {
        if (getLevel() == null || entityID == null) {
            return java.util.Optional.empty();
        }
        for (com.skd.warhost.structure.entity.EntityGate gate : getLevel().getEntitiesOfClass(
                com.skd.warhost.structure.entity.EntityGate.class, new AABB(worldPosition).inflate(16))) {
            if (gate.getUUID().equals(entityID)) {
                return java.util.Optional.of(gate);
            }
        }
        return java.util.Optional.empty();
    }

    public boolean isGateClosed() {
        return getGate().map(com.skd.warhost.structure.entity.EntityGate::isClosed).orElse(false);
    }

    public boolean isOpen() {
        return getGate().map(gate -> !gate.isClosed()).orElse(true);
    }

    public java.util.Optional<com.skd.warhost.structure.entity.EntityGate> getOwner() {
        return getGate();
    }

    public void setRender() {
        render = true;
        setChanged();
    }

    public boolean doesRender() {
        return render;
    }


    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.hasUUID("entityID")) {
            entityID = tag.getUUID("entityID");
        }
        render = tag.getBoolean(RENDER_TAG);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (entityID != null) {
            tag.putUUID("entityID", entityID);
        }
        tag.putBoolean(RENDER_TAG, render);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean(RENDER_TAG, render);
        tag.putInt("owner", clientEntityID);
        if (entityID != null) {
            tag.putUUID("entityID", entityID);
        }
        return tag;
    }
}
