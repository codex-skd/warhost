package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.item.ItemBlockAdvancedSpawner;
import com.skd.warhost.structure.item.ItemSpawnerPlacer;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.tile.TileAdvancedSpawner;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;
import com.skd.warhost.core.menu.compat.MenuOpener;

/** Advanced spawner settings (1.12 ContainerSpawnerAdvanced family). */
public class ContainerSpawnerAdvanced extends ContainerBase {
    private static final String SPAWNER_DATA_TAG = "spawnerData";
    private static final String SPAWNER_SETTINGS_TAG = "spawnerSettings";

    private final TileAdvancedSpawner tile;
    private final ItemStack itemStack;
    private final boolean inventoryVariant;
    private SpawnerSettings settings;

    public ContainerSpawnerAdvanced(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos(), buffer.readBoolean(), buffer.readBoolean());
    }

    public ContainerSpawnerAdvanced(int containerId, Inventory inventory, BlockPos pos, boolean blockVariant, boolean inventoryVariant) {
        super((inventoryVariant ? AWStructureMenus.SPAWNER_ADVANCED_INVENTORY : AWStructureMenus.SPAWNER_ADVANCED).get(),
                inventory.player, containerId, ContainerLevelAccess.create(inventory.player.level(), pos),
                com.skd.warhost.core.Registration.ADVANCED_SPAWNER.get());
        this.inventoryVariant = inventoryVariant;
        if (blockVariant && inventory.player.level().getBlockEntity(pos) instanceof TileAdvancedSpawner spawner) {
            tile = spawner;
            itemStack = ItemStack.EMPTY;
            settings = spawner.getSettings();
        } else {
            tile = null;
            itemStack = getSpawnerItem();
            settings = readSettings(itemStack);
        }
        if (inventoryVariant && settings != null) {
            for (int slot = 0; slot < settings.getInventory().getSlots(); slot++) {
                addSlot(new SlotItemHandler(settings.getInventory(), slot, 8 + (slot % 3) * 18, 18 + (slot / 3) * 18));
            }
        }
        addPlayerSlots();
    }

    private ItemStack getSpawnerItem() {
        ItemStack stack = EntityTools.getItemFromEitherHand(player, ItemSpawnerPlacer.class, ItemBlockAdvancedSpawner.class);
        return stack;
    }

    private static SpawnerSettings readSettings(ItemStack stack) {
        SpawnerSettings result = new SpawnerSettings();
        if (stack.isEmpty()) {
            return result;
        }
        CompoundTag tag = ItemData.tag(stack);
        if (tag.contains(SPAWNER_DATA_TAG)) {
            result.readFromNBT(tag.getCompound(SPAWNER_DATA_TAG));
        } else if (tag.contains(SPAWNER_SETTINGS_TAG)) {
            result.readFromNBT(tag.getCompound(SPAWNER_SETTINGS_TAG));
        }
        return result;
    }

    private void writeSettings() {
        if (tile != null) {
            tile.setSettings(settings);
        } else if (!itemStack.isEmpty()) {
            CompoundTag tag = ItemData.tag(itemStack);
            CompoundTag settingsTag = settings.writeToNBT(new CompoundTag());
            if (tag.contains(SPAWNER_DATA_TAG)) {
                tag.put(SPAWNER_DATA_TAG, settingsTag);
            } else {
                tag.put(SPAWNER_SETTINGS_TAG, settingsTag);
            }
            ItemData.setTag(itemStack, tag);
        }
    }

    public SpawnerSettings getSettings() {
        return settings;
    }

    public boolean isInventoryVariant() {
        return inventoryVariant;
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.put("spawnerSettings", settings.writeToNBT(new CompoundTag()));
        sendDataToClient(tag);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("spawnerSettings")) {
            settings = new SpawnerSettings();
            settings.readFromNBT(tag.getCompound("spawnerSettings"));
            if (!player.level().isClientSide()) {
                writeSettings();
            }
        }
        refreshGui();
    }

    public void sendSettingsToServer() {
        if (player.level().isClientSide()) {
            CompoundTag tag = new CompoundTag();
            tag.put("spawnerSettings", settings.writeToNBT(new CompoundTag()));
            sendDataToServer(tag);
        }
    }

    public TileAdvancedSpawner getTile() {
        return tile;
    }

    /** Opens the item-held spawner settings screen on the server. */
    public static void openItemMenu(net.minecraft.world.entity.player.Player player, boolean inventoryVariant) {
        if (player.level().isClientSide()) {
            return;
        }
        MenuOpener.open(player, new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                        new ContainerSpawnerAdvanced(id, inventory, BlockPos.ZERO, false, inventoryVariant),
                        net.minecraft.network.chat.Component.translatable(inventoryVariant
                                ? "container.warhost.spawner_inventory" : "container.warhost.spawner")),
                (net.minecraft.network.RegistryFriendlyByteBuf buffer) -> {
                    buffer.writeBlockPos(BlockPos.ZERO);
                    buffer.writeBoolean(false);
                    buffer.writeBoolean(inventoryVariant);
                });
        if (player.containerMenu instanceof ContainerSpawnerAdvanced container) {
            container.sendInitData();
        }
    }
}
