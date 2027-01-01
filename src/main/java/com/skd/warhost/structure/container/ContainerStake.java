package com.skd.warhost.structure.container;

import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.tile.TileStake;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/** Stake display settings container (1.12 ContainerStake). */
public class ContainerStake extends com.skd.warhost.core.container.ContainerBase {
    private final TileStake stake;

    public ContainerStake(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerStake(int containerId, Inventory inventory, BlockPos pos) {
        super(AWStructureMenus.STAKE.get(), inventory.player, containerId);
        if (inventory.player.level().getBlockEntity(pos) instanceof TileStake tile) {
            stake = tile;
        } else {
            throw new IllegalArgumentException("Stake not found");
        }
    }

    public TileStake getStake() {
        return stake;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        stake.readFromNBT(tag);
        if (!player.level().isClientSide()) {
            player.level().getChunkSource().getLightEngine().checkBlock(stake.getBlockPos());
            player.level().sendBlockUpdated(stake.getBlockPos(), stake.getBlockState(), stake.getBlockState(), 3);
        }
        refreshGui();
    }

    public void updateServer() {
        sendDataToServer(stake.writeToNBT(new CompoundTag()));
    }
}
