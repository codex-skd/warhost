package com.skd.warhost.automation.container;

import com.skd.warhost.automation.gamedata.MailboxData;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.TileMailbox;
import com.skd.warhost.core.block.BlockRotationHandler;
import com.skd.warhost.core.block.BlockRotationHandler.RelativeSide;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** 1.12 ContainerMailbox. */
public class ContainerMailbox extends ContainerTileBase<TileMailbox> {
    public int guiHeight;
    public String targetName;
    public String mailboxName;
    public boolean autoExport;
    public boolean privateBox;
    public List<String> publicBoxNames = new ArrayList<>();
    public List<String> privateBoxNames = new ArrayList<>();
    public List<Direction> sendSides = new ArrayList<>();
    public List<Direction> receivedSides = new ArrayList<>();

    public ContainerMailbox(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerMailbox(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.MAILBOX.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        for (int i = 0; i < 18; i++) {
            addSlot(new SlotItemHandler(tileEntity.receivedInventory, i, (i % 9) * 18 + 8, (i / 9) * 18 + 8 + 12) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int i = 0; i < 18; i++) {
            addSlot(new SlotItemHandler(tileEntity.sendInventory, i, (i % 9) * 18 + 8,
                    (i / 9) * 18 + 8 + 12 + 2 * 18 + 12));
        }
        int playerY = 8 + 12 + 12 + 4 * 18;
        guiHeight = addPlayerSlots(playerY + 12) + 8 + 24;

        if (!inventory.player.level().isClientSide() && inventory.player.level() instanceof ServerLevel serverLevel) {
            MailboxData data = MailboxData.get(serverLevel);
            publicBoxNames.addAll(data.getPublicBoxNames());
            privateBoxNames.addAll(data.getPrivateBoxNames(tileEntity.getOwner().getName()));
            privateBox = tileEntity.isPrivateBox();
            autoExport = tileEntity.isAutoExport();
            mailboxName = tileEntity.getMailboxName();
            targetName = tileEntity.getTargetName();
            sendSides = new ArrayList<>(tileEntity.sendSides);
            receivedSides = new ArrayList<>(tileEntity.receivedSides);
        }
    }

    @Override
    public void sendInitData() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("sendSides", tileEntity.sendSides.stream().mapToInt(Direction::ordinal).toArray());
        tag.putIntArray("receivedSides", tileEntity.receivedSides.stream().mapToInt(Direction::ordinal).toArray());
        if (mailboxName != null) {
            tag.putString("mailboxName", mailboxName);
        }
        if (targetName != null) {
            tag.putString("targetName", targetName);
        }
        tag.putBoolean("privateBox", privateBox);
        tag.putBoolean("autoExport", autoExport);
        tag.put("publicBoxNames", writeNames(publicBoxNames));
        tag.put("privateBoxNames", writeNames(privateBoxNames));
        sendDataToClient(tag);
    }

    private static ListTag writeNames(List<String> names) {
        ListTag list = new ListTag();
        for (String name : names) {
            list.add(StringTag.valueOf(name));
        }
        return list;
    }

    private static List<String> readNames(CompoundTag tag, String key) {
        List<String> names = new ArrayList<>();
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            names.add(list.getString(i));
        }
        return names;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        handleAccessChange(tag);
        if (tag.contains("sendSides")) {
            tileEntity.sendSides.clear();
            tileEntity.sendSides.addAll(Arrays.stream(tag.getIntArray("sendSides"))
                    .mapToObj(o -> Direction.values()[Math.floorMod(o, Direction.values().length)])
                    .collect(Collectors.toList()));
            sendSides = new ArrayList<>(tileEntity.sendSides);
        }
        if (tag.contains("receivedSides")) {
            tileEntity.receivedSides.clear();
            tileEntity.receivedSides.addAll(Arrays.stream(tag.getIntArray("receivedSides"))
                    .mapToObj(o -> Direction.values()[Math.floorMod(o, Direction.values().length)])
                    .collect(Collectors.toList()));
            receivedSides = new ArrayList<>(tileEntity.receivedSides);
        }
        if (tag.contains("autoExport")) {
            autoExport = tag.getBoolean("autoExport");
            tileEntity.setAutoExport(autoExport);
        }
        if (tag.contains("privateBox")) {
            privateBox = tag.getBoolean("privateBox");
            tileEntity.setPrivateBox(privateBox);
        }
        if (tag.contains("clearMailbox")) {
            mailboxName = null;
            tileEntity.setMailboxName(null);
        } else if (tag.contains("mailboxName")) {
            mailboxName = tag.getString("mailboxName");
            tileEntity.setMailboxName(mailboxName);
        }
        if (tag.contains("clearTarget")) {
            targetName = null;
            tileEntity.setTargetName(null);
        } else if (tag.contains("targetName")) {
            targetName = tag.getString("targetName");
            tileEntity.setTargetName(targetName);
        }
        if (tag.contains("publicBoxNames")) {
            publicBoxNames = readNames(tag, "publicBoxNames");
        }
        if (tag.contains("privateBoxNames")) {
            privateBoxNames = readNames(tag, "privateBoxNames");
        }
        if ((tag.contains("addMailbox") || tag.contains("deleteMailbox"))
                && player.level() instanceof ServerLevel serverLevel) {
            MailboxData data = MailboxData.get(serverLevel);
            String name = tag.getString("addMailbox");
            if (!name.isEmpty()) {
                data.addMailbox(tileEntity.isPrivateBox() ? tileEntity.getOwner().getName() : null, name);
            }
            name = tag.getString("deleteMailbox");
            if (!name.isEmpty()) {
                data.deleteMailbox(tileEntity.isPrivateBox() ? tileEntity.getOwner().getName() : null, name);
            }
        }
        refreshGui();
    }

