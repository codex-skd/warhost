package com.skd.warhost.npc.container;

import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.npc.entity.NpcBard;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** 1.12 ContainerNpcBard: tune list of a player owned bard. */
public class ContainerNpcBard extends ContainerNpcBase<NpcBard> {
    public final SongPlayData data;

    public ContainerNpcBard(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcBard(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_BARD.get(), inventory, containerId, entityId);
        data = entity.getSongs();
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.put("tuneData", data.writeToNBT(new CompoundTag()));
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("tuneData")) {
            data.readFromNBT(tag.getCompound("tuneData"));
        }
        refreshGui();
    }

    public void sendTuneDataToServer() {
        if (player.level().isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.put("tuneData", data.writeToNBT(new CompoundTag()));
            sendDataToServer(tag);
        }
    }
}
