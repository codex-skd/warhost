package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.item.ItemLootChestPlacer;
import com.skd.warhost.structure.tile.LootSettings;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Loot chest placer settings (1.12 ContainerLootChestPlacer). */
public class ContainerLootChestPlacer extends ContainerBase {
    private static final String LOOT_CONTAINER_NAME_TAG = "lootContainerName";
    private final ItemStack placer;

    public ContainerLootChestPlacer(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        super(AWStructureMenus.LOOT_CHEST_PLACER.get(), inventory.player, containerId);
        placer = EntityTools.getItemFromEitherHand(player, ItemLootChestPlacer.class);
        addPlayerSlots();
    }

    public List<String> getLootTableNames() {
        if (player.getServer() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(player.getServer().registryAccess().registryOrThrow(Registries.LOOT_TABLE).keySet().stream()
                .map(net.minecraft.resources.ResourceLocation::toString).toList());
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(LOOT_CONTAINER_NAME_TAG)) {
            setContainer(tag.getString(LOOT_CONTAINER_NAME_TAG));
            return;
        }
        setLootSettings(LootSettings.deserializeNBT(tag));
    }

    public void setLootSettings(LootSettings lootSettings) {
        if (player.level().isClientSide()) {
            sendDataToServer(lootSettings.serializeNBT());
        }
        ItemLootChestPlacer.setLootSettings(placer, lootSettings);
    }

    public Optional<LootSettings> getLootSettings() {
        return ItemLootChestPlacer.getLootSettings(placer);
    }

    public ItemLootChestPlacer.LootContainerInfo getLootContainerInfo() {
        return ItemLootChestPlacer.getLootContainerInfo(placer);
    }

    public void setContainer(String blockName) {
        if (player.level().isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.putString(LOOT_CONTAINER_NAME_TAG, blockName);
            sendDataToServer(tag);
        }
        ItemLootChestPlacer.setContainerName(placer, blockName);
    }
}
