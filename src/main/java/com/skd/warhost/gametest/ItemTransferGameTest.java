package com.skd.warhost.gametest;

import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.tile.TileMailbox;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseInterface;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseStorage;
import com.skd.warhost.core.init.AWCoreBlocks;
import com.skd.warhost.core.inventory.compat.BlockHandlers;
import com.skd.warhost.core.inventory.compat.HandlerLookup;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import com.skd.warhost.core.tile.TileResearchStation;
import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.tile.TileTownHall;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ItemTransferGameTest {
    private interface RealInventory {
        int count(ItemStack filter);

        void clear();
    }

    private static final class InventoryCase {
        final String name;
        final Block block;
        final Direction side;
        final boolean acceptsExtraction;

        InventoryCase(String name, Block block, Direction side, boolean acceptsExtraction) {
            this.name = name;
            this.block = block;
            this.side = side;
            this.acceptsExtraction = acceptsExtraction;
        }
    }

    @GameTest(template = "warhost:empty")
    public static void itemStorageLookupMatchesRegisteredProviders(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        List<Block> blocks = List.of(
                AWAutomationBlocks.WAREHOUSE_STORAGE.get(),
                AWAutomationBlocks.WAREHOUSE_INTERFACE.get(),
                AWAutomationBlocks.MAILBOX.get(),
                AWCoreBlocks.RESEARCH_STATION.get(),
                AWNPCBlocks.TOWN_HALL.get());
        List<String> failures = new ArrayList<>();
        try {
            for (Block block : blocks) {
                if (!level.setBlock(pos, block.defaultBlockState(), 3)) {
                    failures.add("Could not place " + block);
                    continue;
                }
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity == null) {
                    failures.add("No block entity created for " + block);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    continue;
                }
                int nonNull = 0;
                try {
                    for (int i = -1; i < Direction.values().length; i++) {
                        Direction side = i < 0 ? null : Direction.values()[i];
                        boolean expected = providerHandler(blockEntity, side) != null;
                        boolean actual = ItemStorage.SIDED.find(level, pos, side) != null;
                        if (actual) {
                            nonNull++;
                        }
                        if (expected != actual) {
                            failures.add(block + " side=" + side + ": provider handler=" + expected
                                    + " but ItemStorage.SIDED.find=" + actual);
                        }
                    }
                } catch (Exception e) {
                    failures.add(block + " provider inspection failed: " + e);
                }
                if (nonNull == 0) {
                    failures.add(block + " had no side where ItemStorage.SIDED.find returned a storage");
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Item storage lookup checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void insertAndExtractThroughFabricStorage(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        List<InventoryCase> cases = List.of(
                new InventoryCase("warehouse storage", AWAutomationBlocks.WAREHOUSE_STORAGE.get(), null, false),
                new InventoryCase("warehouse interface", AWAutomationBlocks.WAREHOUSE_INTERFACE.get(), null, true),
                new InventoryCase("mailbox", AWAutomationBlocks.MAILBOX.get(), Direction.UP, true),
                new InventoryCase("research station", AWCoreBlocks.RESEARCH_STATION.get(), null, true),
                new InventoryCase("town hall", AWNPCBlocks.TOWN_HALL.get(), null, true));
        List<String> failures = new ArrayList<>();
        try {
            for (InventoryCase testCase : cases) {
                RealInventory real = null;
                try {
                    level.setBlock(pos, testCase.block.defaultBlockState(), 3);
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    real = realInventory(blockEntity);
                    Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, testCase.side);
                    if (storage == null) {
                        failures.add(testCase.name + ": storage lookup returned null");
                        continue;
                    }
                    ItemStack stack = new ItemStack(Items.IRON_INGOT, 10);
                    ItemVariant variant = ItemVariant.of(stack);
                    long inserted;
                    try (Transaction transaction = Transaction.openOuter()) {
                        inserted = storage.insert(variant, 10L, transaction);
                        transaction.commit();
                    }
                    if (inserted != 10L) {
                        failures.add(testCase.name + ": inserted " + inserted + " instead of 10");
                    }
                    int afterInsert = real.count(stack);
                    if (afterInsert != 10) {
                        failures.add(testCase.name + ": real inventory has " + afterInsert + " instead of 10");
                    }
                    long extracted;
                    try (Transaction transaction = Transaction.openOuter()) {
                        extracted = storage.extract(variant, 4L, transaction);
                        transaction.commit();
                    }
                    int afterExtract = real.count(stack);
                    if (testCase.acceptsExtraction) {
                        if (extracted != 4L) {
                            failures.add(testCase.name + ": extracted " + extracted + " instead of 4");
                        }
                        if (afterExtract != 6) {
                            failures.add(testCase.name + ": after extracting 4 the inventory has " + afterExtract
                                    + " instead of 6 (before " + afterInsert + ")");
                        }
                    } else {
                        if (extracted != 0L) {
                            failures.add(testCase.name + ": extraction by design refuses items but returned "
                                    + extracted);
                        }
                        if (afterExtract != afterInsert) {
                            failures.add(testCase.name + ": refused extraction still changed inventory from "
                                    + afterInsert + " to " + afterExtract);
                        }
                    }
                } catch (Exception e) {
                    failures.add(testCase.name + " threw " + e);
                } finally {
                    if (real != null) {
                        real.clear();
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Fabric storage transfer checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void abortedAndNestedTransactionsAreAtomic(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        ItemStackHandlerHandler holder = new ItemStackHandlerHandler();
        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(pos, AWAutomationBlocks.WAREHOUSE_INTERFACE.get().defaultBlockState(), 3);
            TileWarehouseInterface tile = (TileWarehouseInterface) level.getBlockEntity(pos);
            if (tile == null) {
                helper.fail("Warehouse interface block entity was missing");
                return;
            }
            holder.tile = tile;
            ItemStackHandler inventory = tile.getInventory();
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, null);
            if (storage == null) {
                helper.fail("Warehouse interface storage lookup returned null");
                return;
            }
            Component customName = Component.literal("Transaction Name");
            ItemStack untouched = new ItemStack(Items.GOLD_INGOT, 2);
            untouched.set(DataComponents.CUSTOM_NAME, Component.literal("Untouched Gold"));
            inventory.setStackInSlot(0, untouched);
            ItemStack namedStack = new ItemStack(Items.IRON_INGOT, 5);
            namedStack.set(DataComponents.CUSTOM_NAME, customName);
            ItemVariant namedVariant = ItemVariant.of(namedStack);
            try (Transaction transaction = Transaction.openOuter()) {
                storage.insert(namedVariant, 5L, transaction);
            }
            if (countItem(inventory, Items.IRON_INGOT) != 0) {
                failures.add("Aborted insert changed the real inventory: "
                        + countItem(inventory, Items.IRON_INGOT) + " iron ingots present");
            }
            ItemStack preserved = inventory.getStackInSlot(0);
            if (preserved.getCount() != 2 || !ItemStack.isSameItemSameComponents(preserved, untouched)) {
                failures.add("Aborted insert changed existing stack: count=" + preserved.getCount()
                        + ", components=" + preserved.getComponents());
            }
            inventory.setStackInSlot(0, ItemStack.EMPTY);

            ItemStack existing = new ItemStack(Items.IRON_INGOT, 3);
            existing.set(DataComponents.CUSTOM_NAME, customName);
            inventory.setStackInSlot(0, existing);
            long extracted;
            try (Transaction transaction = Transaction.openOuter()) {
                extracted = storage.extract(ItemVariant.of(existing), 3L, transaction);
            }
            ItemStack afterAbort = inventory.getStackInSlot(0);
            if (extracted != 3L) {
                failures.add("Aborted extract reported " + extracted + " extracted instead of 3");
            }
            if (afterAbort.getCount() != 3 || !ItemStack.isSameItemSameComponents(afterAbort, existing)) {
                failures.add("Aborted extract changed stack: count=" + afterAbort.getCount()
                        + ", components=" + afterAbort.getComponents() + ", expected count=3 and "
                        + existing.getComponents());
            }
            inventory.setStackInSlot(0, ItemStack.EMPTY);

            ItemVariant iron = ItemVariant.of(new ItemStack(Items.IRON_INGOT));
            ItemVariant gold = ItemVariant.of(new ItemStack(Items.GOLD_INGOT));
            try (Transaction outer = Transaction.openOuter()) {
                storage.insert(iron, 3L, outer);
                try (Transaction inner = Transaction.openNested(outer)) {
                    storage.insert(gold, 4L, inner);
                }
                outer.commit();
            }
            if (countItem(inventory, Items.IRON_INGOT) != 3) {
                failures.add("Outer committed insert stored " + countItem(inventory, Items.IRON_INGOT)
                        + " iron ingots instead of 3");
            }
            if (countItem(inventory, Items.GOLD_INGOT) != 0) {
                failures.add("Nested aborted insert stored " + countItem(inventory, Items.GOLD_INGOT)
                        + " gold ingots instead of 0");
            }
        } catch (Exception e) {
            failures.add("Transaction test threw " + e);
        } finally {
            if (holder.tile != null) {
                clearHandler(holder.tile.getInventory());
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Abort/nested transaction checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void storageUtilAndHandlerLookupBridgePreserveTotals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos chestPos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos warhostPos = helper.absolutePos(new BlockPos(2, 1, 1));
        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            level.setBlock(warhostPos, AWAutomationBlocks.WAREHOUSE_INTERFACE.get().defaultBlockState(), 3);
            BlockEntity chestBe = level.getBlockEntity(chestPos);
            BlockEntity warhostBe = level.getBlockEntity(warhostPos);
            if (!(chestBe instanceof Container chest) || !(warhostBe instanceof TileWarehouseInterface tile)) {
                helper.fail("Could not create chest and warehouse interface block entities");
                return;
            }
            chest.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
            chest.setItem(1, new ItemStack(Items.IRON_INGOT, 36));
            chest.setChanged();
            Storage<ItemVariant> chestStorage = ItemStorage.SIDED.find(level, chestPos, Direction.UP);
            Storage<ItemVariant> warhostStorage = ItemStorage.SIDED.find(level, warhostPos, null);
            if (chestStorage == null || warhostStorage == null) {
                helper.fail("Storage lookup failed: chest=" + chestStorage + ", warhost=" + warhostStorage);
                return;
            }
            long movedIn;
            try (Transaction transaction = Transaction.openOuter()) {
                movedIn = StorageUtil.move(chestStorage, warhostStorage,
                        variant -> !variant.isBlank() && variant.toStack(1).is(Items.IRON_INGOT), 100L, transaction);
                transaction.commit();
            }
            int chestAfterIn = countContainer(chest, Items.IRON_INGOT);
            int warhostAfterIn = countItem(tile.getInventory(), Items.IRON_INGOT);
            if (movedIn != 100L || chestAfterIn != 0 || warhostAfterIn != 100) {
                failures.add("StorageUtil.move chest->warhost: moved=" + movedIn + ", chest=" + chestAfterIn
                        + ", warhost=" + warhostAfterIn + " (expected moved=100, chest=0, warhost=100)");
            }
            long movedBack;
            try (Transaction transaction = Transaction.openOuter()) {
                movedBack = StorageUtil.move(warhostStorage, chestStorage,
                        variant -> !variant.isBlank() && variant.toStack(1).is(Items.IRON_INGOT), 70L, transaction);
                transaction.commit();
            }
            int chestAfterBack = countContainer(chest, Items.IRON_INGOT);
            int warhostAfterBack = countItem(tile.getInventory(), Items.IRON_INGOT);
            if (movedBack != 70L || chestAfterBack + warhostAfterBack != 100) {
                failures.add("StorageUtil.move warhost->chest: moved=" + movedBack + ", chest=" + chestAfterBack
                        + ", warhost=" + warhostAfterBack + " (expected moved=70, total=100)");
            }

            chest.clearContent();
            IItemHandler bridge = HandlerLookup.get(level, chestPos, Direction.UP);
            if (bridge == null) {
                failures.add("HandlerLookup.get on a vanilla chest returned null");
            } else {
                int diamondsBefore = countContainer(chest, Items.DIAMOND);
                ItemStack diamondStack = new ItemStack(Items.DIAMOND, 12);
                bridge.insertItem(0, diamondStack, true);
                if (countContainer(chest, Items.DIAMOND) != diamondsBefore) {
                    failures.add("HandlerLookup insert simulate=true changed chest diamond count from "
                            + diamondsBefore + " to " + countContainer(chest, Items.DIAMOND));
                }
                bridge.insertItem(0, diamondStack, false);
                int afterInsert = countContainer(chest, Items.DIAMOND);
                if (afterInsert != diamondsBefore + 12) {
                    failures.add("HandlerLookup insert simulate=false left " + afterInsert
                            + " diamonds instead of " + (diamondsBefore + 12));
                }
                bridge.extractItem(0, 5, true);
                if (countContainer(chest, Items.DIAMOND) != afterInsert) {
                    failures.add("HandlerLookup extract simulate=true changed chest count from " + afterInsert
                            + " to " + countContainer(chest, Items.DIAMOND));
                }
                ItemStack extracted = bridge.extractItem(0, 5, false);
                if (extracted.getCount() != 5 || countContainer(chest, Items.DIAMOND) != afterInsert - 5) {
                    failures.add("HandlerLookup extract simulate=false returned " + extracted.getCount()
                            + " and left " + countContainer(chest, Items.DIAMOND) + " diamonds instead of "
                            + (afterInsert - 5));
                }
            }
            chest.clearContent();
            clearHandler(tile.getInventory());
        } finally {
            BlockEntity chestBe = level.getBlockEntity(chestPos);
            if (chestBe instanceof Container chest) {
                chest.clearContent();
            }
            BlockEntity warhostBe = level.getBlockEntity(warhostPos);
            if (warhostBe instanceof TileWarehouseInterface tile) {
                clearHandler(tile.getInventory());
            }
            level.setBlock(chestPos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(warhostPos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("StorageUtil/HandlerLookup bridge checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void vanillaHopperPushesIntoWarhostInventory(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos hopperPos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockPos interfacePos = hopperPos.below();
        boolean[] scheduled = {false};
        try {
            level.setBlock(interfacePos, AWAutomationBlocks.WAREHOUSE_INTERFACE.get().defaultBlockState(), 3);
            level.setBlock(hopperPos, Blocks.HOPPER.defaultBlockState(), 3);
            BlockEntity hopperBe = level.getBlockEntity(hopperPos);
            if (!(hopperBe instanceof HopperBlockEntity hopper)) {
                helper.fail("Could not place hopper at " + hopperPos);
                return;
            }
            hopper.setItem(0, new ItemStack(Items.IRON_INGOT, 1));
            hopper.setChanged();
            BlockEntity warhostBe = level.getBlockEntity(interfacePos);
            if (!(warhostBe instanceof TileWarehouseInterface tile)) {
                helper.fail("Warehouse interface block entity missing below hopper");
                return;
            }
            helper.runAfterDelay(40, () -> {
                try {
                    int count = countItem(tile.getInventory(), Items.IRON_INGOT);
                    if (count != 1) {
                        helper.fail("Hopper did not move 1 iron ingot into warehouse interface; real count="
                                + count + " (expected 1)");
                        return;
                    }
                } finally {
                    level.setBlock(hopperPos, Blocks.AIR.defaultBlockState(), 3);
                    hopper.clearContent();
                    clearHandler(tile.getInventory());
                    level.setBlock(interfacePos, Blocks.AIR.defaultBlockState(), 3);
                }
                helper.succeed();
            });
            scheduled[0] = true;
        } finally {
            if (!scheduled[0]) {
                level.setBlock(hopperPos, Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(interfacePos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static Object providerHandler(BlockEntity blockEntity, Direction side) throws Exception {
        Class<?> handlers = Class.forName("com.skd.warhost.core.inventory.compat.BlockHandlers");
        Field providersField = handlers.getDeclaredField("PROVIDERS");
        providersField.setAccessible(true);
        Map<?, ?> providers = (Map<?, ?>) providersField.get(null);
        Object provider = providers.get(blockEntity.getType());
        if (provider == null) {
            throw new IllegalStateException("No provider registered for " + blockEntity.getType());
        }
        Class<?> providerInterface = Class.forName("com.skd.warhost.core.inventory.compat.BlockHandlers$Provider");
        Method get = providerInterface.getDeclaredMethod("get", BlockEntity.class, Direction.class);
        get.setAccessible(true);
        return get.invoke(provider, blockEntity, side);
    }

    private static RealInventory realInventory(BlockEntity blockEntity) {
        if (blockEntity instanceof TileWarehouseStorage tile) {
            return new RealInventory() {
                @Override
                public int count(ItemStack filter) {
                    return tile.getQuantityStored(filter);
                }

                @Override
                public void clear() {
                    ItemStack probe = new ItemStack(filterItem(tile));
                    int left = tile.getQuantityStored(probe);
                    if (left > 0) {
                        tile.extractItem(probe, left);
                    }
                }
            };
        }
        if (blockEntity instanceof TileWarehouseInterface tile) {
            return handlerInventory(tile.getInventory());
        }
        if (blockEntity instanceof TileMailbox tile) {
            return handlerInventory(tile.sendInventory);
        }
        if (blockEntity instanceof TileResearchStation tile) {
            return handlerInventory(tile.resourceInventory);
        }
        if (blockEntity instanceof TileTownHall tile) {
            return handlerInventory(tile.getInventory());
        }
        throw new IllegalArgumentException("Unsupported inventory block entity " + blockEntity);
    }

    private static Item filterItem(TileWarehouseStorage tile) {
        return Items.IRON_INGOT;
    }

    private static RealInventory handlerInventory(ItemStackHandler handler) {
        return new RealInventory() {
            @Override
            public int count(ItemStack filter) {
                return countItem(handler, filter.getItem());
            }

            @Override
            public void clear() {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    handler.setStackInSlot(slot, ItemStack.EMPTY);
                }
            }
        };
    }

    private static void clearHandler(ItemStackHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            handler.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    private static int countItem(IItemHandler handler, Item filter) {
        int count = 0;
        ItemStack pattern = new ItemStack(filter);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, pattern)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int countContainer(Container container, Item filter) {
        int count = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.is(filter)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static final class ItemStackHandlerHandler {
        TileWarehouseInterface tile;
    }

    public ItemTransferGameTest() {
    }
}
