package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseInterface;
import com.skd.warhost.automation.tile.warehouse2.WarehouseFilterNbt;
import com.skd.warhost.automation.tile.warehouse2.WarehouseInterfaceFilter;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ContainerWarehouseInterface. */
public class ContainerWarehouseInterface extends ContainerTileBase<TileWarehouseInterface> {
    private static final String FILTER_LIST_TAG = "filterList";

    public List<WarehouseInterfaceFilter> filters = new ArrayList<>();

    public ContainerWarehouseInterface(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWarehouseInterface(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WAREHOUSE_INTERFACE.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        for (int i = 0; i < 9; i++) {
            addSlot(new SlotItemHandler(tileEntity.getInventory(), i,
                    (i % 3) * 18 + 8 + 3 * 18, (i / 3) * 18 + 8 + 80 + 8));
        }
        tileEntity.addViewer(this);
        filters.addAll(tileEntity.getFilters());
        addPlayerSlots(8 + 8 + 3 * 18 + 80 + 8);
    }

    @Override
    public void removed(Player player) {
        tileEntity.removeViewer(this);
        super.removed(player);
    }

    @Override
    public void sendInitData() {
        sendDataToClient(getTagToSend());
    }

    public void sendFiltersToServer() {
        sendDataToServer(getTagToSend());
    }

    private CompoundTag getTagToSend() {
        CompoundTag tag = new CompoundTag();
        tag.put(FILTER_LIST_TAG, WarehouseFilterNbt.writeInterfaceFilters(filters, player.level().registryAccess()));
        return tag;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(FILTER_LIST_TAG)) {
            List<WarehouseInterfaceFilter> deserialized = WarehouseFilterNbt.readInterfaceFilters(tag, FILTER_LIST_TAG,
                    player.level().registryAccess());
            if (player.level().isClientSide()) {
                filters = deserialized;
                refreshGui();
            } else {
                tileEntity.setFilters(deserialized);
            }
        }
    }

    public void onInterfaceFiltersChanged() {
        filters.clear();
        filters.addAll(tileEntity.getFilters());
        sendInitData();
    }
}
