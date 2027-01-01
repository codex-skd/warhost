package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockViewer;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStockViewer.WarehouseStockFilter;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ContainerWarehouseStockViewer. */
public class ContainerWarehouseStockViewer extends ContainerTileBase<TileWarehouseStockViewer> {
    private static final String FILTER_LIST_TAG = "filterList";

    public final List<WarehouseStockFilter> filters = new ArrayList<>();

    public ContainerWarehouseStockViewer(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWarehouseStockViewer(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WAREHOUSE_STOCK_VIEWER.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        filters.addAll(tileEntity.getFilters());
        tileEntity.addViewer(this);
        addPlayerSlots(88);
    }

    public void onFiltersChanged() {
        refreshGui();
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(FILTER_LIST_TAG)) {
            tileEntity.setFilters(WarehouseStockFilter.readList(tag, FILTER_LIST_TAG, player.level().registryAccess()));
        }
        super.handlePacketData(tag);
    }

    public void sendFiltersToServer() {
        CompoundTag tag = new CompoundTag();
        tag.put(FILTER_LIST_TAG, WarehouseStockFilter.writeList(filters, player.level().registryAccess()));
        sendDataToServer(tag);
    }

    @Override
    public void removed(Player player) {
        tileEntity.removeViewer(this);
        super.removed(player);
    }
}
