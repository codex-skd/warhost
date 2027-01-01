package com.skd.warhost.gametest;

import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.npc.crafting.AWNpcCrafting;
import com.skd.warhost.npc.crafting.OrderCopyingRecipe;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RecipesGameTest {
    private static final int[] SHOT_WEIGHTS = {5, 10, 15, 25};
    private static final int[] SHOT_NUGGETS = {3, 6, 13, 19};

    @GameTest(template = "warhost:empty")
    public static void smeltingRecipesHaveJsonResults(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        List<String> failures = new ArrayList<>();
        for (int i = 0; i < SHOT_WEIGHTS.length; i++) {
            int weight = SHOT_WEIGHTS[i];
            int expectedCount = SHOT_NUGGETS[i];
            ResourceLocation inputId = ResourceLocation.fromNamespaceAndPath("warhost", "ammo_iron_shot_" + weight);
            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath("warhost",
                    "ammo_iron_shot_" + weight + "_smelting");
            Item input = BuiltInRegistries.ITEM.get(inputId);
            if (input == Items.AIR) {
                failures.add("Missing input item " + inputId);
                continue;
            }
            var found = recipes.getRecipeFor(RecipeType.SMELTING,
                    new SingleRecipeInput(new ItemStack(input)), helper.getLevel());
            if (found.isEmpty()) {
                failures.add("No smelting recipe found for " + inputId);
                continue;
            }
            RecipeHolder<?> holder = found.get();
            if (!holder.id().equals(recipeId)) {
                failures.add("Input " + inputId + " resolved to recipe " + holder.id()
                        + " instead of " + recipeId);
            }
            ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
            if (!result.is(Items.IRON_NUGGET) || result.getCount() != expectedCount) {
                failures.add("Recipe " + recipeId + " produced " + result.getItem() + " x" + result.getCount()
                        + " instead of minecraft:iron_nugget x" + expectedCount);
            }
        }
        var wrongInput = recipes.getRecipeFor(RecipeType.SMELTING,
                new SingleRecipeInput(new ItemStack(Items.DIAMOND)), helper.getLevel());
        if (wrongInput.isPresent() && wrongInput.get().id().getNamespace().equals("warhost")
                && wrongInput.get().id().getPath().contains("ammo_iron_shot")) {
            failures.add("A diamond matched ammo smelting recipe " + wrongInput.get().id());
        }
        if (!failures.isEmpty()) {
            helper.fail("Smelting recipe checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void orderCopyRecipesWorkThroughVanillaCraftingLookup(GameTestHelper helper) {
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        Map<String, DeferredHolder<Item, ? extends Item>> orderItems = new LinkedHashMap<>();
        orderItems.put("combat", AWNPCItems.COMBAT_ORDER);
        orderItems.put("routing", AWNPCItems.ROUTING_ORDER);
        orderItems.put("upkeep", AWNPCItems.UPKEEP_ORDER);
        orderItems.put("work", AWNPCItems.WORK_ORDER);
        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, DeferredHolder<Item, ? extends Item>> entry : orderItems.entrySet()) {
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

    @GameTest(template = "warhost:empty")
    public static void everyWarhostRecipeJsonIsLoaded(GameTestHelper helper) {
        ResourceManager resourceManager = helper.getLevel().getServer().getResourceManager();
        Map<ResourceLocation, Resource> resources = resourceManager.listResources("recipe",
                location -> location.getNamespace().equals("warhost"));
        if (resources.isEmpty()) {
            helper.fail("No recipe JSON resources were found under data/warhost/recipe");
            return;
        }
        RecipeManager recipes = helper.getLevel().getRecipeManager();
        List<String> missing = new ArrayList<>();
        for (ResourceLocation id : resources.keySet()) {
            String path = id.getPath();
            ResourceLocation recipeId = id.withPath(path.substring("recipe/".length(), path.length() - ".json".length()));
            if (recipes.byKey(recipeId).isEmpty()) {
                missing.add(recipeId.toString());
            }
        }
        if (!missing.isEmpty()) {
            helper.fail("Recipe JSON files not loaded by the recipe manager: " + missing
                    + " (enumerated " + resources.size() + ")");
            return;
        }
        helper.succeed();
    }

    private static CompoundTag markerTag(String name) {
        CompoundTag tag = new CompoundTag();
        tag.putString("marker", name);
        return tag;
    }

    public RecipesGameTest() {
    }
}
