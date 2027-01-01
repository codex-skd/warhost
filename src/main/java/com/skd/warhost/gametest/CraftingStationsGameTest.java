package com.skd.warhost.gametest;

import com.skd.warhost.automation.container.ContainerWarehouseCraftingStation;
import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouse;
import com.skd.warhost.automation.worksite.TileAutoCrafting;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.npc.crafting.AWNpcCrafting;
import com.skd.warhost.npc.crafting.OrderCopyingRecipe;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.tile.TileProtectionFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** Crafting stations must charge for what they make; order copying, first-craft manual and flag claiming. */
@GameTestHolder("warhost")
public final class CraftingStationsGameTest {
    private static final Set<UUID> CRAFTED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean CRAFT_REGISTERED = new AtomicBoolean();

    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void manualGivenOnlyOnFirstWarhostCraft(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos tablePos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers firstTest = TestPlayers.create(level, tablePos.getX() + 0.5D, tablePos.getY() + 1.0D,
                tablePos.getZ() + 0.5D);
        TestPlayers vanillaTest = TestPlayers.create(level, tablePos.getX() + 0.5D, tablePos.getY() + 1.0D,
                tablePos.getZ() + 0.5D);
        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(tablePos, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
            ServerPlayer player = firstTest.player();
            InteractionResult openResult = player.gameMode.useItemOn(player, level, ItemStack.EMPTY,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(tablePos), Direction.UP, tablePos, false));
            if (!(player.containerMenu instanceof CraftingMenu menu)) {
                helper.fail("Crafting table did not open CraftingMenu; result=" + openResult + ", menu="
                        + player.containerMenu);
                return;
            }
            putCraftingOrders(menu);
            ItemStack firstResult = menu.getSlot(0).getItem().copy();
            if (firstResult.isEmpty() || !ResourceLocation.fromNamespaceAndPath("warhost", "combat_order")
                    .equals(BuiltInRegistriesItemId(firstResult))) {
                var byKey = level.getRecipeManager().byKey(
                        ResourceLocation.fromNamespaceAndPath("warhost", "combat_order_copy"));
                failures.add("Crafting two combat orders produced " + firstResult
                        + " instead of a warhost:combat_order (combat_order_copy byKey="
                        + byKey.map(h -> String.valueOf(h.value().getType())).orElse("absent") + ")");
            } else {
                takeCraftingResult(menu, player);
                int manualsAfterFirst = countManuals(level, player, tablePos);
                if (manualsAfterFirst != 1) {
                    failures.add("First warhost craft produced " + manualsAfterFirst
                            + " manuals (expected exactly 1)");
                }
                clearCraftingGrid(menu);
                putCraftingOrders(menu);
                if (menu.getSlot(0).getItem().isEmpty()) {
                    failures.add("Second craft had no result in the crafting result slot");
                } else {
                    takeCraftingResult(menu, player);
                    int manualsAfterSecond = countManuals(level, player, tablePos);
                    if (manualsAfterSecond != 1) {
                        failures.add("Second warhost craft produced total " + manualsAfterSecond
                                + " manuals (expected still 1)");
                    }
                }
            }
            player.closeContainer();

            // The first player's manual lies in the same spot.
            discardItemEntities(level, tablePos, 4.0D);
            ServerPlayer vanillaPlayer = vanillaTest.player();
            InteractionResult vanillaOpen = vanillaPlayer.gameMode.useItemOn(vanillaPlayer, level, ItemStack.EMPTY,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(tablePos), Direction.UP, tablePos, false));
            if (!(vanillaPlayer.containerMenu instanceof CraftingMenu vanillaMenu)) {
                failures.add("Crafting table did not open CraftingMenu for vanilla craft test; result="
                        + vanillaOpen + ", menu=" + vanillaPlayer.containerMenu);
            } else {
                vanillaMenu.getSlot(1).set(new ItemStack(Items.OAK_LOG));
                vanillaMenu.slotsChanged(vanillaMenu.getSlot(1).container);
                ItemStack vanillaResult = vanillaMenu.getSlot(0).getItem().copy();
                if (vanillaResult.isEmpty() || !vanillaResult.is(Items.OAK_PLANKS)) {
                    failures.add("Vanilla oak log craft result was " + vanillaResult + " instead of oak planks");
                } else {
                    registerCraftListener();
                    takeCraftingResult(vanillaMenu, vanillaPlayer);
                    if (!CRAFTED_PLAYERS.remove(vanillaPlayer.getUUID())) {
                        failures.add("Taking a vanilla crafting result did not fire ItemCraftedEvent");
                    }
                    int manuals = countManuals(level, vanillaPlayer, tablePos);
                    if (manuals != 0) {
                        failures.add("Vanilla craft gave " + manuals + " manuals (expected 0)");
                    }
                }
                vanillaPlayer.closeContainer();
            }
        } catch (Exception e) {
            failures.add("Manual craft test threw " + e);
        } finally {
            clearPlayersInventory(firstTest.player());
            clearPlayersInventory(vanillaTest.player());
            discardItemEntities(level, tablePos, 4.0D);
            firstTest.remove();
            vanillaTest.remove();
            level.setBlock(tablePos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("First-craft manual checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void orderCopyRecipesWorkThroughVanillaCraftingLookup(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        Map<String, RegistryObject<? extends Item>> orderItems = new LinkedHashMap<>();
        orderItems.put("combat", AWNPCItems.COMBAT_ORDER);
        orderItems.put("routing", AWNPCItems.ROUTING_ORDER);
        orderItems.put("upkeep", AWNPCItems.UPKEEP_ORDER);
        orderItems.put("work", AWNPCItems.WORK_ORDER);
        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, RegistryObject<? extends Item>> entry : orderItems.entrySet()) {
            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath("warhost", entry.getKey() + "_order_copy");
            Item orderItem = entry.getValue().get();
            ItemStack blank = new ItemStack(orderItem);
            ItemStack filled = new ItemStack(orderItem);
            filled.set(DataComponents.CUSTOM_NAME, Component.literal("Filled " + entry.getKey()));
            NpcItemStackNbt.putSubTag(filled, "testMarker", markerTag(entry.getKey()));
            CraftingInput input = CraftingInput.of(2, 1, List.of(filled, blank));

            var found = recipes.getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
            if (found.isEmpty()) {
                Optional<RecipeHolder<?>> byKey = recipes.byKey(recipeId);
                String typeDescription = byKey.map(h -> String.valueOf(h.value().getType())).orElse("absent");
                failures.add("Recipe " + recipeId + " not found via RecipeType.CRAFTING (byKey type="
                        + typeDescription + ", customType=" + AWNpcCrafting.TYPE.get() + ")");
            } else if (!found.get().id().equals(recipeId)) {
                failures.add("Filled+blank " + entry.getKey() + " order resolved to " + found.get().id()
                        + " instead of " + recipeId);
            } else {
                RecipeHolder<?> holder = found.get();
                if (!(holder.value() instanceof OrderCopyingRecipe recipe)) {
                    failures.add("Recipe " + recipeId + " resolved to " + holder.value().getClass()
                            + " instead of OrderCopyingRecipe");
                } else {
                    ItemStack assembled = recipe.assemble(input, registries);
                    ItemStack expected = filled.copyWithCount(2);
                    if (assembled.getCount() != 2 || !ItemStack.isSameItemSameComponents(assembled, expected)) {
                        failures.add("Recipe " + recipeId + " assembled " + assembled + " instead of " + expected);
                    }
                    List<ItemStack> remaining = recipe.getRemainingItems(input);
                    for (ItemStack stack : remaining) {
                        if (!stack.isEmpty()) {
                            failures.add("Recipe " + recipeId + " left remaining item " + stack);
                        }
                    }
                }
            }

            Optional<RecipeHolder<?>> byKey = recipes.byKey(recipeId);
            if (byKey.isPresent() && byKey.get().value() instanceof OrderCopyingRecipe recipe) {
                CraftingInput twoBlank = CraftingInput.of(2, 1,
                        List.of(new ItemStack(orderItem), new ItemStack(orderItem)));
                if (!recipe.matches(twoBlank, helper.getLevel())) {
                    failures.add("OrderCopyingRecipe " + recipeId
                            + " rejected two blank orders although the class consumes two non-empty orders");
                }
            } else {
                failures.add("Recipe " + recipeId + " is missing or not an OrderCopyingRecipe");
            }
        }
        ItemStack combat = new ItemStack(AWNPCItems.COMBAT_ORDER.get());
        ItemStack work = new ItemStack(AWNPCItems.WORK_ORDER.get());
        CraftingInput mismatched = CraftingInput.of(2, 1, List.of(combat, work));
        var mismatchedResult = recipes.getRecipeFor(RecipeType.CRAFTING, mismatched,
                helper.getLevel());
        if (mismatchedResult.isPresent() && mismatchedResult.get().value() instanceof OrderCopyingRecipe) {
            failures.add("Mismatched combat+work orders matched " + mismatchedResult.get().id());
        }
        var combatCopy = recipes.byKey(ResourceLocation.fromNamespaceAndPath("warhost", "combat_order_copy"));
        if (combatCopy.isPresent() && combatCopy.get().value() instanceof OrderCopyingRecipe recipe
                && recipe.matches(mismatched, helper.getLevel())) {
            failures.add("OrderCopyingRecipe combat_order_copy matched mismatched combat+work orders");
        }
        if (!failures.isEmpty()) {
            helper.fail("Order copy recipe checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    /** The mod's own recipes only exist in the engineering station, so it must report crafts too. */
    @GameTest(template = "warhost:empty")
    public static void engineeringStationGivesManualOnFirstCraft(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        List<String> failures = new ArrayList<>();
        TestPlayers test = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        ServerPlayer player = test.player();
        try {
            ContainerEngineeringStation menu = openEngineeringStation(helper, player, pos);
            List<Slot> grid = menu.containerCrafting.getCraftingMatrixSlots();
            for (int craft = 1; craft <= 2; craft++) {
                grid.get(0).set(new ItemStack(AWNPCItems.COMBAT_ORDER.get()));
                grid.get(1).set(new ItemStack(AWNPCItems.COMBAT_ORDER.get()));
                menu.clicked(0, 0, ClickType.PICKUP, player);
                int manuals = countManuals(level, player, pos);
                if (!menu.getCarried().is(AWNPCItems.COMBAT_ORDER.get()) || manuals != 1) {
                    failures.add("craft " + craft + ": expected orders and 1 manual, got " + menu.getCarried() + " and "
                            + manuals + " manuals");
                }
                menu.setCarried(ItemStack.EMPTY);
                grid.forEach(slot -> slot.set(ItemStack.EMPTY));
            }
            // Orders do not stack, so the station refuses to shift-click them: use planks for that path.
            registerCraftListener();
            CRAFTED_PLAYERS.remove(player.getUUID());
            grid.get(0).set(new ItemStack(Items.OAK_LOG));
            menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            if (player.getInventory().countItem(Items.OAK_PLANKS) != 4 || !CRAFTED_PLAYERS.remove(player.getUUID())) {
                failures.add("shift-click gave " + player.getInventory().countItem(Items.OAK_PLANKS)
                        + " planks instead of 4 or did not fire ItemCraftedEvent");
            }
        } finally {
            closeEngineeringStation(test, level, pos);
        }
        if (!failures.isEmpty()) {
            helper.fail("Engineering station first-craft checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    /** Ingredients come from the station's storage; without them there, the grid itself is used up. */
    @GameTest(template = "warhost:empty")
    public static void craftingStationsUseUpIngredients(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        List<String> failures = new ArrayList<>();
        TestPlayers test = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            ContainerEngineeringStation menu = openEngineeringStation(helper, test.player(), pos);
            List<Slot> grid = menu.containerCrafting.getCraftingMatrixSlots();
            grid.get(0).set(new ItemStack(Items.OAK_LOG));
            menu.tileEntity.extraSlots.setStackInSlot(0, new ItemStack(Items.OAK_LOG));
            for (int craft = 1; craft <= 2; craft++) {
                menu.setCarried(ItemStack.EMPTY);
                menu.clicked(0, 0, ClickType.PICKUP, test.player());
                int stored = menu.tileEntity.extraSlots.getStackInSlot(0).getCount();
                int inGrid = grid.get(0).getItem().getCount();
                if (menu.getCarried().getCount() != 4 || stored != 0 || inGrid != 2 - craft) {
                    failures.add("engineering station craft " + craft + ": expected 4 planks, 0 logs stored and "
                            + (2 - craft) + " in the grid, got " + menu.getCarried() + ", " + stored + " and " + inGrid);
                }
            }
            menu.setCarried(ItemStack.EMPTY);
            // Sticks need two planks: a single stored one must stay there and the grid pays.
            grid.get(0).set(new ItemStack(Items.OAK_PLANKS));
            grid.get(3).set(new ItemStack(Items.OAK_PLANKS));
            menu.tileEntity.extraSlots.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS));
            menu.clicked(0, 0, ClickType.PICKUP, test.player());
            if (!menu.getCarried().is(Items.STICK) || menu.tileEntity.extraSlots.getStackInSlot(0).getCount() != 1
                    || !grid.get(0).getItem().isEmpty() || !grid.get(3).getItem().isEmpty()) {
                failures.add("engineering station with half the planks stored: got " + menu.getCarried() + ", stored "
                        + menu.tileEntity.extraSlots.getStackInSlot(0) + ", grid " + grid.get(0).getItem() + " and "
                        + grid.get(3).getItem());
            }
            menu.setCarried(ItemStack.EMPTY);
            menu.tileEntity.extraSlots.setStackInSlot(0, ItemStack.EMPTY);
            // The empty bottle must stay in the corner the honey was in.
            grid.get(8).set(new ItemStack(Items.HONEY_BOTTLE));
            menu.clicked(0, 0, ClickType.PICKUP, test.player());
            if (!menu.getCarried().is(Items.SUGAR) || !grid.get(8).getItem().is(Items.GLASS_BOTTLE)) {
                failures.add("honey in the last slot gave " + menu.getCarried() + " and left " + grid.get(8).getItem());
            }
            menu.setCarried(ItemStack.EMPTY);
        } finally {
            closeEngineeringStation(test, level, pos);
        }
        try {
            level.setBlock(pos, AWAutomationBlocks.AUTO_CRAFTING.get().defaultBlockState(), 3);
            TileAutoCrafting auto = (TileAutoCrafting) level.getBlockEntity(pos);
            auto.craftingRecipeMemory.craftMatrix.setItem(0, new ItemStack(Items.OAK_LOG));
            auto.craftingRecipeMemory.setRecipe(AWCraftingManager.findMatchingRecipe(level,
                    NonNullList.of(ItemStack.EMPTY, new ItemStack(Items.OAK_LOG)), new ItemStack(Items.OAK_PLANKS)));
            if (auto.tryCraftItem()) {
                failures.add("auto crafting made planks without any log");
            }
            auto.resourceInventory.setStackInSlot(0, new ItemStack(Items.OAK_LOG));
            if (!auto.tryCraftItem() || !auto.resourceInventory.getStackInSlot(0).isEmpty()) {
                failures.add("auto crafting did not turn its only log into planks; log slot="
                        + auto.resourceInventory.getStackInSlot(0));
            }
            auto.craftingRecipeMemory.craftMatrix.setItem(0, new ItemStack(Items.OAK_PLANKS));
            auto.craftingRecipeMemory.craftMatrix.setItem(3, new ItemStack(Items.OAK_PLANKS));
            auto.craftingRecipeMemory.setRecipe(AWCraftingManager.findMatchingRecipe(level,
                    NonNullList.of(ItemStack.EMPTY, new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY, ItemStack.EMPTY,
                            new ItemStack(Items.OAK_PLANKS)), new ItemStack(Items.STICK)));
            auto.resourceInventory.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS));
            if (auto.tryCraftItem() || auto.resourceInventory.getStackInSlot(0).getCount() != 1) {
                failures.add("auto crafting used a single plank for sticks");
            }
            auto.resourceInventory.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 2));
            if (!auto.tryCraftItem() || !auto.resourceInventory.getStackInSlot(0).isEmpty()) {
                failures.add("auto crafting did not turn two planks into sticks");
            }
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            discardItemEntities(level, pos, 4.0D);
        }
        if (!failures.isEmpty()) {
            helper.fail("Ingredient use checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    /** Same rule for the station that draws from the warehouse below it. */
    @GameTest(template = "warhost:empty")
    public static void warehouseCraftingStationUsesUpIngredients(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos stationPos = pos.above();
        List<String> failures = new ArrayList<>();
        TestPlayers test = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 2.0D, pos.getZ() + 0.5D);
        ServerPlayer player = test.player();
        try {
            level.setBlock(pos, AWAutomationBlocks.WAREHOUSE_CONTROL.get().defaultBlockState(), 3);
            level.setBlock(pos.east(), AWAutomationBlocks.WAREHOUSE_STORAGE.get().defaultBlockState(), 3);
            level.setBlock(stationPos, AWAutomationBlocks.WAREHOUSE_CRAFTING.get().defaultBlockState(), 3);
            TileWarehouse warehouse = (TileWarehouse) level.getBlockEntity(pos);
            warehouse.tick();
            ItemStack log = new ItemStack(Items.OAK_LOG);
            if (!warehouse.tryAdd(log.copy()).isEmpty()) {
                throw new IllegalStateException("Warehouse did not store the log");
            }
            AWAutomationMenus.openWarehouseCrafting(player, stationPos);
            if (!(player.containerMenu instanceof ContainerWarehouseCraftingStation menu)) {
                throw new IllegalStateException("Warehouse crafting station opened " + player.containerMenu);
            }
            Slot gridSlot = menu.containerCrafting.getCraftingMatrixSlots().get(0);
            gridSlot.set(log.copy());
            for (int craft = 1; craft <= 2; craft++) {
                menu.setCarried(ItemStack.EMPTY);
                menu.clicked(0, 0, ClickType.PICKUP, player);
                if (menu.getCarried().getCount() != 4 || warehouse.getCountOf(log) != 0
                        || gridSlot.getItem().getCount() != 2 - craft) {
                    failures.add("craft " + craft + ": expected 4 planks, 0 logs stored and " + (2 - craft)
                            + " in the grid, got " + menu.getCarried() + ", " + warehouse.getCountOf(log) + " and "
                            + gridSlot.getItem().getCount());
                }
            }
            menu.setCarried(ItemStack.EMPTY);
            gridSlot.set(log.copy());
            menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            if (player.getInventory().countItem(Items.OAK_PLANKS) != 4 || !gridSlot.getItem().isEmpty()) {
                failures.add("shift-click with one log gave " + player.getInventory().countItem(Items.OAK_PLANKS)
                        + " planks and left " + gridSlot.getItem());
            }
        } finally {
            player.closeContainer();
            clearPlayersInventory(player);
            test.remove();
            for (BlockPos used : List.of(stationPos, pos.east(), pos)) {
                level.setBlock(used, Blocks.AIR.defaultBlockState(), 3);
            }
            discardItemEntities(level, pos, 4.0D);
        }
        if (!failures.isEmpty()) {
            helper.fail("Warehouse crafting checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void unownedFlagCanBeClaimedOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos min = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos flagPos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers ownerTest = TestPlayers.create(level, flagPos.getX() + 0.5D, flagPos.getY(), flagPos.getZ() + 1.5D);
        TestPlayers otherTest = TestPlayers.create(level, flagPos.getX() + 0.5D, flagPos.getY(), flagPos.getZ() + 1.5D);
        ServerPlayer owner = ownerTest.player();
        ServerPlayer other = otherTest.player();
        StructureEntry entry = new StructureEntry(new StructureBB(min, helper.absolutePos(new BlockPos(2, 4, 2))),
                "test_flag_claim", 0, min.getX() >> 4, min.getZ() >> 4);
        List<String> failures = new ArrayList<>();
        try {
            StructureMap.get(level).setGeneratedAt(level, min.getX(), min.getZ(), entry, false);
            level.setBlock(flagPos, Registration.PROTECTION_FLAG.get().defaultBlockState(), 3);
            TileProtectionFlag flag = (TileProtectionFlag) level.getBlockEntity(flagPos);
            if (flag.isPlayerOwned() || flag.shouldProtectAgainst(owner)) {
                failures.add("a new flag already has an owner");
            }
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(flagPos), Direction.UP, flagPos, false);
            owner.gameMode.useItemOn(owner, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            other.gameMode.useItemOn(other, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            TileProtectionFlag reloaded = new TileProtectionFlag(flagPos, flag.getBlockState());
            reloaded.loadWithComponents(flag.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
            for (TileProtectionFlag checked : List.of(flag, reloaded)) {
                String label = checked == flag ? "claimed flag" : "claimed flag after save and load";
                if (!checked.isPlayerOwned() || checked.shouldProtectAgainst(owner)
                        || !checked.shouldProtectAgainst(other)) {
                    failures.add(label + ": owned=" + checked.isPlayerOwned() + ", protects against owner="
                            + checked.shouldProtectAgainst(owner) + ", against the other player="
                            + checked.shouldProtectAgainst(other) + " (expected true, false, true)");
                }
            }
            if (!flagPos.equals(entry.getProtectionFlagPos())) {
                failures.add("structure flag position is " + entry.getProtectionFlagPos() + " instead of " + flagPos);
            }
        } finally {
            entry.setConquered();
            ownerTest.remove();
            otherTest.remove();
            level.setBlock(flagPos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Flag claim checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    private static ContainerEngineeringStation openEngineeringStation(GameTestHelper helper, ServerPlayer player,
                                                                     BlockPos pos) {
        ServerLevel level = helper.getLevel();
        level.setBlock(pos, Registration.ENGINEERING_STATION.get().defaultBlockState(), 3);
        player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        if (!(player.containerMenu instanceof ContainerEngineeringStation menu)) {
            throw new IllegalStateException("Engineering station opened " + player.containerMenu);
        }
        return menu;
    }

    private static void closeEngineeringStation(TestPlayers test, ServerLevel level, BlockPos pos) {
        test.player().closeContainer();
        clearPlayersInventory(test.player());
        test.remove();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        discardItemEntities(level, pos, 4.0D);
    }

    private static void registerCraftListener() {
        if (CRAFT_REGISTERED.compareAndSet(false, true)) {
            MinecraftForge.EVENT_BUS.addListener((PlayerEvent.ItemCraftedEvent event) -> CRAFTED_PLAYERS.add(event.getEntity().getUUID()));
        }
    }

    private static ResourceLocation BuiltInRegistriesItemId(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private static void putCraftingOrders(CraftingMenu menu) {
        menu.getSlot(1).set(new ItemStack(AWNPCItems.COMBAT_ORDER.get()));
        menu.getSlot(2).set(new ItemStack(AWNPCItems.COMBAT_ORDER.get()));
        menu.slotsChanged(menu.getSlot(1).container);
    }

    private static void clearCraftingGrid(CraftingMenu menu) {
        for (int i = 1; i <= 9; i++) {
            menu.getSlot(i).set(ItemStack.EMPTY);
        }
        menu.slotsChanged(menu.getSlot(1).container);
    }

    private static void takeCraftingResult(CraftingMenu menu, ServerPlayer player) {
        net.minecraft.world.inventory.Slot resultSlot = menu.getSlot(0);
        int count = resultSlot.getItem().getCount();
        ItemStack removed = resultSlot.remove(count);
        resultSlot.onTake(player, removed);
    }

    private static int countManuals(ServerLevel level, ServerPlayer player, BlockPos center) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(Registration.MANUAL.get())) {
                count += stack.getCount();
            }
        }
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(Vec3.atCenterOf(center), 10, 10, 10))) {
            if (item.getItem().is(Registration.MANUAL.get())) {
                count += item.getItem().getCount();
            }
        }
        return count;
    }

    private static void clearPlayersInventory(ServerPlayer player) {
        player.getInventory().clearContent();
    }

    private static void discardItemEntities(ServerLevel level, BlockPos center, double radius) {
        AABB box = new AABB(center).inflate(radius);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            item.discard();
        }
    }

    private static CompoundTag markerTag(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("marker", name);
        return tag;
    }

    /** Two shots in a real furnace, with an empty output and with one that has no room for a whole result. */
    @GameTest(template = "warhost:empty", timeoutTicks = 600)
    public static void furnaceGivesTheWholeResultCount(GameTestHelper helper) {
        AbstractFurnaceBlockEntity empty = placeFurnace(helper, new BlockPos(0, 1, 0), ItemStack.EMPTY);
        AbstractFurnaceBlockEntity nearlyFull = placeFurnace(helper, new BlockPos(2, 1, 2),
                new ItemStack(Items.IRON_NUGGET, 62));
        helper.runAfterDelay(450, () -> {
            String state = "empty: in " + empty.getItem(0) + " out " + empty.getItem(2)
                    + "; nearly full: in " + nearlyFull.getItem(0) + " out " + nearlyFull.getItem(2);
            if (!empty.getItem(0).isEmpty() || empty.getItem(2).getCount() != 6
                    || nearlyFull.getItem(0).getCount() != 2 || nearlyFull.getItem(2).getCount() != 62) {
                helper.fail("Expected 0 in / 6 out and 2 in / 62 out, got " + state);
                return;
            }
            helper.succeed();
        });
    }

    private static AbstractFurnaceBlockEntity placeFurnace(GameTestHelper helper, BlockPos pos, ItemStack output) {
        helper.setBlock(pos, Blocks.FURNACE);
        AbstractFurnaceBlockEntity furnace = helper.getBlockEntity(pos);
        furnace.setItem(2, output);
        furnace.setItem(1, new ItemStack(Items.COAL));
        furnace.setItem(0, new ItemStack(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("warhost", "ammo_iron_shot_5")), 2));
        return furnace;
    }

    private CraftingStationsGameTest() {
    }
}
