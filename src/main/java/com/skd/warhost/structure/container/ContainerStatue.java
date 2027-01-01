package com.skd.warhost.structure.container;

import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.tile.EntityStatueInfo;
import com.skd.warhost.structure.tile.TileStatue;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/** Statue transform editor container (1.12 ContainerStatue). */
public class ContainerStatue extends com.skd.warhost.core.container.ContainerBase {
    private final TileStatue statue;

    public ContainerStatue(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerStatue(int containerId, Inventory inventory, BlockPos pos) {
        super(AWStructureMenus.STATUE.get(), inventory.player, containerId);
        if (inventory.player.level().getBlockEntity(pos) instanceof TileStatue tile) {
            statue = tile;
        } else {
            throw new IllegalArgumentException("Statue not found");
        }
    }

    public EntityStatueInfo getStatueInfo() {
        return statue.getEntityStatueInfo();
    }

    public TileStatue getStatue() {
        return statue;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        statue.getEntityStatueInfo().deserializeNBT(tag);
        statue.setChanged();
        if (!player.level().isClientSide()) {
            player.level().sendBlockUpdated(statue.getBlockPos(), statue.getBlockState(), statue.getBlockState(), 3);
        }
        refreshGui();
    }

    public void updateServer() {
        sendDataToServer(statue.getEntityStatueInfo().serializeNBT(new CompoundTag()));
    }
}
