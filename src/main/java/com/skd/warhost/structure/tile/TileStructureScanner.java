package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.item.ItemStructureScanner;
import com.skd.warhost.structure.item.ItemStructureSettings;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Optional;

public class TileStructureScanner extends BlockEntity {
    private static final String SCANNER_INVENTORY_TAG = "scannerInventory";
    private static final String BOUNDS_ACTIVE_TAG = "boundsActive";
    private static final String FACING_TAG = "facing";

    private final ItemStackHandler scannerInventory = new ItemStackHandler(1) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack.getItem() == com.skd.warhost.core.Registration.STRUCTURE_SCANNER.get()
                    ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (getLevel() != null && !getLevel().isClientSide()) {
                getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                ScannerTracker.registerScanner(TileStructureScanner.this);
            }
        }
    };

    private boolean boundsActive = true;
    private Direction facing = Direction.NORTH;
    private Direction renderFacing = Direction.NORTH;

    public TileStructureScanner(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileStructureScanner(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.STRUCTURE_SCANNER_BE.get(), pos, state);
    }

    public ItemStackHandler getScannerInventory() {
        return scannerInventory;
    }

    private void updateRenderFacing() {
        ItemStack scanner = scannerInventory.getStackInSlot(0);
        Direction newRenderFacing = scanner.getItem() == com.skd.warhost.core.Registration.STRUCTURE_SCANNER.get()
                && ItemStructureScanner.readyToExport(scanner) ? Direction.UP : facing;
        if (newRenderFacing != renderFacing) {
            renderFacing = newRenderFacing;
            if (getLevel() != null) {
                getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        scannerInventory.deserializeNBT(registries, tag.getCompound(SCANNER_INVENTORY_TAG));
        boundsActive = tag.getBoolean(BOUNDS_ACTIVE_TAG);
        facing = Direction.from3DDataValue(tag.getByte(FACING_TAG));
        updateRenderFacing();
        if (getLevel() != null && !getLevel().isClientSide()) {
            ScannerTracker.registerScanner(this);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(SCANNER_INVENTORY_TAG, scannerInventory.serializeNBT(registries));
        tag.putBoolean(BOUNDS_ACTIVE_TAG, boundsActive);
        tag.putByte(FACING_TAG, (byte) facing.get3DDataValue());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put(SCANNER_INVENTORY_TAG, scannerInventory.serializeNBT(registries));
        tag.putBoolean(BOUNDS_ACTIVE_TAG, boundsActive);
        tag.putByte(FACING_TAG, (byte) facing.get3DDataValue());
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        scannerInventory.deserializeNBT(registries, pkt.getTag().getCompound(SCANNER_INVENTORY_TAG));
        boundsActive = pkt.getTag().getBoolean(BOUNDS_ACTIVE_TAG);
        facing = Direction.from3DDataValue(pkt.getTag().getByte(FACING_TAG));
        updateRenderFacing();
    }

    public boolean getBoundsActive() {
        return boundsActive;
    }

    public void setBoundsActive(boolean boundsActive) {
        this.boundsActive = boundsActive;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public Direction getRenderFacing() {
        return renderFacing;
    }


    public void restoreTemplate(String name) {
        ItemStack scanner = scannerInventory.getStackInSlot(0);
        if (scanner.getItem() != com.skd.warhost.core.Registration.STRUCTURE_SCANNER.get()) {
            return;
        }
        StructureTemplate template = StructureTemplateManager.get(name);
        if (template == null) {
            return;
        }
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(scanner);
        if (ItemStructureScanner.readyToExport(scanner)) {
            clearBoundingBox(settings.getBoundingBox());
            new com.skd.warhost.structure.builder.StructureBuilder(getLevel(), template, facing, settings.buildKey())
                    .instantConstruction();
            clearItemsOnGround(settings.getBoundingBox());
        }
        ItemStructureScanner.setStructureName(scanner, name);
        ItemStructureScanner.setValidator(scanner, template.getValidationSettings());
        ItemStructureSettings.setSettingsFor(scanner, settings);
    }

    private void clearItemsOnGround(AABB boundingBox) {
        if (getLevel() == null) {
            return;
        }
        for (ItemEntity entity : getLevel().getEntitiesOfClass(ItemEntity.class, boundingBox)) {
            entity.discard();
        }
    }

    private void clearBoundingBox(AABB boundingBox) {
        if (getLevel() == null) {
            return;
        }
        for (Entity entity : getLevel().getEntitiesOfClass(Entity.class, boundingBox.inflate(1))) {
            entity.discard();
        }
        BlockPos min = new BlockPos((int) boundingBox.minX, (int) boundingBox.minY, (int) boundingBox.minZ);
        BlockPos max = new BlockPos((int) boundingBox.maxX, (int) boundingBox.maxY, (int) boundingBox.maxZ);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            getLevel().removeBlock(pos, false);
        }
    }

    public void onBlockBroken() {
        if (getLevel() != null && !getLevel().isClientSide()) {
            ItemStack stack = scannerInventory.getStackInSlot(0);
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(getLevel(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
            }
        }
    }

    public void export() {
        getScanner().ifPresent(scanner -> ItemStructureScanner.scanStructure(getLevel(), scanner));
    }

    public void reloadMainSettings() {
        getScanner().ifPresent(scanner -> {
            String name = ItemStructureScanner.getStructureName(scanner);
            StructureTemplate template = StructureTemplateManager.get(name);
            if (template != null) {
                ItemStructureScanner.setValidator(scanner, template.getValidationSettings());
            }
            setChanged();
        });
    }

    Optional<ItemStack> getScanner() {
        ItemStack scanner = scannerInventory.getStackInSlot(0);
        if (scanner.getItem() != com.skd.warhost.core.Registration.STRUCTURE_SCANNER.get()) {
            return Optional.empty();
        }
        return Optional.of(scanner);
    }
}
