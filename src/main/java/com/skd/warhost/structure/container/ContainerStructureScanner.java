package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.init.AWStructureItems;
import com.skd.warhost.structure.item.ItemStructureScanner;
import com.skd.warhost.structure.tile.TileStructureScanner;
import com.skd.warhost.structure.validation.StructureValidator;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/** Scanner block / held scanner settings (1.12 ContainerStructureScanner). */
public class ContainerStructureScanner extends ContainerBase {
    private static final String INCLUDE_TAG = "include";
    private static final String VALIDATOR_TAG = "validator";
    private static final String BOUNDS_ACTIVE_TAG = "boundsActive";

    private ItemStack scanner = ItemStack.EMPTY;
    private final InteractionHand hand;
    private final TileStructureScanner scannerTile;

    public ContainerStructureScanner(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos(), buffer.readBoolean());
    }

    public ContainerStructureScanner(int containerId, Inventory inventory, BlockPos pos, boolean blockVariant) {
        super(AWStructureMenus.STRUCTURE_SCANNER.get(), inventory.player, containerId,
                ContainerLevelAccess.create(inventory.player.level(), pos), null);
        if (blockVariant && inventory.player.level().getBlockEntity(pos) instanceof TileStructureScanner tile) {
            scannerTile = tile;
            scanner = tile.getScannerInventory().getStackInSlot(0).copy();
            addSlot(new SlotItemHandler(tile.getScannerInventory(), 0, 8, 8));
            addPlayerSlots();
            hand = null;
        } else {
            scannerTile = null;
            scanner = EntityTools.getItemFromEitherHand(player, ItemStructureScanner.class);
            hand = EntityTools.getHandHoldingItem(player, AWStructureItems.STRUCTURE_SCANNER.get());
        }
    }

    public Optional<TileStructureScanner> getScannerTile() {
        return Optional.ofNullable(scannerTile);
    }

    public boolean hasScanner() {
        return !scanner.isEmpty();
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (!tag.contains("mode")) {
            return;
        }
        String mode = tag.getString("mode");
        if (mode.equals("export") && ItemStructureScanner.scanStructure(player.level(), scanner) && getScannerTile().isEmpty()) {
            ItemStructureScanner.clearSettings(scanner);
            saveScannerData();
        } else if (mode.equals("restore")) {
            getScannerTile().ifPresent(t -> t.restoreTemplate(tag.getString("templateName")));
        } else if (mode.equals("update")) {
            if (tag.contains("name")) {
                updateName(tag.getString("name"));
            } else if (tag.contains(INCLUDE_TAG)) {
                setIncludeImmediately(tag.getBoolean(INCLUDE_TAG));
            } else if (tag.contains(VALIDATOR_TAG)) {
                CompoundTag validatorTag = tag.getCompound(VALIDATOR_TAG);
                com.skd.warhost.structure.validation.StructureValidationType.getTypeFromName(validatorTag.getString("validationType"))
                        .ifPresent(type -> setValidator(type.getValidator()));
            } else if (tag.contains(BOUNDS_ACTIVE_TAG)) {
                setBoundsActive(tag.getBoolean(BOUNDS_ACTIVE_TAG));
            } else if (tag.contains("mods")) {
                updateModDependencies(readStringSet(tag.getList("mods", Tag.TAG_STRING)));
            }
        }
    }

    private void sendUpdateData(String name, Tag data) {
        CompoundTag tag = new CompoundTag();
        tag.putString("mode", "update");
        tag.put(name, data);
        sendDataToServer(tag);
    }

    private void saveScannerData() {
        if (getScannerTile().isEmpty()) {
            if (hand != null) {
                player.setItemInHand(hand, scanner);
            }
            return;
        }
        getScannerTile().ifPresent(tile -> {
            tile.getScannerInventory().setStackInSlot(0, scanner);
            tile.setChanged();
        });
    }

    public void export() {
        CompoundTag tag = new CompoundTag();
        tag.putString("mode", "export");
        sendDataToServer(tag);
    }

    public void updateName(String name) {
        ItemStructureScanner.setStructureName(scanner, name);
        if (player.level().isClientSide()) {
            sendUpdateData("name", StringTag.valueOf(name));
            return;
        }
        saveScannerData();
    }

    public Set<String> getModDependencies() {
        return ItemStructureScanner.getModDependencies(scanner);
    }

    public String getName() {
        return ItemStructureScanner.getStructureName(scanner);
    }

    public String getValidationTypeName() {
        return ItemStructureScanner.getValidator(scanner).getName();
    }

    public void setIncludeImmediately(boolean checked) {
        ItemStructureScanner.setIncludeImmediately(scanner, checked);
        if (player.level().isClientSide()) {
            sendUpdateData(INCLUDE_TAG, net.minecraft.nbt.ByteTag.valueOf(checked));
            return;
        }
        saveScannerData();
    }

    public boolean getIncludeImmediately() {
        return ItemStructureScanner.getIncludeImmediately(scanner);
    }

    public StructureValidator getValidator() {
        return ItemStructureScanner.getValidator(scanner);
    }

    public void setValidator(StructureValidator validator) {
        ItemStructureScanner.setValidator(scanner, validator);
        if (player.level().isClientSide()) {
            CompoundTag validatorTag = new CompoundTag();
            validatorTag.putString("validationType", validator.getName());
            sendUpdateData(VALIDATOR_TAG, validatorTag);
            return;
        }
        saveScannerData();
    }

    public void updateValidator(Consumer<StructureValidator> doUpdate) {
        StructureValidator validator = getValidator();
        doUpdate.accept(validator);
        setValidator(validator);
    }

    public void toggleBounds() {
        setBoundsActive(!getBoundsActive());
    }

    private void setBoundsActive(boolean boundsActive) {
        if (player.level().isClientSide()) {
            sendUpdateData(BOUNDS_ACTIVE_TAG, net.minecraft.nbt.ByteTag.valueOf(boundsActive));
        }
        getScannerTile().ifPresent(t -> t.setBoundsActive(boundsActive));
    }

    public boolean getBoundsActive() {
        return getScannerTile().map(TileStructureScanner::getBoundsActive).orElse(false);
    }

    public boolean getReadyToExport() {
        return ItemStructureScanner.readyToExport(scanner);
    }

    public void restoreTemplate(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("mode", "restore");
        tag.putString("templateName", name);
        sendDataToServer(tag);
    }

    public void updateModDependencies(Set<String> mods) {
        ItemStructureScanner.setModDependencies(scanner, mods);
        if (player.level().isClientSide()) {
            ListTag list = new ListTag();
            for (String mod : mods) {
                list.add(StringTag.valueOf(mod));
            }
            sendUpdateData("mods", list);
            return;
        }
        saveScannerData();
    }

    private static Set<String> readStringSet(ListTag list) {
        Set<String> result = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    public ItemStack getScanner() {
        return scanner;
    }
}
