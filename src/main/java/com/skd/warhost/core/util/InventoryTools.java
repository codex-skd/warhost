package com.skd.warhost.core.util;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import com.skd.warhost.core.inventory.compat.HandlerLookup;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;
import com.skd.warhost.core.inventory.compat.InvWrapper;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class InventoryTools {
    public static boolean canInventoryHold(IItemHandler handler, ItemStack stack) {
        return insertItem(handler, stack, true).isEmpty();
    }

    public static boolean canInventoryHold(IItemHandler handler, List<ItemStack> stacks) {
        return insertItems(handler, stacks, true).isEmpty();
    }

    public static List<ItemStack> insertItems(IItemHandler handler, List<ItemStack> stacks, boolean simulate) {
        ObjectArrayList<ItemStack> remainingItems = new ObjectArrayList<>();
        if (simulate) {
            handler = cloneItemHandler(handler);
        }
        for (ItemStack stack : stacks) {
            ItemStack remainingItem = insertItem(handler, stack, false);
            if (!remainingItem.isEmpty()) {
                remainingItems.add(remainingItem);
            }
        }
        return remainingItems;
    }

    public static IItemHandlerModifiable cloneItemHandler(IItemHandler handler) {
        ItemStackHandler copy = new ItemStackHandler(handler.getSlots()) {
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return canInsert(slot, stack) ? super.insertItem(slot, stack.copy(), simulate) : stack;
            }

            private boolean canInsert(int slot, ItemStack stack) {
                ItemStack remainingStack = handler.insertItem(slot, stack, true);
                return remainingStack.isEmpty() || remainingStack.getCount() != stack.getCount();
            }
        };

        for (int slot = 0; slot < handler.getSlots(); slot++) {
            copy.setStackInSlot(slot, handler.getStackInSlot(slot).copy());
        }
        return copy;
    }

    public static ItemStack insertItem(IItemHandler handler, ItemStack stack) {
        return insertItem(handler, stack, false);
    }

    public static ItemStack insertItem(IItemHandler handler, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            remaining = handler.insertItem(slot, remaining, simulate);
            if (remaining.isEmpty()) {
                break;
            }
        }
        return remaining;
    }

    public static void updateCursorItem(net.minecraft.server.level.ServerPlayer player, ItemStack stack, boolean shiftClick) {
        if (!stack.isEmpty()) {
            if (shiftClick) {
                stack = mergeItemStack(new InvWrapper(player.getInventory()), stack);
            }
            if (!stack.isEmpty()) {
                player.containerMenu.setCarried(stack);
                player.containerMenu.broadcastChanges();
            }
        }
    }

    public static ItemStack mergeItemStack(IItemHandler handler, ItemStack stack) {
        if (stack.isStackable()) {
            for (int i = 0; i < handler.getSlots(); i++) {
                if (stack.isEmpty()) {
                    break;
                }

                ItemStack slotStack = handler.getStackInSlot(i);

                if (doItemStacksMatch(slotStack, stack)) {
                    int maxSize = Math.min(handler.getSlotLimit(i), stack.getMaxStackSize());
                    int change = Math.min(maxSize - slotStack.getCount(), stack.getCount());

                    handler.insertItem(i, stack, false);
                    stack.shrink(change);
                }
            }
        }

        if (!stack.isEmpty()) {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack itemstack1 = handler.getStackInSlot(i);

                if (itemstack1.isEmpty() && handler.insertItem(i, stack, true).isEmpty()) {
                    int slotLimit = handler.getSlotLimit(i);
                    if (stack.getCount() > slotLimit) {
                        handler.insertItem(i, stack.split(slotLimit), false);
                    } else {
                        handler.insertItem(i, stack.split(stack.getCount()), false);
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        return stack;
    }

    public static ItemStack removeItems(IItemHandler handler, ItemStack filter, int quantity) {
        return removeItems(handler, filter, quantity, false);
    }

    public static ItemStack removeItems(IItemHandler handler, ItemStack filter, int quantity, boolean simulate) {
        if (quantity <= 0) {
            return ItemStack.EMPTY;
        }
        if (quantity > filter.getMaxStackSize()) {
            quantity = filter.getMaxStackSize();
        }
        int returnCount = 0;
        for (int index = 0; index < handler.getSlots(); index++) {
            ItemStack slotStack = handler.getStackInSlot(index);
            if (slotStack.isEmpty() || !doItemStacksMatchRelaxed(filter, slotStack)) {
                continue;
            }

            int toMove = Math.min(quantity - returnCount, slotStack.getCount());
            ItemStack extractedStack = handler.extractItem(index, toMove, simulate);
            returnCount += extractedStack.getCount();
            if (quantity - returnCount <= 0) {
                break;
            }
        }
        ItemStack returnStack = ItemStack.EMPTY;
        if (returnCount > 0) {
            returnStack = filter.copy();
            returnStack.setCount(returnCount);
        }
        return returnStack;
    }

    public static int transferItems(IItemHandler from, IItemHandler to, ItemStack filter, int quantity) {
        return transferItems(from, to, filter, quantity, false, false);
    }

    public static int transferItems(IItemHandler from, IItemHandler to, ItemStack filterStack, int quantity, boolean ignoreDamage, boolean ignoreNBT) {
        return transferItems(from, to, stack -> doItemStacksMatch(filterStack, stack, ignoreDamage, ignoreNBT), quantity);
    }

    public static int transferItems(IItemHandler from, IItemHandler to, Function<ItemStack, Boolean> filter, int quantity) {
        int moved = 0;
        int toMove = quantity;
        for (int slot = 0; slot < from.getSlots() && toMove > 0; slot++) {
            ItemStack stack = from.getStackInSlot(slot);
            if (stack.isEmpty() || !filter.apply(stack)) {
                continue;
            }

            int stackSizeToMove = Math.min(stack.getMaxStackSize(), Math.min(stack.getCount(), toMove));
            ItemStack stackToMove = stack.copy();
            stackToMove.setCount(stackSizeToMove);

            if (from.extractItem(slot, stackSizeToMove, true).getCount() != stackSizeToMove) {
                continue;
            }

            ItemStack remaining = insertItem(to, stackToMove, false);
            int stackSizeMoved = stackSizeToMove - remaining.getCount();
            if (stackSizeMoved > 0) {
                from.extractItem(slot, stackSizeMoved, false);
            }

            moved += stackSizeMoved;
            toMove = quantity - moved;
        }
        return moved;
    }

    public static int findItemSlot(IItemHandler handler, Predicate<ItemStack> filter) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (filter.test(handler.getStackInSlot(slot))) {
                return slot;
            }
        }
        return -1;
    }

    public static int getCountOf(IItemHandler handler, ItemStack filterStack) {
        return getCountOf(handler, stack -> !stack.isEmpty() && doItemStacksMatchRelaxed(filterStack, stack));
    }

    public static int getCountOf(IItemHandler handler, Predicate<ItemStack> filter) {
        if (handler.getSlots() <= 0) {
            return 0;
        }
        int count = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (filter.test(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static boolean hasCountOrMore(IItemHandler handler, ItemStack filterStack) {
        return hasCountOrMore(handler, s -> doItemStacksMatch(s, filterStack), filterStack.getCount());
    }

    private static boolean hasCountOrMore(IItemHandler handler, Predicate<ItemStack> filter, int minimumCount) {
        if (handler.getSlots() <= 0) {
            return false;
        }
        int count = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (filter.test(stack)) {
                count += stack.getCount();
                if (count >= minimumCount) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean doItemStacksMatchRelaxed(ItemStack stack1, ItemStack stack2) {
        if (stack1 == stack2) {
            return true;
        }
        return ItemStack.isSameItem(stack1, stack2) && ItemStack.isSameItemSameComponents(stack1, stack2);
    }

    public static boolean doItemStacksMatch(ItemStack stackA, ItemStack stackB) {
        return doItemStacksMatch(stackA, stackB, false, false);
    }

    public static boolean doItemStacksMatch(ItemStack stackA, ItemStack stackB, boolean ignoreDamage, boolean ignoreNBT) {
        if (stackA.isEmpty() && stackB.isEmpty()) {
            return true;
        }
        if (stackA.getItem() != stackB.getItem()) {
            return false;
        }
        if (ignoreNBT) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(stackA, stackB);
    }

    public static void dropItemInWorld(Level world, ItemStack item, BlockPos pos) {
        dropItemInWorld(world, item, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void dropItemInWorld(Level world, ItemStack item, double x, double y, double z) {
        if (world.isClientSide() || item.isEmpty()) {
            return;
        }
        net.minecraft.world.Containers.dropItemStack(world, x, y, z, item);
    }

    public static CompoundTag writeInventoryToNBT(Container inventory, CompoundTag tag, HolderLookup.Provider provider) {
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.create();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            items.add(inventory.getItem(i));
        }
        return net.minecraft.world.ContainerHelper.saveAllItems(tag, items, provider);
    }

    public static void readInventoryFromNBT(Container inventory, CompoundTag tag, HolderLookup.Provider provider) {
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.create();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            items.add(ItemStack.EMPTY);
        }
        net.minecraft.world.ContainerHelper.loadAllItems(tag, items, provider);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            inventory.setItem(i, items.get(i));
        }
    }

    public static List<ItemStack> compactStackList(List<ItemStack> in) {
        com.skd.warhost.core.inventory.ItemQuantityMap map = new com.skd.warhost.core.inventory.ItemQuantityMap();
        for (ItemStack stack : in) {
            map.addCount(stack, stack.getCount());
        }
        return map.getItems();
    }

    public static void mergeItemStacks(List<ItemStack> stacks, List<ItemStack> stacksToMerge) {
        for (ItemStack stackToMerge : stacksToMerge) {
            if (stackToMerge.isEmpty()) {
                continue;
            }

            for (ItemStack stack : stacks) {
                if (stack.getCount() < stack.getMaxStackSize() && ItemStack.isSameItemSameComponents(stackToMerge, stack)) {
                    int count = Math.min(stack.getMaxStackSize() - stack.getCount(), stackToMerge.getCount());
                    stack.grow(count);
                    stackToMerge.shrink(count);
                    if (stackToMerge.isEmpty()) {
                        break;
                    }
                }
            }
            if (!stackToMerge.isEmpty()) {
                stacks.add(stackToMerge);
            }
        }
    }

    public static void dropItemsInWorld(Level world, Container inventory, BlockPos pos) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            dropItemInWorld(world, inventory.getItem(slot), pos);
        }
    }

    public static void dropItemsInWorld(Level world, IItemHandler handler, BlockPos pos) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            dropItemInWorld(world, handler.getStackInSlot(slot), pos);
        }
    }

    public static void dropItemsInWorld(Level world, IItemHandler handler, double x, double y, double z) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            dropItemInWorld(world, handler.getStackInSlot(slot), x, y, z);
        }
    }

    public static void dropItemsInWorld(Level world, List<ItemStack> stacks, BlockPos pos) {
        for (ItemStack stack : stacks) {
            dropItemInWorld(world, stack, pos);
        }
    }

    public static List<ItemStack> getItems(IItemHandler handler) {
        ObjectArrayList<ItemStack> ret = new ObjectArrayList<>();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack slotStack = handler.getStackInSlot(slot);
            if (!slotStack.isEmpty()) {
                ret.add(slotStack);
            }
        }
        return ret;
    }

    public static List<ItemStack> removeItems(List<ItemStack> stacks, List<ItemStack> stacksToRemove) {
        return stacks.stream().filter(s -> stacksToRemove.stream().noneMatch(r -> doItemStacksMatch(s, r)))
                .collect(Collectors.toCollection(ObjectArrayList::new));
    }

    public static List<ItemStack> removeItems(IItemHandler handler, List<ItemStack> stacks) {
        return removeItems(handler, stacks, false);
    }

    public static List<ItemStack> removeItems(IItemHandler handler, List<ItemStack> stacks, boolean simulate) {
        ObjectArrayList<ItemStack> extractedItems = new ObjectArrayList<>();
        if (simulate) {
            handler = cloneItemHandler(handler);
        }
        for (ItemStack stack : stacks) {
            ItemStack extracted = removeItem(handler, stack, false);
            if (!extracted.isEmpty()) {
                extractedItems.add(extracted);
            }
        }
        return extractedItems;
    }

    private static ItemStack removeItem(IItemHandler handler, ItemStack stack, boolean simulate) {
        ItemStack extracted = ItemStack.EMPTY;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack slotStack = handler.getStackInSlot(slot);
            if (doItemStacksMatchRelaxed(stack, slotStack)) {
                extracted = handler.extractItem(slot, stack.getCount(), simulate);
                if (extracted.getCount() == stack.getCount()) {
                    break;
                }
            }
        }
        return extracted;
    }

    public static ItemStack removeItem(List<ItemStack> stacks, Predicate<ItemStack> filter, int quantity) {
        return removeItem(stacks, filter, quantity, false);
    }

    public static ItemStack removeItem(List<ItemStack> stacks, Predicate<ItemStack> filter, int quantity, boolean simulate) {
        Iterator<ItemStack> it = simulate ? copyStacks(stacks).iterator() : stacks.iterator();

        ItemStack stackToReturn = ItemStack.EMPTY;
        int removed = 0;
        while (it.hasNext()) {
            ItemStack stack = it.next();

            if (filter.test(stack)) {
                if (stack.getMaxStackSize() < quantity) {
                    throw new UnsupportedOperationException("Not supported for quantity greater than max stack size");
                }

                int toRemove = Math.min(quantity - removed, stack.getCount());
                removed += toRemove;

                if (stackToReturn.isEmpty()) {
                    stackToReturn = stack.copy();
                }
                stack.shrink(toRemove);
                stackToReturn.setCount(removed);

                if (stack.isEmpty()) {
                    it.remove();
                }

                if (quantity - removed <= 0) {
                    return stackToReturn;
                }
            }
        }
        return stackToReturn;
    }

    public static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        return stacks.stream().map(ItemStack::copy).collect(Collectors.toCollection(ObjectArrayList::new));
    }

    public static boolean isInventory(BlockEntity tileEntity) {
        return tileEntity.getLevel() != null
                && HandlerLookup.get(tileEntity.getLevel(), tileEntity.getBlockPos(), null) != null;
    }

    public static void generateLootFor(Level world, IItemHandler inventory, RandomSource rng, int rolls) {
        generateLootFor(world, null, inventory, rng, net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON, rolls);
    }

    public static void generateLootFor(Level world, @Nullable Player player, IItemHandler inventory, RandomSource rng, ResourceKey<LootTable> lootTableName, int rolls) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        for (int i = 0; i < rolls; i++) {
            mergeItemStacks(loot, getLootStacks(world, player, rng, lootTableName));
        }

        List<Integer> randomSlots = getEmptySlotsRandomized(inventory, rng);
        shuffleItems(loot, randomSlots.size(), rng);

        for (ItemStack itemstack : loot) {
            if (randomSlots.isEmpty()) {
                com.mojang.logging.LogUtils.getLogger().warn("Tried to over-fill a container");
                return;
            }
            if (!itemstack.isEmpty()) {
                inventory.insertItem(randomSlots.remove(randomSlots.size() - 1), itemstack, false);
            }
        }
    }

    public static List<ItemStack> getLootStacks(Level world, @Nullable Player player, RandomSource rng, ResourceKey<LootTable> lootTableName) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return Collections.emptyList();
        }
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(lootTableName);
        LootParams.Builder builder = new LootParams.Builder(serverLevel);
        if (player != null) {
            builder.withLuck(player.getLuck());
            builder.withParameter(LootContextParams.THIS_ENTITY, player);
            builder.withParameter(LootContextParams.ORIGIN, player.position());
        }
        return lootTable.getRandomItems(builder.create(LootContextParamSets.CHEST), rng);
    }

    public static void emptyInventory(IItemHandler itemHandler) {
        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            itemHandler.extractItem(slot, itemHandler.getStackInSlot(slot).getCount(), false);
        }
    }

    @Nullable
    public static IItemHandler getItemHandlerFrom(BlockEntity provider, @Nullable net.minecraft.core.Direction side) {
        return provider.getLevel() == null ? null
                : HandlerLookup.get(provider.getLevel(), provider.getBlockPos(), side);
    }

    public static final class ComparatorItemHashEntry implements Comparator<com.skd.warhost.core.inventory.ItemHashEntry> {

        public enum SortType {
            QUANTITY("sort_type_quantity") {
                @Override
                public int compare(com.skd.warhost.core.inventory.ItemQuantityMap itemMap, com.skd.warhost.core.inventory.ItemHashEntry o1, com.skd.warhost.core.inventory.ItemHashEntry o2) {
                    int r = itemMap.getCount(o1) - itemMap.getCount(o2);
                    if (r == 0) {
                        return super.compare(itemMap, o1, o2);
                    }
                    return r;
                }
            }, NAME("sort_type_name") {
                @Override
                public int compare(com.skd.warhost.core.inventory.ItemQuantityMap itemMap, com.skd.warhost.core.inventory.ItemHashEntry o1, com.skd.warhost.core.inventory.ItemHashEntry o2) {
                    int r = o1.getItemStack().getHoverName().getString().compareTo(o2.getItemStack().getHoverName().getString());
                    if (r == 0) {
                        return super.compare(itemMap, o1, o2);
                    }
                    return r;
                }
            }, DAMAGE("sort_type_damage");

            public final String unlocalizedName;

            SortType(String unlocalizedName) {
                this.unlocalizedName = unlocalizedName;
            }

            public SortType next() {
                if (this == QUANTITY) {
                    return NAME;
                } else if (this == NAME) {
                    return DAMAGE;
                } else {
                    return QUANTITY;
                }
            }

            @Override
            public String toString() {
                return unlocalizedName;
            }

            public int compare(com.skd.warhost.core.inventory.ItemQuantityMap itemMap, com.skd.warhost.core.inventory.ItemHashEntry o1, com.skd.warhost.core.inventory.ItemHashEntry o2) {
                ItemStack stackA = o1.getItemStack();
                ItemStack stackB = o2.getItemStack();
                net.minecraft.resources.ResourceLocation idA = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stackA.getItem());
                net.minecraft.resources.ResourceLocation idB = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stackB.getItem());
                int itemComparison = idA.getNamespace().equals(idB.getNamespace())
                        ? idA.getPath().compareTo(idB.getPath())
                        : idA.getNamespace().compareTo(idB.getNamespace());
                if (itemComparison != 0) {
                    return itemComparison;
                }
                return Integer.compare(stackA.getComponents().hashCode(), stackB.getComponents().hashCode());
            }
        }

        public enum SortOrder {
            ASCENDING(-1), DESCENDING(1);

            SortOrder(int mult) {
                this.mult = mult;
            }

            final int mult;
        }

        private final com.skd.warhost.core.inventory.ItemQuantityMap itemMap;
        private SortOrder sortOrder;
        private SortType sortType;

        public ComparatorItemHashEntry(com.skd.warhost.core.inventory.ItemQuantityMap itemMap, SortType type, SortOrder order) {
            this.itemMap = itemMap;
            sortOrder = order;
            sortType = type;
        }

        public void setSortOrder(SortOrder order) {
            sortOrder = order;
        }

        public void setSortType(SortType type) {
            sortType = type;
        }

        @Override
        public int compare(com.skd.warhost.core.inventory.ItemHashEntry o1, com.skd.warhost.core.inventory.ItemHashEntry o2) {
            int result = sortType.compare(itemMap, o1, o2);
            if (result == 0) {
                return 0;
            }
            return (result > 0 ? 1 : -1) * sortOrder.mult;
        }
    }

    public static List<Integer> getEmptySlotsRandomized(IItemHandler inventory, RandomSource rand) {
        List<Integer> list = new java.util.ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); ++i) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                list.add(i);
            }
        }
        Collections.shuffle(list, new java.util.Random(rand.nextLong()));
        return list;
    }

    private static void shuffleItems(ObjectArrayList<ItemStack> stacks, int numberOfSlots, RandomSource rand) {
        numberOfSlots = numberOfSlots - stacks.size();
        int minSizeToSplit = 3;
        List<ItemStack> splittableStacks = stacks.stream().filter(s -> s.getCount() >= minSizeToSplit).collect(Collectors.toList());

        while (numberOfSlots > 0 && !splittableStacks.isEmpty()) {
            int slot = rand.nextInt(splittableStacks.size());
            ItemStack stack = splittableStacks.get(slot);

            int splitCount = Mth.nextInt(rand, 1, stack.getCount() / 2);
            ItemStack splitStack = stack.split(splitCount);

            if (stack.getCount() < minSizeToSplit) {
                splittableStacks.remove(slot);
            }
            if (splitStack.getCount() >= minSizeToSplit) {
                splittableStacks.add(splitStack);
            }
            stacks.add(splitStack);
            numberOfSlots--;
        }

        for (int i = stacks.size() - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            ItemStack tmp = stacks.get(i);
            stacks.set(i, stacks.get(j));
            stacks.set(j, tmp);
        }
    }

    public static void insertOrDropItem(IItemHandler handler, ItemStack stack, Level world, BlockPos pos) {
        ItemStack remaining = insertItem(handler, stack, false);
        if (!remaining.isEmpty()) {
            dropItemInWorld(world, remaining, pos);
        }
    }

    public static void insertOrDropItems(IItemHandler handler, List<ItemStack> stacks, Level world, BlockPos pos) {
        for (ItemStack stack : stacks) {
            insertOrDropItem(handler, stack, world, pos);
        }
    }

    public static List<ItemStack> toNonNullList(List<ItemStack> stacks) {
        ObjectArrayList<ItemStack> ret = new ObjectArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack == null) {
                throw new NullPointerException("stack");
            }
            ret.add(stack);
        }
        return ret;
    }

    public static Stream<ItemStack> stream(IItemHandler handler) {
        return StreamSupport.stream(getIterator(handler).spliterator(), false);
    }

    public static Iterable<ItemStack> getIterator(IItemHandler handler) {
        return () -> new Iterator<>() {
            private int currentSlot = 0;

            @Override
            public boolean hasNext() {
                return currentSlot < handler.getSlots();
            }

            @Override
            public ItemStack next() {
                if (currentSlot < 0 || currentSlot >= handler.getSlots()) {
                    throw new NoSuchElementException();
                }
                return handler.getStackInSlot(currentSlot++);
            }
        };
    }
}
