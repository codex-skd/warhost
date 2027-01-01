package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerEntityBase;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.init.AWStructureMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;

/** Gate owner/repack container (1.12 ContainerGateControl). */
public class ContainerGateControl extends ContainerEntityBase<EntityGate> {
    private static final String OWNER_TAG = "owner";

    public ContainerGateControl(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readInt());
    }

    public ContainerGateControl(int containerId, Inventory inventory, int entityId) {
        super(AWStructureMenus.GATE_CONTROL.get(), inventory, containerId, entityId);
        addPlayerSlots();
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.putString(OWNER_TAG, entity.getOwner().getName());
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("repack")) {
            entity.repackEntity();
        } else if (tag.contains(OWNER_TAG)) {
            String owner = tag.getString(OWNER_TAG);
            entity.setOwner(owner.isEmpty() ? Owner.EMPTY : new Owner(player.level(), owner));
            refreshGui();
        }
    }

    public void repackGate() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("repack", true);
        sendDataToServer(tag);
    }

    public void updateOwner(String newOwner) {
        if (!entity.getOwner().getName().equals(newOwner)) {
            CompoundTag tag = new CompoundTag();
            tag.putString(OWNER_TAG, newOwner);
            sendDataToServer(tag);
        }
    }
}
