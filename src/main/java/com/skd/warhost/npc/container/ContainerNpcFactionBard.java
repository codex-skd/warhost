package com.skd.warhost.npc.container;

import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.npc.entity.faction.NpcFactionBard;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** 1.12 ContainerNpcFactionBard: tune list of a faction bard. */
public class ContainerNpcFactionBard extends ContainerNpcBase<NpcFactionBard> {
    public final SongPlayData data;

    public ContainerNpcFactionBard(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcFactionBard(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_FACTION_BARD.get(), inventory, containerId, entityId);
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

    public void sendTuneDataToServer(Player player) {
        if (player.level().isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.put("tuneData", data.writeToNBT(new CompoundTag()));
            sendDataToServer(tag);
        }
    }
}
