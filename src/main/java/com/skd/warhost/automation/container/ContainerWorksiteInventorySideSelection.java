package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.block.BlockRotationHandler.RelativeSide;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

import java.util.HashMap;
import java.util.Map;

/** 1.12 ContainerWorksiteInventorySideSelection. */
public class ContainerWorksiteInventorySideSelection extends ContainerTileBase<WorksiteBounded> {
    private static final String MACHINE_SIDE_KEY = "machineSide";
    private static final String INVENTORY_SIDE_KEY = "inventorySide";
    private static final String ACCESS_CHANGE_KEY = "accessChange";

    public final Map<RelativeSide, RelativeSide> sideMap = new HashMap<>();

    public ContainerWorksiteInventorySideSelection(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteInventorySideSelection(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_INVENTORY_SIDES.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        sideMap.putAll(tileEntity.getInventorySideMappings());
    }

    @Override
    public void sendInitData() {
        sendAccessMap();
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        handleAccessMapTag(tag);
        if (tag.contains("closeGUI")) {
            tileEntity.onBlockClicked(player, null);
        }
        refreshGui();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        synchAccessMap();
    }

    private void handleAccessMapTag(CompoundTag tag) {
        if (tag.contains("accessMap")) {
            CompoundTag accessTag = tag.getCompound("accessMap");
            int[] rMap = accessTag.getIntArray("rMap");
            int[] iMap = accessTag.getIntArray("iMap");
            for (int i = 0; i < rMap.length && i < iMap.length; i++) {
                RelativeSide rSide = RelativeSide.values()[Math.floorMod(rMap[i], RelativeSide.values().length)];
                RelativeSide iSide = RelativeSide.values()[Math.floorMod(iMap[i], RelativeSide.values().length)];
                sideMap.put(rSide, iSide);
            }
        } else if (tag.contains(ACCESS_CHANGE_KEY)) {
            CompoundTag slotTag = tag.getCompound(ACCESS_CHANGE_KEY);
            RelativeSide machineSide = RelativeSide.values()[Math.floorMod(slotTag.getInt(MACHINE_SIDE_KEY), RelativeSide.values().length)];
            RelativeSide inventorySide = RelativeSide.values()[Math.floorMod(slotTag.getInt(INVENTORY_SIDE_KEY), RelativeSide.values().length)];
            sideMap.put(machineSide, inventorySide);
            if (!player.level().isClientSide()) {
                tileEntity.setInventorySideMappings(machineSide, inventorySide);
            }
        }
    }

    private void sendAccessMap() {
        int size = sideMap.size();
        int[] rMap = new int[size];
        int[] iMap = new int[size];
        int index = 0;
        for (Map.Entry<RelativeSide, RelativeSide> entry : sideMap.entrySet()) {
            rMap[index] = entry.getKey().ordinal();
            iMap[index] = entry.getValue().ordinal();
            index++;
        }
        CompoundTag accessTag = new CompoundTag();
        accessTag.putIntArray("rMap", rMap);
        accessTag.putIntArray("iMap", iMap);
        CompoundTag tag = new CompoundTag();
        tag.put("accessMap", accessTag);
        sendDataToClient(tag);
    }

    private void synchAccessMap() {
        for (Map.Entry<RelativeSide, RelativeSide> entry : tileEntity.getInventorySideMappings().entrySet()) {
            RelativeSide current = sideMap.get(entry.getKey());
            if (current != entry.getValue()) {
                sideMap.put(entry.getKey(), entry.getValue());
                CompoundTag slotTag = new CompoundTag();
                slotTag.putInt(MACHINE_SIDE_KEY, entry.getKey().ordinal());
                slotTag.putInt(INVENTORY_SIDE_KEY, entry.getValue().ordinal());
                CompoundTag tag = new CompoundTag();
                tag.put(ACCESS_CHANGE_KEY, slotTag);
                sendDataToClient(tag);
            }
        }
    }

    public void sendSlotChange(RelativeSide base, RelativeSide access) {
        CompoundTag slotTag = new CompoundTag();
        slotTag.putInt(MACHINE_SIDE_KEY, base.ordinal());
        slotTag.putInt(INVENTORY_SIDE_KEY, access.ordinal());
        CompoundTag tag = new CompoundTag();
        tag.put(ACCESS_CHANGE_KEY, slotTag);
        sendDataToServer(tag);
    }

    public void close() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("closeGUI", true);
        sendDataToServer(tag);
    }
}
