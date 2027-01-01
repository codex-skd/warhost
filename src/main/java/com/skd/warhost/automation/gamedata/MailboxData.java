package com.skd.warhost.automation.gamedata;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.tile.TileMailbox;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.Trig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** 1.12 MailboxData as SavedData. */
public class MailboxData extends SavedData {
    public static final String DATA_NAME = "AWAutomationMailboxData";

    private final Map<String, MailboxEntry> publicMailboxes = new HashMap<>();
    private final Map<String, Map<String, MailboxEntry>> privateMailboxes = new HashMap<>();

    public MailboxData() {
    }

    public MailboxData(CompoundTag tag, HolderLookup.Provider provider) {
        readFromNBT(tag, provider);
    }

    public static MailboxData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MailboxData::new, MailboxData::new, null), DATA_NAME);
    }

    public void tick(int length) {
        boolean changed = false;
        for (MailboxEntry entry : publicMailboxes.values()) {
            changed |= entry.tick(length);
        }
        for (Map<String, MailboxEntry> set : privateMailboxes.values()) {
            for (MailboxEntry entry : set.values()) {
                changed |= entry.tick(length);
            }
        }
        if (changed) {
            setDirty();
        }
    }

    private Map<String, MailboxEntry> getSet(@Nullable String owner) {
        if (owner == null) {
            return publicMailboxes;
        }
        return privateMailboxes.computeIfAbsent(owner, key -> new HashMap<>());
    }

    public boolean addMailbox(@Nullable String owner, String name) {
        Map<String, MailboxEntry> set = getSet(owner);
        if (set.containsKey(name)) {
            return false;
        }
        set.put(name, new MailboxEntry(name));
        setDirty();
        return true;
    }

    public boolean deleteMailbox(@Nullable String owner, String name) {
        Map<String, MailboxEntry> set = getSet(owner);
        MailboxEntry entry = set.get(name);
        if (entry == null || !entry.incomingItems.isEmpty()) {
            return false;
        }
        set.remove(name);
        setDirty();
        return true;
    }

    public void addDeliverableItem(@Nullable String owner, String name, ItemStack item, int dim, BlockPos pos) {
        getSet(owner).computeIfAbsent(name, MailboxEntry::new).addDeliverableItem(item, dim, pos);
        setDirty();
    }

    public List<String> getPublicBoxNames() {
        return new ArrayList<>(publicMailboxes.keySet());
    }

    public List<String> getPrivateBoxNames(String owner) {
        Map<String, MailboxEntry> set = privateMailboxes.get(owner);
        return set == null ? Collections.emptyList() : new ArrayList<>(set.keySet());
    }

    public List<DeliverableItem> getDeliverableItems(@Nullable String owner, String name, List<DeliverableItem> items, Level world, BlockPos pos) {
        MailboxEntry entry = getSet(owner).get(name);
        return entry == null ? items : entry.getDeliverableItems(items, world, pos);
    }

    public void removeDeliverableItem(@Nullable String owner, String name, DeliverableItem item) {
        MailboxEntry entry = getSet(owner).get(name);
        if (entry != null) {
            entry.incomingItems.remove(item);
            setDirty();
        }
    }

    public void addMailboxReceiver(@Nullable String owner, String name, TileMailbox box) {
        MailboxEntry entry = getSet(owner).get(name);
        if (entry != null) {
            entry.receivers.add(box);
            setDirty();
        }
    }

    public final class MailboxEntry {
        private final String mailboxName;
        private final List<DeliverableItem> incomingItems = new ArrayList<>();
        private final List<TileMailbox> receivers = new ArrayList<>();

        private MailboxEntry(String name) {
            this.mailboxName = name;
        }

        private void addDeliverableItem(ItemStack item, int dimension, BlockPos pos) {
            incomingItems.add(new DeliverableItem(item.copy(), dimension, pos));
        }

        private List<DeliverableItem> getDeliverableItems(List<DeliverableItem> items, Level world, BlockPos pos) {
            int dimension = world.dimension().location().hashCode();
            for (DeliverableItem item : incomingItems) {
                int time = item.originDimension != dimension
                        ? AWAutomationStatics.mailboxTimeForDimension
                        : (int) (Trig.getDistance(item.x, item.y, item.z, pos.getX(), pos.getY(), pos.getZ())
                        * AWAutomationStatics.mailboxTimePerBlock);
                if (item.deliveryTime >= time) {
                    items.add(item);
                }
            }
            return items;
        }

        private boolean tick(int length) {
            for (DeliverableItem item : incomingItems) {
                item.tick(length);
            }
            boolean changed = !incomingItems.isEmpty();
            for (TileMailbox box : receivers) {
                Iterator<DeliverableItem> iterator = incomingItems.iterator();
                while (iterator.hasNext()) {
                    DeliverableItem item = iterator.next();
                    ItemStack remaining = InventoryTools.mergeItemStack(box.receivedInventory, item.item.copy());
                    if (remaining.isEmpty()) {
                        iterator.remove();
                        changed = true;
                    }
                }
            }
            receivers.clear();
            return changed;
        }
    }

    public final class DeliverableItem {
        private ItemStack item;
        private int originDimension;
        private int x;
        private int y;
        private int z;
        private int deliveryTime;

        private DeliverableItem(ItemStack item, int dimension, BlockPos pos) {
            this.item = item;
            this.originDimension = dimension;
            this.x = pos.getX();
            this.y = pos.getY();
            this.z = pos.getZ();
        }

        private void tick(int length) {
            deliveryTime += length;
        }

        public ItemStack getItem() {
            return item;
        }

        private void writeToNBT(CompoundTag tag, HolderLookup.Provider provider) {
            tag.put("item", item.save(provider));
            tag.putInt("time", deliveryTime);
            tag.putInt("dim", originDimension);
            tag.putInt("x", x);
            tag.putInt("y", y);
            tag.putInt("z", z);
        }
    }

    private void readFromNBT(CompoundTag tag, HolderLookup.Provider provider) {
        publicMailboxes.clear();
        privateMailboxes.clear();
        readSet(tag.getCompound("publicBoxes"), publicMailboxes, provider);
        ListTag privateList = tag.getList("privateBoxes", Tag.TAG_COMPOUND);
        for (int i = 0; i < privateList.size(); i++) {
            CompoundTag setTag = privateList.getCompound(i);
            Map<String, MailboxEntry> set = privateMailboxes.computeIfAbsent(setTag.getString("ownerName"), key -> new HashMap<>());
            readSet(setTag, set, provider);
        }
    }

    private void readSet(CompoundTag tag, Map<String, MailboxEntry> target, HolderLookup.Provider provider) {
        ListTag list = tag.getList("mailboxList", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            MailboxEntry entry = new MailboxEntry(entryTag.getString("name"));
            ListTag items = entryTag.getList("itemList", Tag.TAG_COMPOUND);
            for (int j = 0; j < items.size(); j++) {
                CompoundTag itemTag = items.getCompound(j);
                DeliverableItem item = new DeliverableItem(ItemStack.parseOptional(provider, itemTag.getCompound("item")),
                        itemTag.getInt("dim"), new BlockPos(itemTag.getInt("x"), itemTag.getInt("y"), itemTag.getInt("z")));
                item.deliveryTime = itemTag.getInt("time");
                entry.incomingItems.add(item);
            }
            target.put(entry.mailboxName, entry);
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.put("publicBoxes", writeSet(publicMailboxes, provider));
        ListTag privateList = new ListTag();
        for (Map.Entry<String, Map<String, MailboxEntry>> entry : privateMailboxes.entrySet()) {
            CompoundTag setTag = writeSet(entry.getValue(), provider);
            setTag.putString("ownerName", entry.getKey());
            privateList.add(setTag);
        }
        tag.put("privateBoxes", privateList);
        return tag;
    }

    private CompoundTag writeSet(Map<String, MailboxEntry> source, HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (MailboxEntry entry : source.values()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("name", entry.mailboxName);
            ListTag items = new ListTag();
            for (DeliverableItem item : entry.incomingItems) {
                CompoundTag itemTag = new CompoundTag();
                item.writeToNBT(itemTag, provider);
                items.add(itemTag);
            }
            entryTag.put("itemList", items);
            list.add(entryTag);
        }
        tag.put("mailboxList", list);
        return tag;
    }
}
