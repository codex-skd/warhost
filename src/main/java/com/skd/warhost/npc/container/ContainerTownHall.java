package com.skd.warhost.npc.container;

import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.tile.TileTownHall;
import com.skd.warhost.npc.tile.TileTownHall.NpcDeathEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ContainerTownHall: town inventory, range, name and death notices. */
public class ContainerTownHall extends ContainerTileBase<TileTownHall> {
    private final List<NpcDeathEntry> deathList = new ArrayList<>();

    public ContainerTownHall(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerTownHall(int containerId, Inventory inventory, BlockPos pos) {
        super(AWNPCMenus.TOWN_HALL.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos), AWNPCBlocks.TOWN_HALL.get());
        for (int i = 0; i < tileEntity.getInventory().getSlots(); i++) {
            int xPos = (i % 9) * 18 + 8;
            int yPos = (i / 9) * 18 + 8 + 16;
            addSlot(new SlotItemHandler(tileEntity.getInventory(), i, xPos, yPos));
        }
        addPlayerSlots(8 + 3 * 18 + 8 + 16);
        if (!player.level().isClientSide()) {
            deathList.addAll(tileEntity.getDeathList());
            tileEntity.addViewer(this);
        }
    }

    @Override
    public void sendInitData() {
        sendTownHallDataToClient(false);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("deathList")) {
            deathList.clear();
            ListTag list = tag.getList("deathList", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                deathList.add(new NpcDeathEntry(list.getCompound(i)));
            }
            refreshGui();
        } else if (tag.contains("clear")) {
            tileEntity.clearDeathNotices();
        }
        if (tag.contains("range")) {
            tileEntity.setRange(tag.getInt("range"));
            refreshGui();
        }
        if (tag.contains("name")) {
            tileEntity.setName(tag.getString("name"));
            refreshGui();
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        tileEntity.removeViewer(this);
    }

    public void onTownHallDeathListUpdated() {
        deathList.clear();
        deathList.addAll(tileEntity.getDeathList());
        sendTownHallDataToClient(true);
    }

    public void setRange(int value) {
        tileEntity.setRange(value);
        CompoundTag tag = new CompoundTag();
        tag.putInt("range", value);
        sendDataToServer(tag);
    }

    public void setName(String name) {
        tileEntity.setName(name);
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        sendDataToServer(tag);
    }

    public void teleportPlayer(String playerName) {
        CompoundTag tag = new CompoundTag();
        tag.putString("playerName", playerName);
        sendDataToServer(tag);
    }

    public void clearList() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("clear", true);
        sendDataToServer(tag);
    }

    private void sendTownHallDataToClient(boolean onlyDeathList) {
        ListTag list = new ListTag();
        for (NpcDeathEntry entry : deathList) {
            list.add(entry.writeToNBT(new CompoundTag()));
        }
        CompoundTag tag = new CompoundTag();
        tag.put("deathList", list);
        if (!onlyDeathList) {
            tag.putInt("range", tileEntity.getRange());
            tag.putString("name", tileEntity.name);
        }
        sendDataToClient(tag);
    }

    public List<NpcDeathEntry> getDeathList() {
        return deathList;
    }
}
