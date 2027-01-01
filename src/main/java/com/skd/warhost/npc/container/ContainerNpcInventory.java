package com.skd.warhost.npc.container;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.inventory.NpcEquipmentHandler;
import com.skd.warhost.npc.skin.NpcSkinSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

/** 1.12 ContainerNpcInventory: equipment, orders and display toggles. */
public class ContainerNpcInventory extends ContainerNpcBase<NpcBase> implements ISkinSettingsContainer {
    public boolean doNotPursue;
    public final boolean isArcher;
    public final int guiHeight;
    private String name;
    public NpcSkinSettings skinSettings;

    public ContainerNpcInventory(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcInventory(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_INVENTORY.get(), inventory, containerId, entityId);
        NpcEquipmentHandler equipment = new NpcEquipmentHandler(entity);
        addSlot(new SlotItemHandler(equipment, 0, 8, 8));
        addSlot(new SlotItemHandler(equipment, 1, 8, 8 + 18));
        addSlot(new SlotItemHandler(equipment, 2, 8, 8 + 18 * 5));
        addSlot(new SlotItemHandler(equipment, 3, 8, 8 + 18 * 4));
        addSlot(new SlotItemHandler(equipment, 4, 8, 8 + 18 * 3));
        addSlot(new SlotItemHandler(equipment, 5, 8, 8 + 18 * 2));
        addSlot(new SlotItemHandler(equipment, 6, 8 + 18 * 2, 8 + 18 * 3));
        addSlot(new SlotItemHandler(equipment, 7, 8 + 18 * 2, 8 + 18 * 2));

        guiHeight = addPlayerSlots(8 + 5 * 18 + 8 + 18) + 8;

        name = entity.getCustomName() == null ? "" : entity.getCustomName().getString();
        doNotPursue = entity.getDoNotPursue();
        skinSettings = entity.getSkinSettings();
        isArcher = "archer".equals(entity.getNpcSubType());
    }

    public void sendChangesToServer() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("donotpursue", doNotPursue);
        sendDataToServer(tag);
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("donotpursue", doNotPursue);
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("customName")) {
            name = tag.getString("customName");
        }
        if (entity != null && entity.isAlive()) {
            if (tag.contains("repack")) {
                entity.repackEntity(player);
            } else if (tag.contains("setHome")) {
                entity.setHomeAreaAtCurrentPosition();
            } else if (tag.contains("clearHome")) {
                entity.clearRestriction();
            } else if (tag.contains("togglefollow")) {
                if (entity.getFollowingEntity() != null
                        && entity.getFollowingEntity().getName().getString().equals(player.getName().getString())) {
                    entity.clearFollowingEntity();
                } else {
                    entity.setFollowingEntity(player);
                }
            }
            if (tag.contains("donotpursue")) {
                doNotPursue = tag.getBoolean("donotpursue");
                entity.setDoNotPursue(doNotPursue);
            }
            if (tag.contains("skinSettings")) {
                skinSettings = NpcSkinSettings.deserializeNBT(tag.getCompound("skinSettings")).minimizeData();
                entity.setSkinSettings(skinSettings);
            }
        }
        refreshGui();
    }

    public void handleNpcNameUpdate(String newName) {
        name = newName;
    }

    @Override
    public void handleNpcSkinUpdate() {
        CompoundTag tag = new CompoundTag();
        tag.put("skinSettings", skinSettings.serializeNBT());
        sendDataToServer(tag);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            entity.setCustomName(name.isEmpty() ? null : net.minecraft.network.chat.Component.literal(name));
            entity.setSkinSettings(skinSettings);
            entity.setDoNotPursue(doNotPursue);
        }
    }

    public void setName() {
        CompoundTag tag = new CompoundTag();
        tag.putString("customName", name);
        sendDataToServer(tag);
    }

    @Override
    public NpcSkinSettings getSkinSettings() {
        return skinSettings;
    }

    @Override
    public void setSkinSettings(NpcSkinSettings skinSettings) {
        this.skinSettings = skinSettings;
    }

    public String getName() {
        return name;
    }
}
