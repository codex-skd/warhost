package com.skd.warhost.gametest;

import com.skd.warhost.automation.container.ContainerWarehouseCraftingStation;
import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouse;
import com.skd.warhost.automation.worksite.TileAutoCrafting;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.event.compat.WarhostServerEvents;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.event.EventHandler;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownEntry;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.tile.TileProtectionFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ServerEventsGameTest {
    private static final Set<UUID> WATCHED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> CRAFTED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean CRAFT_REGISTERED = new AtomicBoolean();
    private static final AtomicBoolean CHUNK_WATCH_REGISTERED = new AtomicBoolean();

    @GameTest(template = "warhost:empty")
    public static void hostileSpawnsArePreventedInUnconqueredTowns(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos min = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos max = helper.absolutePos(new BlockPos(1, 4, 1));
        BlockPos inside = helper.absolutePos(new BlockPos(0, 2, 0));
        BlockPos outside = helper.absolutePos(new BlockPos(2, 2, 2));
        TownEntry entry = new TownEntry(new StructureBB(min, max), true);
        TownMap.get(level).setGenerated(entry);
        List<String> failures = new ArrayList<>();
        List<net.minecraft.world.entity.Entity> spawned = new ArrayList<>();
        try {
            Zombie blocked = EntityType.ZOMBIE.create(level);
            if (blocked == null) {
                helper.fail("Could not create zombie for town spawn test");
                return;
            }
            blocked.moveTo(inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
            boolean blockedAdded = level.addFreshEntity(blocked);
            if (blockedAdded || level.getEntity(blocked.getId()) != null) {
                failures.add("Hostile zombie inside town was accepted: addFreshEntity=" + blockedAdded
                        + ", presentInLevel=" + (level.getEntity(blocked.getId()) != null));
            }
            spawned.add(blocked);

            Zombie outsideZombie = EntityType.ZOMBIE.create(level);
            outsideZombie.moveTo(outside.getX() + 0.5D, outside.getY(), outside.getZ() + 0.5D);
            boolean outsideAdded = level.addFreshEntity(outsideZombie);
            if (!outsideAdded) {
                failures.add("Zombie outside town was rejected (expected accepted)");
            }
            spawned.add(outsideZombie);

            Zombie tagged = EntityType.ZOMBIE.create(level);
            tagged.addTag(EventHandler.NO_SPAWN_PREVENTION_TAG);
            tagged.moveTo(inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
            boolean taggedAdded = level.addFreshEntity(tagged);
            if (!taggedAdded) {
                failures.add("Zombie tagged " + EventHandler.NO_SPAWN_PREVENTION_TAG
                        + " inside town was rejected (expected accepted)");
            }
            spawned.add(tagged);

            Cow cow = EntityType.COW.create(level);
            if (cow == null) {
                failures.add("Could not create cow");
            } else {
                cow.moveTo(inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
                boolean cowAdded = level.addFreshEntity(cow);
                if (!cowAdded) {
                    failures.add("Cow inside town was rejected (expected accepted)");
                }
                spawned.add(cow);
            }

            entry.setConquered();
            Zombie afterConquest = EntityType.ZOMBIE.create(level);
            afterConquest.moveTo(inside.getX() + 0.5D, inside.getY(), inside.getZ() + 0.5D);
            boolean afterAdded = level.addFreshEntity(afterConquest);
            if (!afterAdded) {
                failures.add("Zombie inside town was still rejected after marking town conquered");
            }
            spawned.add(afterConquest);
        } finally {
            entry.setConquered();
            for (net.minecraft.world.entity.Entity entity : spawned) {
                entity.discard();
            }
        }
        if (!failures.isEmpty()) {
            helper.fail("Town hostile spawn prevention checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void protectedChestRefusesUseAndFactionNpcBlocksAccess(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos min = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos max = helper.absolutePos(new BlockPos(1, 4, 1));
        BlockPos chestPos = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos flagPos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos outsideChestPos = helper.absolutePos(new BlockPos(2, 1, 2));
        TestPlayers playerTest = TestPlayers.create(level, chestPos.getX() + 0.5D, chestPos.getY() + 1.0D,
                chestPos.getZ() + 0.5D);
        NpcFaction npc = null;
        StructureEntry entry = null;
        StructureEntry npcEntry = null;
        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
            level.setBlock(outsideChestPos, Blocks.CHEST.defaultBlockState(), 3);
            StructureMap structureMap = StructureMap.get(level);
            StructureBB bb = new StructureBB(min, max);
            entry = new StructureEntry(bb, "test_protected_chest", 0, min.getX() >> 4, min.getZ() >> 4);
            structureMap.setGeneratedAt(level, min.getX(), min.getZ(), entry, false);
            level.setBlock(flagPos, Registration.PROTECTION_FLAG.get().defaultBlockState(), 3);
            BlockEntity flagBe = level.getBlockEntity(flagPos);
            if (!(flagBe instanceof TileProtectionFlag flag)) {
                helper.fail("Protection flag block entity missing at " + flagPos);
                return;
            }
            setFlagOwner(flag, "OtherOwner", UUID.randomUUID());
            entry.setProtectionFlagPos(flagPos);
            ServerPlayer player = playerTest.player();
            if (!flag.shouldProtectAgainst(player)) {
                failures.add("Protection flag shouldProtectAgainst(player) was false; expected true");
            }
            player.invulnerableTime = 0;
            player.setYRot(0.0F);
            InteractionResult insideResult = player.gameMode.useItemOn(player, level, ItemStack.EMPTY,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(chestPos), Direction.UP, chestPos, false));
            if (insideResult != InteractionResult.FAIL) {
                failures.add("Using protected chest returned " + insideResult + " instead of FAIL");
            }
            if (player.containerMenu != player.inventoryMenu) {
                failures.add("Using protected chest opened menu " + player.containerMenu.getClass().getName()
                        + " instead of keeping the inventory menu");
            }
            InteractionResult outsideResult = player.gameMode.useItemOn(player, level, ItemStack.EMPTY,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(outsideChestPos), Direction.UP,
                            outsideChestPos, false));
            if (outsideResult == InteractionResult.FAIL) {
                failures.add("Using the same chest outside the structure returned FAIL");
            }
            if (player.containerMenu == player.inventoryMenu) {
                failures.add("Using the same chest outside the structure did not open a container menu");
            }
            player.closeContainer();

            level.setBlock(flagPos, Blocks.AIR.defaultBlockState(), 3);
            entry.setConquered();
            StructureEntry second = new StructureEntry(bb, "test_protected_chest_npc", 0,
                    min.getX() >> 4, min.getZ() >> 4);
            npcEntry = second;
            structureMap.setGeneratedAt(level, min.getX(), min.getZ(), second, false);

            NpcBase created = AWNPCEntities.NPC_FACTION_SOLDIER.get().create(level);
            if (!(created instanceof NpcFaction factionNpc)) {
                failures.add("Could not create a non-passive faction NPC");
            } else {
                npc = factionNpc;
                npc.setFactionNameAndDefaults("empire");
                npc.setNoAi(true);
                npc.setNoGravity(true);
                npc.moveTo(flagPos.getX() + 0.5D, flagPos.getY(), flagPos.getZ() + 0.5D);
                level.addFreshEntity(npc);
            }
            InteractionResult npcResult = player.gameMode.useItemOn(player, level, ItemStack.EMPTY,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(chestPos), Direction.UP, chestPos, false));
            if (npcResult != InteractionResult.FAIL) {
                failures.add("Chest use with a non-passive faction NPC inside returned " + npcResult
                        + " instead of FAIL");
            }
            if (player.containerMenu != player.inventoryMenu) {
                failures.add("Chest use with faction NPC inside opened a menu instead of keeping inventory");
            }
            if (npc == null || !npc.hasEffect(MobEffects.GLOWING)) {
                failures.add("Non-passive faction NPC did not get GLOWING; hasEffect="
                        + (npc != null && npc.hasEffect(MobEffects.GLOWING)));
            }
        } finally {
            if (entry != null) {
                entry.setConquered();
            }
            if (npcEntry != null) {
                npcEntry.setConquered();
            }
            if (npc != null) {
                npc.discard();
            }
            playerTest.remove();
            clearChest(level, chestPos);
            clearChest(level, outsideChestPos);
            level.setBlock(chestPos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(outsideChestPos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(flagPos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Protected chest checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void protectedStructureSlowsBreakingProgress(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos min = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos max = helper.absolutePos(new BlockPos(1, 4, 1));
        BlockPos insidePos = helper.absolutePos(new BlockPos(0, 1, 0));
        BlockPos flagPos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos outsidePos = helper.absolutePos(new BlockPos(2, 1, 2));
        TestPlayers playerTest = TestPlayers.create(level, insidePos.getX() + 0.5D, insidePos.getY() + 1.0D,
                insidePos.getZ() + 0.5D);
        StructureEntry entry = null;
        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(insidePos, Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(outsidePos, Blocks.STONE.defaultBlockState(), 3);
            StructureBB bb = new StructureBB(min, max);
            entry = new StructureEntry(bb, "test_break_speed", 0, min.getX() >> 4, min.getZ() >> 4);
            StructureMap.get(level).setGeneratedAt(level, min.getX(), min.getZ(), entry, false);
            level.setBlock(flagPos, Registration.PROTECTION_FLAG.get().defaultBlockState(), 3);
            BlockEntity flagBe = level.getBlockEntity(flagPos);
            if (!(flagBe instanceof TileProtectionFlag flag)) {
                helper.fail("Protection flag block entity missing at " + flagPos);
                return;
            }
            setFlagOwner(flag, "OtherOwner", UUID.randomUUID());
            entry.setProtectionFlagPos(flagPos);
            ServerPlayer player = playerTest.player();
            if (!flag.shouldProtectAgainst(player)) {
                failures.add("Protection flag shouldProtectAgainst(player) was false; expected true");
            }
            BlockState insideState = level.getBlockState(insidePos);
            BlockState outsideState = level.getBlockState(outsidePos);
            float insideProgress = insideState.getDestroyProgress(player, level, insidePos);
            float outsideProgress = outsideState.getDestroyProgress(player, level, outsidePos);
            if (outsideProgress <= 0.0F) {
                failures.add("Outside control destroy progress was " + outsideProgress + " (expected > 0)");
            }
            float expected = outsideProgress * 0.01F;
            if (Math.abs(insideProgress - expected) > 0.00001F) {
                failures.add("Inside destroy progress was " + insideProgress + " instead of 0.01 * outside ("
                        + expected + " from outside " + outsideProgress + ")");
            }
        } finally {
            if (entry != null) {
                entry.setConquered();
            }
            playerTest.remove();
            level.setBlock(insidePos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(outsidePos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(flagPos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!failures.isEmpty()) {
            helper.fail("Break speed protection checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void scytheHarvestsPlantsAroundBrokenCrop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos center = helper.absolutePos(new BlockPos(1, 2, 1));
        List<BlockPos> inside = List.of(
                center,
                center.offset(1, 0, 0),
                center.offset(-1, 0, 0),
                center.offset(0, 0, 1),
                center.offset(0, 0, -1),
                center.offset(2, 0, 0));
        BlockPos outside = center.offset(3, 0, 0);
        TestPlayers playerTest = TestPlayers.create(level, center.getX() + 0.5D, center.getY() + 1.0D,
                center.getZ() + 0.5D);
        List<String> failures = new ArrayList<>();
        try {
            plantPatch(level, inside, outside);
            ServerPlayer player = playerTest.player();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AWNPCItems.SCYTHE.get()));
            player.gameMode.destroyBlock(center);
            for (BlockPos pos : inside) {
                if (!level.getBlockState(pos).isAir()) {
                    failures.add("Scythe did not harvest crop at " + pos + " (in radius); state="
                            + level.getBlockState(pos));
                }
            }
            if (!level.getBlockState(outside).is(Blocks.WHEAT)) {
                failures.add("Scythe harvested crop at " + outside + " outside the radius; state="
                        + level.getBlockState(outside));
            }

            clearPatch(level, inside, outside, center);
            plantPatch(level, inside, outside);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            player.gameMode.destroyBlock(center);
            if (!level.getBlockState(center).isAir()) {
                failures.add("Breaking with a non-scythe did not remove the target crop at " + center);
            }
            for (BlockPos pos : inside) {
                if (pos.equals(center)) {
                    continue;
                }
                if (!level.getBlockState(pos).is(Blocks.WHEAT)) {
                    failures.add("Breaking with a non-scythe changed crop at " + pos + "; state="
                            + level.getBlockState(pos));
                }
            }
            if (!level.getBlockState(outside).is(Blocks.WHEAT)) {
                failures.add("Breaking with a non-scythe changed outside crop at " + outside);
            }
        } finally {
            playerTest.remove();
            clearPatch(level, inside, outside, center);
        }
        if (!failures.isEmpty()) {
            helper.fail("Scythe harvest checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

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
                        failures.add("Taking a vanilla crafting result did not fire ITEM_CRAFTED");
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
                        + " planks instead of 4 or did not fire ITEM_CRAFTED");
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
            WarhostServerEvents.ITEM_CRAFTED.register((crafter, stack) -> CRAFTED_PLAYERS.add(crafter.getUUID()));
        }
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

    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void chunkWatchFiresForPlayerReceivingChunks(GameTestHelper helper) {
        ensureChunkWatchListener();
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers test = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        UUID uuid = test.player().getUUID();
        helper.runAfterDelay(20, () -> {
            boolean watched;
            try {
                watched = WATCHED_PLAYERS.contains(uuid);
            } finally {
                test.remove();
                WATCHED_PLAYERS.remove(uuid);
            }
            if (!watched) {
                helper.fail("CHUNK_WATCH did not fire for player " + uuid
                        + " that joined at the test area (watched players=" + WATCHED_PLAYERS + ")");
                return;
            }
            helper.succeed();
        });
    }

    private static void ensureChunkWatchListener() {
        if (CHUNK_WATCH_REGISTERED.compareAndSet(false, true)) {
            WarhostServerEvents.CHUNK_WATCH.register((player, chunk, level) -> WATCHED_PLAYERS.add(player.getUUID()));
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

    private static void plantPatch(ServerLevel level, List<BlockPos> inside, BlockPos outside) {
        List<BlockPos> all = new ArrayList<>(inside);
        all.add(outside);
        for (BlockPos pos : all) {
            level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 3);
            level.setBlock(pos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7), 3);
        }
    }

    private static void clearPatch(ServerLevel level, List<BlockPos> inside, BlockPos outside, BlockPos center) {
        List<BlockPos> all = new ArrayList<>(inside);
        all.add(outside);
        for (BlockPos pos : all) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 3);
        }
        discardItemEntities(level, center, 4.0D);
    }

    private static void setFlagOwner(TileProtectionFlag flag, String name, UUID uuid) {
        try {
            java.lang.reflect.Field ownerField = TileProtectionFlag.class.getDeclaredField("owner");
            ownerField.setAccessible(true);
            ownerField.set(flag, new Owner(name, uuid));
            flag.setChanged();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not set protection flag owner: " + e, e);
        }
    }

    private static void clearChest(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof net.minecraft.world.Container container) {
            container.clearContent();
        }
    }

    public ServerEventsGameTest() {
    }
}
