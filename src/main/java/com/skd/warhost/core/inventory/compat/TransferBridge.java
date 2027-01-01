package com.skd.warhost.core.inventory.compat;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public final class TransferBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    private TransferBridge() {
    }

    public static Storage<ItemVariant> asStorage(IItemHandler handler) {
        return new HandlerStorage(handler);
    }

    public static IItemHandler asHandler(Storage<ItemVariant> storage) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                int count = 0;
                for (StorageView<ItemVariant> ignored : storage) {
                    count++;
                }
                return storage.supportsInsertion() ? Math.max(count, 1) : count;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                StorageView<ItemVariant> view = viewAtOrNull(storage, slot);
                if (view == null) {
                    return ItemStack.EMPTY;
                }
                long amount = view.getAmount();
                return view.getResource().isBlank() || amount <= 0 ? ItemStack.EMPTY
                        : view.getResource().toStack((int) Math.min(amount, Integer.MAX_VALUE));
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                ItemVariant resource = ItemVariant.of(stack);
                long inserted;
                try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                    SlottedStorage<ItemVariant> slotted = slotted(storage);
                    if (slotted != null) {
                        if (slot < 0 || slot >= slotted.getSlotCount()) {
                            return stack;
                        }
                        inserted = slotted.getSlot(slot).insert(resource, stack.getCount(), transaction);
                    } else {
                        inserted = storage.insert(resource, stack.getCount(), transaction);
                    }
                    if (!simulate) {
                        transaction.commit();
                    }
                }
                return ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - (int) inserted);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (amount <= 0) {
                    return ItemStack.EMPTY;
                }
                StorageView<ItemVariant> view = viewAtOrNull(storage, slot);
                if (view == null) {
                    return ItemStack.EMPTY;
                }
                ItemVariant resource = view.getResource();
                if (resource.isBlank()) {
                    return ItemStack.EMPTY;
                }
                int toExtract = Math.min(amount, resource.toStack(1).getMaxStackSize());
                long extracted;
                try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                    extracted = view.extract(resource, toExtract, transaction);
                    if (!simulate) {
                        transaction.commit();
                    }
                }
                if (extracted <= 0) {
                    return ItemStack.EMPTY;
                }
                return ItemHandlerHelper.copyStackWithSize(resource.toStack(1),
                        (int) Math.min(extracted, Integer.MAX_VALUE));
            }

            @Override
            public int getSlotLimit(int slot) {
                StorageView<ItemVariant> view = viewAtOrNull(storage, slot);
                if (view == null) {
                    return 64;
                }
                return (int) Math.min(view.getCapacity(), Integer.MAX_VALUE);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (stack.isEmpty()) {
                    return true;
                }
                ItemVariant resource = ItemVariant.of(stack);
                try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                    SlottedStorage<ItemVariant> slotted = slotted(storage);
                    if (slotted != null) {
                        if (slot < 0 || slot >= slotted.getSlotCount()) {
                            return false;
                        }
                        return slotted.getSlot(slot).insert(resource, 1, transaction) > 0;
                    }
                    return storage.insert(resource, 1, transaction) > 0;
                }
            }
        };
    }

    @Nullable
    private static SlottedStorage<ItemVariant> slotted(Storage<ItemVariant> storage) {
        return storage instanceof SlottedStorage<?> ? (SlottedStorage<ItemVariant>) storage : null;
    }

    @Nullable
    private static StorageView<ItemVariant> viewAtOrNull(Storage<ItemVariant> storage, int slot) {
        if (slot < 0) {
            return null;
        }
        Iterator<StorageView<ItemVariant>> iterator = storage.iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            StorageView<ItemVariant> view = iterator.next();
            if (i == slot) {
                return view;
            }
        }
        return null;
    }

    private static final class HandlerStorage implements Storage<ItemVariant> {
        private final IItemHandler handler;
        private final HandlerParticipant participant;

        private HandlerStorage(IItemHandler handler) {
            this.handler = handler;
            this.participant = new HandlerParticipant(handler);
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0) {
                return 0;
            }
            long inserted = 0;
            for (int slot = 0; slot < handler.getSlots() && inserted < maxAmount; slot++) {
                inserted += new HandlerSlot(slot).insert(resource, maxAmount - inserted, transaction);
            }
            return inserted;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            if (resource.isBlank() || maxAmount <= 0) {
                return 0;
            }
            long extracted = 0;
            for (int slot = 0; slot < handler.getSlots() && extracted < maxAmount; slot++) {
                extracted += new HandlerSlot(slot).extract(resource, maxAmount - extracted, transaction);
            }
            return extracted;
        }

        @Override
        public Iterator<StorageView<ItemVariant>> iterator() {
            return new Iterator<>() {
                private int slot;

                @Override
                public boolean hasNext() {
                    return slot < handler.getSlots();
                }

                @Override
                public StorageView<ItemVariant> next() {
                    if (!hasNext()) {
                        throw new NoSuchElementException();
                    }
                    return new HandlerSlot(slot++);
                }
            };
        }

        private final class HandlerSlot implements Storage<ItemVariant>, StorageView<ItemVariant> {
            private final int slot;

            private HandlerSlot(int slot) {
                this.slot = slot;
            }

            @Override
            public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
                if (resource.isBlank() || maxAmount <= 0) {
                    return 0;
                }
                if (handler instanceof IItemHandlerModifiable) {
                    participant.updateSnapshots(transaction);
                    ItemStack input = resource.toStack((int) Math.min(maxAmount, Integer.MAX_VALUE));
                    ItemStack remainder = handler.insertItem(slot, input, false);
                    return input.getCount() - remainder.getCount();
                }

                PendingOperation pending = participant.pending.get(slot);
                if (pending != null && (!pending.insert() || !resource.equals(pending.variant()))) {
                    return 0;
                }
                long pendingCount = pending == null ? 0 : pending.count();
                long candidateLong = maxAmount > Integer.MAX_VALUE - pendingCount
                        ? Integer.MAX_VALUE : pendingCount + maxAmount;
                int candidate = (int) candidateLong;
                ItemStack input = resource.toStack(candidate);
                ItemStack remainder = handler.insertItem(slot, input, true);
                int accepted = Math.max(0, candidate - remainder.getCount() - (int) pendingCount);
                if (accepted <= 0) {
                    return 0;
                }
                participant.updateSnapshots(transaction);
                participant.pending.put(slot, new PendingOperation(true, resource, pendingCount + accepted));
                return accepted;
            }

            @Override
            public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
                if (resource.isBlank() || maxAmount <= 0) {
                    return 0;
                }
                if (handler instanceof IItemHandlerModifiable) {
                    if (!resource.matches(handler.getStackInSlot(slot))) {
                        return 0;
                    }
                    participant.updateSnapshots(transaction);
                    return handler.extractItem(slot, (int) Math.min(maxAmount, Integer.MAX_VALUE), false)
                            .getCount();
                }

                PendingOperation pending = participant.pending.get(slot);
                if (pending != null && (pending.insert() || !resource.equals(pending.variant()))) {
                    return 0;
                }
                if (!resource.matches(handler.getStackInSlot(slot))) {
                    return 0;
                }
                long pendingCount = pending == null ? 0 : pending.count();
                long candidateLong = maxAmount > Integer.MAX_VALUE - pendingCount
                        ? Integer.MAX_VALUE : pendingCount + maxAmount;
                int candidate = (int) candidateLong;
                ItemStack simulated = handler.extractItem(slot, candidate, true);
                int extracted = Math.max(0, simulated.getCount() - (int) pendingCount);
                if (extracted <= 0) {
                    return 0;
                }
                participant.updateSnapshots(transaction);
                participant.pending.put(slot, new PendingOperation(false, resource, pendingCount + extracted));
                return extracted;
            }

            @Override
            public Iterator<StorageView<ItemVariant>> iterator() {
                return List.<StorageView<ItemVariant>>of(this).iterator();
            }

            @Override
            public ItemVariant getResource() {
                if (handler instanceof IItemHandlerModifiable) {
                    ItemStack stack = handler.getStackInSlot(slot);
                    return stack.isEmpty() ? ItemVariant.blank() : ItemVariant.of(stack);
                }
                PendingOperation pending = participant.pending.get(slot);
                if (pending != null) {
                    return getAmount() <= 0 ? ItemVariant.blank() : pending.variant();
                }
                ItemStack stack = handler.getStackInSlot(slot);
                return stack.isEmpty() ? ItemVariant.blank() : ItemVariant.of(stack);
            }

            @Override
            public long getAmount() {
                if (handler instanceof IItemHandlerModifiable) {
                    return handler.getStackInSlot(slot).getCount();
                }
                long amount = handler.getStackInSlot(slot).getCount();
                PendingOperation pending = participant.pending.get(slot);
                if (pending != null) {
                    amount += pending.insert() ? pending.count() : -pending.count();
                }
                return Math.max(0, amount);
            }

            @Override
            public long getCapacity() {
                ItemVariant resource = getResource();
                int itemLimit = resource.isBlank() ? 64 : resource.toStack(1).getMaxStackSize();
                return Math.min(handler.getSlotLimit(slot), itemLimit);
            }

            @Override
            public boolean isResourceBlank() {
                return getResource().isBlank();
            }
        }
    }

    private record PendingOperation(boolean insert, ItemVariant variant, long count) {
    }

    private static final class HandlerParticipant extends SnapshotParticipant<HandlerSnapshot> {
        private final IItemHandler handler;
        private Map<Integer, PendingOperation> pending = new HashMap<>();

        private HandlerParticipant(IItemHandler handler) {
            this.handler = handler;
        }

        @Override
        protected HandlerSnapshot createSnapshot() {
            if (handler instanceof IItemHandlerModifiable) {
                return new HandlerSnapshot(true, copyHandlerStacks(handler), Map.of());
            }
            return new HandlerSnapshot(false, List.of(), Map.copyOf(pending));
        }

        @Override
        protected void readSnapshot(HandlerSnapshot snapshot) {
            if (snapshot.modifiable()) {
                IItemHandlerModifiable modifiable = (IItemHandlerModifiable) handler;
                for (int slot = 0; slot < snapshot.baseline().size(); slot++) {
                    modifiable.setStackInSlot(slot, snapshot.baseline().get(slot).copy());
                }
            } else {
                pending = new HashMap<>(snapshot.pending());
            }
        }

        @Override
        protected void onFinalCommit() {
            if (handler instanceof IItemHandlerModifiable) {
                return;
            }
            for (Map.Entry<Integer, PendingOperation> entry : pending.entrySet()) {
                int slot = entry.getKey();
                PendingOperation operation = entry.getValue();
                int count = (int) Math.min(operation.count(), Integer.MAX_VALUE);
                if (operation.insert()) {
                    ItemStack stack = operation.variant().toStack(count);
                    ItemStack remainder = handler.insertItem(slot, stack, false);
                    long real = stack.getCount() - remainder.getCount();
                    if (real != operation.count()) {
                        LOGGER.error("Item insert at slot {} inserted {} instead of pending {}",
                                slot, real, operation.count());
                    }
                } else {
                    ItemStack extracted = handler.extractItem(slot, count, false);
                    if (extracted.getCount() != operation.count()) {
                        LOGGER.error("Item extract at slot {} extracted {} instead of pending {}",
                                slot, extracted.getCount(), operation.count());
                    }
                }
            }
            pending.clear();
        }

        private static List<ItemStack> copyHandlerStacks(IItemHandler handler) {
            List<ItemStack> stacks = new ArrayList<>(handler.getSlots());
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                stacks.add(handler.getStackInSlot(slot).copy());
            }
            return stacks;
        }
    }

    private record HandlerSnapshot(boolean modifiable, List<ItemStack> baseline, Map<Integer, PendingOperation> pending) {
    }
}
