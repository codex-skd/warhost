package com.skd.warhost.automation.worksite;

import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.core.block.BlockRotationHandler;
import com.skd.warhost.core.block.BlockRotationHandler.RelativeSide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** 1.12 TileWorksiteBounded: work bounds plus shared storage. */
public abstract class WorksiteBounded extends WorksiteBase implements com.skd.warhost.core.interfaces.IBoundedSite {
    private static final String BB_MIN_TAG = "bbMin";
    private static final String BB_MAX_TAG = "bbMax";

    protected BlockPos bbMin = BlockPos.ZERO;
    protected BlockPos bbMax = BlockPos.ZERO;

    public final ItemStackHandler mainInventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final ItemStackHandler plantableInventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final ItemStackHandler miscInventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final Map<RelativeSide, RelativeSide> inventorySideMappings = new EnumMap<>(RelativeSide.class);

    protected WorksiteBounded(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (RelativeSide side : BlockRotationHandler.RotationType.FOUR_WAY.getValidSides()) {
            inventorySideMappings.put(side, RelativeSide.NONE);
        }
    }

    public Map<RelativeSide, RelativeSide> getInventorySideMappings() {
        return inventorySideMappings;
    }

    public void setInventorySideMappings(RelativeSide machineSide, RelativeSide inventorySide) {
        inventorySideMappings.put(machineSide, inventorySide);
        setChanged();
    }

    public Map<RelativeSide, IItemHandler> getSideInventories() {
        Map<RelativeSide, IItemHandler> sides = new EnumMap<>(RelativeSide.class);
        sides.put(RelativeSide.TOP, mainInventory);
        sides.put(RelativeSide.BOTTOM, mainInventory);
        sides.put(RelativeSide.FRONT, mainInventory);
        sides.put(RelativeSide.REAR, mainInventory);
        sides.put(RelativeSide.LEFT, mainInventory);
        sides.put(RelativeSide.RIGHT, mainInventory);
        return sides;
    }

    @Override
    public Set<WorksiteUpgrade> getValidUpgrades() {
        return EnumSet.of(WorksiteUpgrade.ENCHANTED_TOOLS_1, WorksiteUpgrade.ENCHANTED_TOOLS_2,
                WorksiteUpgrade.SIZE_MEDIUM, WorksiteUpgrade.SIZE_LARGE, WorksiteUpgrade.TOOL_QUALITY_1,
                WorksiteUpgrade.TOOL_QUALITY_2, WorksiteUpgrade.TOOL_QUALITY_3, WorksiteUpgrade.BASIC_CHUNK_LOADER);
    }

    public boolean hasWorkBounds() {
        return !bbMin.equals(BlockPos.ZERO) && !bbMax.equals(BlockPos.ZERO);
    }

    public BlockPos getWorkBoundsMin() {
        return bbMin;
    }

    public BlockPos getWorkBoundsMax() {
        return bbMax;
    }

    public void setBounds(BlockPos min, BlockPos max) {
        setWorkBoundsMin(BlockTools.getMin(min, max));
        setWorkBoundsMax(BlockTools.getMax(min, max));
        onBoundsSet();
    }

    public void setWorkBoundsMin(BlockPos min) {
        bbMin = min;
        setChanged();
    }

    public void setWorkBoundsMax(BlockPos max) {
        bbMax = max;
        setChanged();
    }

    protected void onBoundsSet() {
        if (level != null && !level.isClientSide()) {
            ensureDefaultBounds();
        }
    }

    protected void ensureDefaultBounds() {
        if (!hasWorkBounds()) {
            bbMin = worldPosition.offset(-2, 0, -2);
            bbMax = worldPosition.offset(2, 0, 2);
            setChanged();
        }
    }

    public int getBoundsMaxWidth() {
        if (getUpgrades().contains(WorksiteUpgrade.SIZE_LARGE)) {
            return 16;
        }
        if (getUpgrades().contains(WorksiteUpgrade.SIZE_MEDIUM)) {
            return 9;
        }
        return 5;
    }

    public int getBoundsMaxHeight() {
        return 1;
    }

    protected boolean isInBounds(BlockPos pos) {
        return pos.getX() >= bbMin.getX() && pos.getX() <= bbMax.getX()
                && pos.getY() >= bbMin.getY() && pos.getY() <= bbMax.getY()
                && pos.getZ() >= bbMin.getZ() && pos.getZ() <= bbMax.getZ();
    }

    protected java.util.List<BlockPos> getBlocksInBounds() {
        java.util.List<BlockPos> blocks = new java.util.ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(bbMin, bbMax)) {
            blocks.add(pos.immutable());
        }
        return blocks;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        super.onBlockBroken(state);
        if (level != null) {
            com.skd.warhost.core.util.InventoryTools.dropItemsInWorld(level, mainInventory, worldPosition);
            com.skd.warhost.core.util.InventoryTools.dropItemsInWorld(level, plantableInventory, worldPosition);
            com.skd.warhost.core.util.InventoryTools.dropItemsInWorld(level, miscInventory, worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (hasWorkBounds()) {
            tag.putLong(BB_MIN_TAG, bbMin.asLong());
            tag.putLong(BB_MAX_TAG, bbMax.asLong());
        }
        tag.put("inventory", mainInventory.serializeNBT(registries));
        tag.put("plantableInventory", plantableInventory.serializeNBT(registries));
        tag.put("miscInventory", miscInventory.serializeNBT(registries));
        int[] sideIds = new int[inventorySideMappings.size() * 2];
        int index = 0;
        for (Map.Entry<RelativeSide, RelativeSide> entry : inventorySideMappings.entrySet()) {
            sideIds[index++] = entry.getKey().ordinal();
            sideIds[index++] = entry.getValue().ordinal();
        }
        tag.putIntArray("inventorySides", sideIds);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(BB_MIN_TAG)) {
            bbMin = BlockPos.of(tag.getLong(BB_MIN_TAG));
        }
        if (tag.contains(BB_MAX_TAG)) {
            bbMax = BlockPos.of(tag.getLong(BB_MAX_TAG));
        }
        mainInventory.deserializeNBT(registries, tag.getCompound("inventory"));
        plantableInventory.deserializeNBT(registries, tag.getCompound("plantableInventory"));
        miscInventory.deserializeNBT(registries, tag.getCompound("miscInventory"));
        inventorySideMappings.clear();
        for (RelativeSide side : BlockRotationHandler.RotationType.FOUR_WAY.getValidSides()) {
            inventorySideMappings.put(side, RelativeSide.NONE);
        }
        int[] sideIds = tag.getIntArray("inventorySides");
        for (int i = 0; i + 1 < sideIds.length; i += 2) {
            RelativeSide machineSide = RelativeSide.values()[Math.floorMod(sideIds[i], RelativeSide.values().length)];
            RelativeSide inventorySide = RelativeSide.values()[Math.floorMod(sideIds[i + 1], RelativeSide.values().length)];
            inventorySideMappings.put(machineSide, inventorySide);
        }
    }

    protected boolean insertDrops(java.util.List<net.minecraft.world.item.ItemStack> drops) {
        java.util.List<net.minecraft.world.item.ItemStack> remaining = com.skd.warhost.core.util.InventoryTools.insertItems(mainInventory, drops, false);
        if (!remaining.isEmpty() && level != null) {
            for (net.minecraft.world.item.ItemStack stack : remaining) {
                com.skd.warhost.core.util.InventoryTools.dropItemInWorld(level, stack, worldPosition);
            }
        }
        return true;
    }
}
