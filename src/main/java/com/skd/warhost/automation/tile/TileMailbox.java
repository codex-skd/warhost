package com.skd.warhost.automation.tile;

import com.skd.warhost.automation.gamedata.MailboxData;
import com.skd.warhost.automation.gamedata.MailboxData.DeliverableItem;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.tile.IBlockBreakHandler;
import com.skd.warhost.core.tile.TileOwned;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 1.12 TileMailbox. */
public class TileMailbox extends TileOwned implements IRotatableTile, IInteractableTile, IBlockBreakHandler {
    private static final String TARGET_NAME_TAG = "targetName";
    private static final String MAILBOX_NAME_TAG = "mailboxName";
    private static final String AUTO_EXPORT_TAG = "autoExport";
    private static final String PRIVATE_BOX_TAG = "privateBox";
    private static final String SEND_INVENTORY_TAG = "sendInventory";
    private static final String RECEIVED_INVENTORY_TAG = "receivedInventory";
    private static final String SEND_SIDES_TAG = "sendSides";
    private static final String RECEIVED_SIDES_TAG = "receivedSides";

    private boolean autoExport;
    private boolean privateBox;

    public final ItemStackHandler sendInventory = new ItemStackHandler(18) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    public final ItemStackHandler receivedInventory = new ItemStackHandler(18) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    public final List<Direction> sendSides = new ArrayList<>(List.of(Direction.UP));
    public final List<Direction> receivedSides = new ArrayList<>(List.of(Direction.DOWN));

    private final LazyOptional<IItemHandler> sendCapability = LazyOptional.of(() -> sendInventory);
    private final LazyOptional<IItemHandler> receivedCapability = LazyOptional.of(() -> receivedInventory);

    private String mailboxName;
    private String destinationName;

    public TileMailbox(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileMailbox(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.MAILBOX_BE.get(), pos, state);
    }

    public void tick() {
        if (level == null || level.isClientSide() || mailboxName == null || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        MailboxData data = MailboxData.get(serverLevel);
        String owner = privateBox ? getOwner().getName() : null;
        List<DeliverableItem> items = new ArrayList<>();
        data.getDeliverableItems(owner, mailboxName, items, level, worldPosition);
        data.addMailboxReceiver(owner, mailboxName, this);
        if (destinationName != null) {
            trySendItems(data, owner, serverLevel);
        }
    }

    private void trySendItems(MailboxData data, @Nullable String owner, ServerLevel serverLevel) {
        for (int slot = 0; slot < sendInventory.getSlots(); slot++) {
            ItemStack stack = sendInventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                data.addDeliverableItem(owner, destinationName, sendInventory.extractItem(slot, stack.getCount(), false),
                        serverLevel.dimension().location().hashCode(), worldPosition);
                break;
            }
        }
    }

    public String getMailboxName() {
        return mailboxName;
    }

    public String getTargetName() {
        return destinationName;
    }

    public void setMailboxName(String name) {
        if (level != null && level.isClientSide()) {
            return;
        }
        mailboxName = name;
        setChanged();
    }

    public void setTargetName(String name) {
        if (level != null && level.isClientSide()) {
            return;
        }
        destinationName = name;
        setChanged();
    }

    public boolean isAutoExport() {
        return autoExport;
    }

    public boolean isPrivateBox() {
        return privateBox;
    }

    public void setAutoExport(boolean value) {
        autoExport = value;
    }

    public void setPrivateBox(boolean value) {
        if (level != null && level.isClientSide()) {
            return;
        }
        if (value != privateBox) {
            mailboxName = null;
            destinationName = null;
            setChanged();
        }
        privateBox = value;
    }

    @Override
    public Direction getPrimaryFacing() {
        if (level != null && level.getBlockState(worldPosition).hasProperty(com.skd.warhost.automation.block.BlockMailbox.FACING)) {
            return level.getBlockState(worldPosition).getValue(com.skd.warhost.automation.block.BlockMailbox.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public void setPrimaryFacing(Direction face) {
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(com.skd.warhost.automation.block.BlockMailbox.FACING)) {
                level.setBlock(worldPosition, state.setValue(com.skd.warhost.automation.block.BlockMailbox.FACING, face), 3);
            }
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side != null && receivedSides.contains(side)) {
                return receivedCapability.cast();
            }
            if (side != null && sendSides.contains(side)) {
                return sendCapability.cast();
            }
            return LazyOptional.empty();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        sendCapability.invalidate();
        receivedCapability.invalidate();
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (!level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openMailbox(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level != null) {
            InventoryTools.dropItemsInWorld(level, sendInventory, worldPosition);
            InventoryTools.dropItemsInWorld(level, receivedInventory, worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (destinationName != null) {
            tag.putString(TARGET_NAME_TAG, destinationName);
        }
        if (mailboxName != null) {
            tag.putString(MAILBOX_NAME_TAG, mailboxName);
        }
        tag.putBoolean(AUTO_EXPORT_TAG, autoExport);
        tag.putBoolean(PRIVATE_BOX_TAG, privateBox);
        tag.put(SEND_INVENTORY_TAG, sendInventory.serializeNBT(registries));
        tag.put(RECEIVED_INVENTORY_TAG, receivedInventory.serializeNBT(registries));
        tag.putIntArray(SEND_SIDES_TAG, sendSides.stream().mapToInt(Direction::ordinal).toArray());
        tag.putIntArray(RECEIVED_SIDES_TAG, receivedSides.stream().mapToInt(Direction::ordinal).toArray());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TARGET_NAME_TAG)) {
            destinationName = tag.getString(TARGET_NAME_TAG);
        }
        if (tag.contains(MAILBOX_NAME_TAG)) {
            mailboxName = tag.getString(MAILBOX_NAME_TAG);
        }
        autoExport = tag.getBoolean(AUTO_EXPORT_TAG);
        privateBox = tag.getBoolean(PRIVATE_BOX_TAG);
        sendInventory.deserializeNBT(registries, tag.getCompound(SEND_INVENTORY_TAG));
        receivedInventory.deserializeNBT(registries, tag.getCompound(RECEIVED_INVENTORY_TAG));
        readSides(tag.getIntArray(SEND_SIDES_TAG), sendSides);
        readSides(tag.getIntArray(RECEIVED_SIDES_TAG), receivedSides);
    }

    private void readSides(int[] ids, List<Direction> target) {
        if (ids.length == 0) {
            return;
        }
        target.clear();
        for (int id : ids) {
            target.add(Direction.values()[Math.floorMod(id, Direction.values().length)]);
        }
    }
}
