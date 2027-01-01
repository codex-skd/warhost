package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.farm.WorksiteFarm;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.interfaces.IBoundedSite;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** 1.12 ContainerWorksiteBoundsAdjust. */
public class ContainerWorksiteBoundsAdjust extends ContainerTileBase<net.minecraft.world.level.block.entity.BlockEntity> {
    public BlockPos min;
    public BlockPos max;

    public ContainerWorksiteBoundsAdjust(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteBoundsAdjust(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_BOUNDS.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        if (tileEntity instanceof IBoundedSite site) {
            min = site.getWorkBoundsMin();
            max = site.getWorkBoundsMax();
        } else {
            throw new IllegalArgumentException("Couldn't find work site");
        }
    }

    @Override
    public void sendInitData() {
        if (tileEntity instanceof WorksiteFarm farm) {
            CompoundTag tag = new CompoundTag();
            tag.putByteArray("checkedMap", farm.getTargetMap());
            sendDataToGui(tag);
        }
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("guiClosed")) {
            if (tag.contains("min") && tag.contains("max")) {
                BlockPos newMin = BlockPos.of(tag.getLong("min"));
                BlockPos newMax = BlockPos.of(tag.getLong("max"));
                getWorksite().setWorkBoundsMin(newMin);
                getWorksite().setWorkBoundsMax(newMax);
                getWorksite().onBoundsAdjusted();
                getWorksite().onPostBoundsAdjusted();
            }
            if (tag.contains("checkedMap") && tileEntity instanceof WorksiteFarm farm) {
                farm.setTargetBlocks(tag.getByteArray("checkedMap"));
            }
            BlockTools.notifyBlockUpdate(player.level(), getPos());
        }
    }

    public void onClose(boolean boundsAdjusted, boolean targetsAdjusted, byte[] checkedMap) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("guiClosed", true);
        if (boundsAdjusted) {
            tag.putLong("min", min.asLong());
            tag.putLong("max", max.asLong());
        }
        if (targetsAdjusted && tileEntity instanceof WorksiteFarm) {
            tag.putByteArray("checkedMap", checkedMap);
        }
        sendDataToServer(tag);
    }

    public BlockPos getPos() {
        return tileEntity.getBlockPos();
    }

    public int getX() {
        return getPos().getX();
    }

    public int getY() {
        return getPos().getY();
    }

    public int getZ() {
        return getPos().getZ();
    }

    public IBoundedSite getWorksite() {
        return (IBoundedSite) tileEntity;
    }
}