    private void handleAccessChange(CompoundTag tag) {
        if (tag.contains("accessChange")) {
            CompoundTag slotTag = tag.getCompound("accessChange");
            RelativeSide base = RelativeSide.values()[Math.floorMod(slotTag.getInt("baseSide"), RelativeSide.values().length)];
            RelativeSide access = RelativeSide.values()[Math.floorMod(slotTag.getInt("accessSide"), RelativeSide.values().length)];
            updateSides(base, access);
        }
    }

    public void updateSides(RelativeSide base, RelativeSide access) {
        Direction facing = RelativeSide.getMCSideToAccess(BlockRotationHandler.RotationType.FOUR_WAY,
                tileEntity.getPrimaryFacing(), base);
        if (facing == null) {
            return;
        }
        if (access == RelativeSide.TOP || access == RelativeSide.BOTTOM) {
            List<Direction> removeFrom = access == RelativeSide.TOP ? tileEntity.sendSides : tileEntity.receivedSides;
            List<Direction> addTo = access == RelativeSide.TOP ? tileEntity.receivedSides : tileEntity.sendSides;
            removeFrom.remove(facing);
            if (!addTo.contains(facing)) {
                addTo.add(facing);
            }
        } else {
            tileEntity.sendSides.remove(facing);
            tileEntity.receivedSides.remove(facing);
        }
        sendSides = new ArrayList<>(tileEntity.sendSides);
        receivedSides = new ArrayList<>(tileEntity.receivedSides);
        tileEntity.setChanged();
    }

    public void sendSlotChange(RelativeSide base, RelativeSide access) {
        CompoundTag slotTag = new CompoundTag();
        slotTag.putInt("baseSide", base.ordinal());
        slotTag.putInt("accessSide", access.ordinal());
        CompoundTag tag = new CompoundTag();
        tag.put("accessChange", slotTag);
        sendDataToServer(tag);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        CompoundTag tag = null;
        if (!sendSides.equals(tileEntity.sendSides)) {
            tag = new CompoundTag();
            sendSides = new ArrayList<>(tileEntity.sendSides);
            tag.putIntArray("sendSides", sendSides.stream().mapToInt(Direction::ordinal).toArray());
        }
        if (!receivedSides.equals(tileEntity.receivedSides)) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            receivedSides = new ArrayList<>(tileEntity.receivedSides);
            tag.putIntArray("receivedSides", receivedSides.stream().mapToInt(Direction::ordinal).toArray());
        }
        String name = tileEntity.getMailboxName();
        if (!java.util.Objects.equals(name, mailboxName)) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            mailboxName = name;
            if (mailboxName == null) {
                tag.putBoolean("clearMailbox", true);
            } else {
                tag.putString("mailboxName", mailboxName);
            }
        }
        name = tileEntity.getTargetName();
        if (!java.util.Objects.equals(name, targetName)) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            targetName = name;
            if (targetName == null) {
                tag.putBoolean("clearTarget", true);
            } else {
                tag.putString("targetName", targetName);
            }
        }
        if (autoExport != tileEntity.isAutoExport()) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            autoExport = tileEntity.isAutoExport();
            tag.putBoolean("autoExport", autoExport);
        }
        if (privateBox != tileEntity.isPrivateBox()) {
            if (tag == null) {
                tag = new CompoundTag();
            }
            privateBox = tileEntity.isPrivateBox();
            tag.putBoolean("privateBox", privateBox);
        }
        if (player.level() instanceof ServerLevel serverLevel) {
            MailboxData data = MailboxData.get(serverLevel);
            if (!publicBoxNames.equals(data.getPublicBoxNames())) {
                if (tag == null) {
                    tag = new CompoundTag();
                }
                publicBoxNames = new ArrayList<>(data.getPublicBoxNames());
                tag.put("publicBoxNames", writeNames(publicBoxNames));
            }
            List<String> privateNames = data.getPrivateBoxNames(tileEntity.getOwner().getName());
            if (!privateBoxNames.equals(privateNames)) {
                if (tag == null) {
                    tag = new CompoundTag();
                }
                privateBoxNames = new ArrayList<>(privateNames);
                tag.put("privateBoxNames", writeNames(privateBoxNames));
            }
        }
        if (tag != null) {
            sendDataToClient(tag);
        }
    }

    public void handleNameAdd(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("addMailbox", name);
        sendDataToServer(tag);
    }

    public void handleNameDelete(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("deleteMailbox", name);
        sendDataToServer(tag);
    }

    public void handleNameSelection(String name) {
        CompoundTag tag = new CompoundTag();
        if (name == null) {
            tag.putBoolean("clearMailbox", true);
        } else {
            tag.putString("mailboxName", name);
        }
        mailboxName = name;
        sendDataToServer(tag);
    }

    public void handleTargetSelection(String name) {
        CompoundTag tag = new CompoundTag();
        if (name == null) {
            tag.putBoolean("clearTarget", true);
        } else {
            tag.putString("targetName", name);
        }
        targetName = name;
        sendDataToServer(tag);
    }

    public void handlePrivateBoxToggle(boolean newVal) {
        targetName = null;
        mailboxName = null;
        privateBox = newVal;
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("privateBox", privateBox);
        sendDataToServer(tag);
    }

    public void handleAutoExportToggle(boolean newVal) {
        autoExport = newVal;
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("autoExport", newVal);
        sendDataToServer(tag);
    }
}
