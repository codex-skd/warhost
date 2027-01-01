package com.skd.warhost.core.tile;

import com.skd.warhost.core.owner.IOwnable;
import com.skd.warhost.core.owner.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileOwned extends TileUpdatable implements IOwnable {
    private Owner owner = Owner.EMPTY;

    protected TileOwned(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public final void setOwner(Player player) {
        owner = new Owner(player);
    }

    @Override
    public final void setOwner(Owner owner) {
        this.owner = owner;
    }

    @Override
    public Owner getOwner() {
        return owner;
    }

    @Override
    public final boolean isOwner(Player player) {
        return owner.isOwnerOrSameTeamOrFriend(player);
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        owner.serializeToNBT(tag);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        owner = Owner.deserializeFromNBT(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        owner.serializeToNBT(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = Owner.deserializeFromNBT(tag);
    }
}
