package com.skd.warhost.npc.container;

import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.skin.NpcSkinSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** 1.12 ContainerNpcCreativeControls: owner, skin, stat overrides and toggles. */
public class ContainerNpcCreativeControls extends ContainerNpcBase<NpcBase> implements ISkinSettingsContainer {
    public String ownerName;
    public boolean wander;
    public boolean hasCustomEquipment;
    public int maxHealth;
    public int attackDamage;
    public int armorValue;
    public NpcSkinSettings skinSettings;

    private boolean hasChanged;

    public ContainerNpcCreativeControls(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readVarInt());
    }

    public ContainerNpcCreativeControls(int containerId, Inventory inventory, int entityId) {
        super(AWNPCMenus.NPC_CREATIVE.get(), inventory, containerId, entityId);
        ownerName = entity.getOwner().getName();
        skinSettings = entity.getSkinSettings();
        wander = entity.getIsAIEnabled();
        maxHealth = entity.getMaxHealthOverride();
        attackDamage = entity.getAttackDamageOverride();
        armorValue = entity.getArmorValueOverride();
        hasCustomEquipment = entity.getCustomEquipmentOverride();
    }

    public void sendChangesToServer() {
        sendDataToServer(serializeContainerData());
    }

    private CompoundTag serializeContainerData() {
        CompoundTag tag = new CompoundTag();
        tag.putString("ownerName", ownerName);
        tag.put("skinSettings", skinSettings.serializeNBT());
        tag.putBoolean("wander", wander);
        tag.putInt("maxHealth", maxHealth);
        tag.putInt("attackDamage", attackDamage);
        tag.putInt("armorValue", armorValue);
        tag.putBoolean("hasCustomEquipment", hasCustomEquipment);
        return tag;
    }

    @Override
    public void sendInitData() {
        sendDataToClient(serializeContainerData());
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        ownerName = tag.getString("ownerName");
        wander = tag.getBoolean("wander");
        hasCustomEquipment = tag.getBoolean("hasCustomEquipment");
        attackDamage = tag.getInt("attackDamage");
        armorValue = tag.getInt("armorValue");
        maxHealth = tag.getInt("maxHealth");
        skinSettings = NpcSkinSettings.deserializeNBT(tag.getCompound("skinSettings"));
        entity.setSkinSettings(skinSettings);
        hasChanged = true;
        refreshGui();
    }

    @Override
    public void removed(Player player) {
        if (hasChanged && !player.level().isClientSide()) {
            hasChanged = false;
            entity.setOwnerName(ownerName);
            entity.setSkinSettings(skinSettings.minimizeData());
            entity.setAttackDamageOverride(attackDamage);
            entity.setArmorValueOverride(armorValue);
            entity.setIsAIEnabled(wander);
            entity.setMaxHealthOverride(maxHealth);
            entity.setCustomEquipmentOverride(hasCustomEquipment);
        }
        super.removed(player);
    }

    @Override
    public void handleNpcSkinUpdate() {
        CompoundTag tag = new CompoundTag();
        tag.put("skinSettings", skinSettings.serializeNBT());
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

    public boolean isFactionNpc() {
        return entity instanceof NpcFaction;
    }
}
