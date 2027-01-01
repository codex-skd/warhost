package com.skd.warhost.structure.container;

import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.item.ItemTownBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Town builder item container (1.12 ContainerTownSelection). */
public class ContainerTownSelection extends com.skd.warhost.core.container.ContainerBase {
    public String townName;
    private int width;
    private int length;

    public ContainerTownSelection(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        super(AWStructureMenus.TOWN_SELECTION.get(), inventory.player, containerId);
        ItemStack townBuilder = EntityTools.getItemFromEitherHand(player, ItemTownBuilder.class);
        if (townBuilder.isEmpty()) {
            return;
        }
        townName = ItemTownBuilder.getTownName(townBuilder);
        width = ItemTownBuilder.getWidth(townBuilder);
        length = ItemTownBuilder.getLength(townBuilder);
        addPlayerSlots();
    }

    public void handleNameSelection(String name) {
        sendDataToServer("townName", net.minecraft.nbt.StringTag.valueOf(name));
    }

    public void handleWidthUpdate(int width) {
        sendDataToServer("width", net.minecraft.nbt.IntTag.valueOf(width));
    }

    public void handleLengthUpdate(int length) {
        sendDataToServer("length", net.minecraft.nbt.IntTag.valueOf(length));
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (player.level().isClientSide()) {
            return;
        }
        ItemStack townBuilder = EntityTools.getItemFromEitherHand(player, ItemTownBuilder.class);
        if (townBuilder.isEmpty()) {
            return;
        }
        if (tag.contains("townName")) {
            ItemTownBuilder.setTownName(townBuilder, tag.getString("townName"));
        }
        if (tag.contains("width")) {
            ItemTownBuilder.setWidth(townBuilder, tag.getInt("width"));
        }
        if (tag.contains("length")) {
            ItemTownBuilder.setLength(townBuilder, tag.getInt("length"));
        }
    }

    public int getWidth() {
        return width;
    }

    public int getLength() {
        return length;
    }
}
