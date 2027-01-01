package com.skd.warhost.core.crafting;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.crafting.wrappers.NoRecipeWrapper;
import com.skd.warhost.core.crafting.wrappers.RegularCraftingWrapper;
import com.skd.warhost.core.crafting.wrappers.ResearchCraftingWrapper;
import com.skd.warhost.core.research.ResearchTracker;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.TriFunction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class AWCraftingManager {
    private static final Map<ResourceLocation, ResearchRecipeBase> RESEARCH_RECIPES = new LinkedHashMap<>();

    private AWCraftingManager() {
    }

    public static void init() {
        // Static initialization hook kept from 1.12.
    }

    public static void clearRecipes() {
        RESEARCH_RECIPES.clear();
    }

    public static void addResearchRecipe(ResourceLocation id, ResearchRecipeBase recipe) {
        recipe.setRegistryName(id);
        RESEARCH_RECIPES.put(id, recipe);
    }

    public static java.util.Collection<ResearchRecipeBase> getRecipes() {
        return RESEARCH_RECIPES.values();
    }

    public static List<ICraftingRecipe> findMatchingRecipes(CraftingInput inventory, Level world, String playerName) {
        List<ICraftingRecipe> recipes = findMatchingResearchRecipes(inventory, world, playerName, true);
        recipes.addAll(findMatchingRegularRecipes(inventory, world));
        return recipes;
    }

    private static List<ICraftingRecipe> findMatchingResearchRecipes(CraftingInput inventory, @Nullable Level world, String playerName, boolean checkPlayerResearch) {
        List<ICraftingRecipe> ret = new ArrayList<>();
        if (world == null) {
            return ret;
        }
        for (ResearchRecipeBase recipe : RESEARCH_RECIPES.values()) {
            if (recipe.isValid() && recipe.matches(inventory) && (!checkPlayerResearch || canPlayerCraft(recipe, world, playerName))) {
                ret.add(new ResearchCraftingWrapper(recipe));
            }
        }
        return ret;
    }

    private static List<ICraftingRecipe> findMatchingRegularRecipes(CraftingInput inventory, @Nullable Level world) {
        List<ICraftingRecipe> ret = new ArrayList<>();
        if (world == null) {
            return ret;
        }
        for (RecipeHolder<CraftingRecipe> recipe : world.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (recipe.value().matches(inventory, world)) {
                ret.add(new RegularCraftingWrapper(recipe));
            }
        }
        return ret;
    }

    private static List<ICraftingRecipe> findMatchingRecipesNoResearchCheck(CraftingInput inventory, Level world) {
        List<ICraftingRecipe> recipes = findMatchingResearchRecipes(inventory, world, "", false);
        recipes.addAll(findMatchingRegularRecipes(inventory, world));
        return recipes;
    }

    public static boolean canPlayerCraft(Level world, String playerName, String research) {
        return ResearchTracker.INSTANCE.hasPlayerCompleted(world, playerName, research);
    }

    private static boolean canPlayerCraft(ResearchRecipeBase recipe, Level world, String playerName) {
        return !Config.USE_RESEARCH_SYSTEM.get() || canPlayerCraft(world, playerName, recipe.getResearch());
    }

    public static ICraftingRecipe getRecipe(RecipeResourceLocation recipe) {
        switch (recipe.getRecipeType()) {
            case REGULAR:
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    Optional<RecipeHolder<?>> holder = server.getRecipeManager().byKey(recipe.getResourceLocation());
                    if (holder.isPresent() && holder.get().value() instanceof CraftingRecipe crafting) {
                        return new RegularCraftingWrapper(new RecipeHolder<>(holder.get().id(), crafting));
                    }
                }
                return NoRecipeWrapper.INSTANCE;
            case RESEARCH:
                ResearchRecipeBase resRecipe = RESEARCH_RECIPES.get(recipe.getResourceLocation());
                return resRecipe != null ? new ResearchCraftingWrapper(resRecipe) : NoRecipeWrapper.INSTANCE;
            default:
                return NoRecipeWrapper.INSTANCE;
        }
    }

    public static CraftingInput fillCraftingMatrixFromInventory(List<ItemStack> resources) {
        List<ItemStack> items = new ArrayList<>(resources);
        while (items.size() < 9) {
            items.add(ItemStack.EMPTY);
        }
        return CraftingInput.of(3, 3, items);
    }

    public static ICraftingRecipe findMatchingRecipe(Level world, NonNullList<ItemStack> inputs, ItemStack result) {
        CraftingInput inv = fillCraftingMatrixFromInventory(inputs);
        List<ICraftingRecipe> recipes = findMatchingRecipesNoResearchCheck(inv, world);
        if (recipes.isEmpty()) {
            return NoRecipeWrapper.INSTANCE;
        }
        if (recipes.size() == 1) {
            return recipes.get(0);
        }
        return recipes.stream().filter(r -> recipeResultsEqual(result, r, inv)).findFirst().orElse(recipes.get(0));
    }

    private static boolean recipeResultsEqual(ItemStack result, ICraftingRecipe r, CraftingInput inv) {
        ItemStack otherResult = r.getCraftingResult(inv);
        return !otherResult.isEmpty() && ItemStack.isSameItemSameComponents(otherResult, result);
    }

    public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, IItemHandler inventory) {
        return getRecipeInventoryMatch(recipe, NonNullList.create(), inventory);
    }

    public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, IItemHandler inventory) {
        return getRecipeInventoryMatch(recipe, exactStacks, s -> InventoryTools.hasCountOrMore(inventory, s), inventory);
    }

    public static NonNullList<ItemStack> getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks,
                                                                 Function<ItemStack, Boolean> hasCountOrMore, IItemHandler inventory) {
        return getRecipeInventoryMatch(recipe, exactStacks, hasCountOrMore, inventory,
                () -> NonNullList.withSize(9, ItemStack.EMPTY),
                (list, slot, stack) -> {
                    if (slot >= 0 && slot < list.size()) {
                        list.set(slot, stack);
                    }
                    return list;
                },
                // Empty list = not craftable; callers take any other list as paid for.
                (list, in) -> NonNullList.create());
    }

    public static <T> T getRecipeInventoryMatch(ICraftingRecipe recipe, IItemHandler inventory, Supplier<T> initialize,
                                                TriFunction<T, Integer, ItemStack, T> onMatch, BiFunction<T, Ingredient, T> onFail) {
        return getRecipeInventoryMatch(recipe, NonNullList.create(), s -> InventoryTools.hasCountOrMore(inventory, s), inventory, initialize, onMatch, onFail);
    }

    private static <T> T getRecipeInventoryMatch(ICraftingRecipe recipe, List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore,
                                                 IItemHandler inventory, Supplier<T> initialize, TriFunction<T, Integer, ItemStack, T> onMatch,
                                                 BiFunction<T, Ingredient, T> onFail) {
        T ret = initialize.get();
        if (!recipe.isValid()) {
            return onFail.apply(ret, Ingredient.EMPTY);
        }
        Map<Integer, IngredientMatchData> ingredientsData = getIngredientData(recipe.getIngredientCounts());
        Map<Integer, IIngredientCount> remainingIngredients = getSlotIngredients(ingredientsData);
        ret = matchExactStacks(exactStacks, hasCountOrMore, onMatch, ret, ingredientsData, remainingIngredients);
        if (remainingIngredients.isEmpty()) {
            return ret;
        }
        ret = matchUsingRecipeIngredients(inventory, onMatch, ret, ingredientsData, remainingIngredients);
        ret = processFailedIngredients(onFail, ret, remainingIngredients);
        return ret;
    }

    private static <T> T matchUsingRecipeIngredients(IItemHandler inventory, TriFunction<T, Integer, ItemStack, T> onMatch, T ret,
                                                     Map<Integer, IngredientMatchData> ingredientsData, Map<Integer, IIngredientCount> remainingIngredients) {
        for (int slot = 0; slot < inventory.getSlots() && !remainingIngredients.isEmpty(); slot++) {
            ItemStack resourceStack = inventory.getStackInSlot(slot);
            if (resourceStack.isEmpty()) {
                continue;
            }
            ret = matchIngredientsToStack(onMatch, ret, ingredientsData, remainingIngredients, resourceStack);
        }
        return ret;
    }

    private static <T> T matchIngredientsToStack(TriFunction<T, Integer, ItemStack, T> onMatch, T ret,
                                                 Map<Integer, IngredientMatchData> ingredientsData,
                                                 Map<Integer, IIngredientCount> remainingIngredients, ItemStack resourceStack) {
        int currentStackCount = resourceStack.getCount();
        Iterator<Map.Entry<Integer, IIngredientCount>> it = remainingIngredients.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, IIngredientCount> entry = it.next();
            IIngredientCount ingredient = entry.getValue();
            ItemStack properCountStack = resourceStack.copyWithCount(ingredient.getCount());
            if (ingredient.test(properCountStack)) {
                IngredientMatchData ingredientData = ingredientsData.get(entry.getKey());
                int countToRemove = Math.min(ingredientData.remainingCount, currentStackCount);
                currentStackCount -= countToRemove;
                ingredientData.remainingCount -= countToRemove;
                if (ingredientData.remainingCount < 1) {
                    ret = addSuccessfulMatch(ret, onMatch, resourceStack, ingredientData.count, ingredientData.index);
                    it.remove();
                }
                if (currentStackCount <= 0) {
                    break;
                }
            }
        }
        return ret;
    }

    private static <T> T matchExactStacks(List<ItemStack> exactStacks, Function<ItemStack, Boolean> hasCountOrMore,
                                          TriFunction<T, Integer, ItemStack, T> onMatch, T ret,
                                          Map<Integer, IngredientMatchData> ingredientsData,
                                          Map<Integer, IIngredientCount> remainingIngredients) {
        Map<ItemStack, Set<Integer>> consolidatedStacks = consolidateStacks(exactStacks, ingredientsData);
        for (Map.Entry<ItemStack, Set<Integer>> consolidatedStack : consolidatedStacks.entrySet()) {
            ItemStack stack = consolidatedStack.getKey();
            if (hasCountOrMore.apply(stack)) {
                for (Integer ingredientIndex : consolidatedStack.getValue()) {
                    remainingIngredients.remove(ingredientIndex);
                    if (ingredientsData.containsKey(ingredientIndex)) {
                        IngredientMatchData ingredientData = ingredientsData.get(ingredientIndex);
                        ret = addSuccessfulMatch(ret, onMatch, stack, ingredientData.count, ingredientData.index);
                    } else {
                        ret = addSuccessfulMatch(ret, onMatch, stack, 1, ingredientIndex);
                    }
                }
            } else {
                for (int ingredientIndex : consolidatedStack.getValue()) {
                    if (!remainingIngredients.containsKey(ingredientIndex)) {
                        IIngredientCount ingredient = new IngredientCount(consolidatedStack.getKey()) {
                            @Override
                            public int getCount() {
                                return 1;
                            }
                        };
                        remainingIngredients.put(ingredientIndex, ingredient);
                        ingredientsData.put(ingredientIndex, getSlotIngredient(ingredientIndex, ingredient));
                    }
                }
            }
        }
        return ret;
    }

    private static <T> T addSuccessfulMatch(T ret, TriFunction<T, Integer, ItemStack, T> onMatch, ItemStack resourceStack, int count, int index) {
        ItemStack stackFound = resourceStack.copyWithCount(count);
        return onMatch.apply(ret, index, stackFound);
    }

    private static Map<ItemStack, Set<Integer>> consolidateStacks(List<ItemStack> exactStacks, Map<Integer, IngredientMatchData> ingredientsData) {
        Map<ItemStack, Set<Integer>> ret = new HashMap<>();
        Set<Integer> matchedIngredientIndexes = new HashSet<>();
        int slot = 0;
        for (ItemStack stack : exactStacks) {
            consolidateStack(ingredientsData, ret, matchedIngredientIndexes, stack, slot);
            slot++;
        }
        return ret;
    }

    private static void consolidateStack(Map<Integer, IngredientMatchData> ingredientsData, Map<ItemStack, Set<Integer>> stackIngredientIndexes,
                                         Set<Integer> matchedIngredientIndexes, ItemStack stack, int slot) {
        if (stack.isEmpty()) {
            return;
        }
        int index = getIngredientIndexForStack(ingredientsData, matchedIngredientIndexes, stack);
        int count = 1;
        if (index == -1) {
            index = slot;
        } else {
            count = ingredientsData.get(index).count;
        }
        matchedIngredientIndexes.add(index);
        Optional<Map.Entry<ItemStack, Set<Integer>>> matching = getMatchingStackEntry(stackIngredientIndexes, stack);
        if (matching.isPresent()) {
            Map.Entry<ItemStack, Set<Integer>> entry = matching.get();
            entry.getKey().grow(count);
            entry.getValue().add(index);
        } else {
            Set<Integer> indexes = new HashSet<>();
            indexes.add(index);
            ItemStack stackCopy = stack.copyWithCount(count);
            stackIngredientIndexes.put(stackCopy, indexes);
        }
    }

    private static int getIngredientIndexForStack(Map<Integer, IngredientMatchData> ingredientsData, Set<Integer> matchedIngredientIndexes, ItemStack stack) {
        for (Map.Entry<Integer, IngredientMatchData> ingredientData : ingredientsData.entrySet()) {
            IngredientMatchData data = ingredientData.getValue();
            if (!matchedIngredientIndexes.contains(data.index) && data.ingredient.test(stack)) {
                return data.index;
            }
        }
        return -1;
    }

    private static Optional<Map.Entry<ItemStack, Set<Integer>>> getMatchingStackEntry(Map<ItemStack, Set<Integer>> stacks, ItemStack stackToFind) {
        for (Map.Entry<ItemStack, Set<Integer>> entry : stacks.entrySet()) {
            if (InventoryTools.doItemStacksMatch(entry.getKey(), stackToFind)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    private static Map<Integer, IIngredientCount> getSlotIngredients(Map<Integer, IngredientMatchData> ingredientsData) {
        Map<Integer, IIngredientCount> ret = new HashMap<>();
        ingredientsData.forEach((slot, ingredientData) -> ret.put(slot, ingredientData.ingredient));
        return ret;
    }

    private static <T> T processFailedIngredients(BiFunction<T, Ingredient, T> onFail, T ret, Map<Integer, IIngredientCount> remainingIngredients) {
        for (IIngredientCount ingredient : remainingIngredients.values()) {
            ret = onFail.apply(ret, ingredient.getIngredient());
        }
        return ret;
    }

    private static Map<Integer, IngredientMatchData> getIngredientData(List<IIngredientCount> ingredients) {
        Map<Integer, IngredientMatchData> ret = new LinkedHashMap<>();
        for (int slot = 0; slot < ingredients.size(); slot++) {
            IIngredientCount ingredient = ingredients.get(slot);
            if (ingredient.getIngredient().test(ItemStack.EMPTY)) {
                continue;
            }
            ret.put(slot, getSlotIngredient(slot, ingredient));
        }
        return ret;
    }

    private static IngredientMatchData getSlotIngredient(int slot, IIngredientCount ingredient) {
        return new IngredientMatchData(ingredient, slot, ingredient.getCount());
    }

    public static ItemStack getIngredientInventoryMatch(IItemHandler clonedResourceInventory, IIngredientCount ingredient) {
        ItemStack stackFound = ItemStack.EMPTY;
        int count = ingredient.getCount();
        for (int slot = 0; slot < clonedResourceInventory.getSlots(); slot++) {
            ItemStack resourceStack = clonedResourceInventory.getStackInSlot(slot);
            if (!resourceStack.isEmpty()) {
                ItemStack properCountStack = resourceStack.copyWithCount(count);
                if (ingredient.test(properCountStack)) {
                    ItemStack removedStack = InventoryTools.removeItems(clonedResourceInventory, resourceStack, count, true);
                    if (removedStack.getCount() == count) {
                        InventoryTools.removeItems(clonedResourceInventory, resourceStack, count, false);
                        stackFound = removedStack;
                        break;
                    }
                }
            }
        }
        return stackFound;
    }

    public static NonNullList<ItemStack> getReusableStacks(ICraftingRecipe recipe, CraftingInput craftMatrix) {
        return recipe.getRemainingItems(craftMatrix).stream()
                .filter(s -> !s.isEmpty() && recipe.getIngredients().stream().anyMatch(i -> i.test(s)))
                .collect(Collectors.toCollection(NonNullList::create));
    }

    private static class IngredientMatchData {
        private final IIngredientCount ingredient;
        private final int index;
        private final int count;
        private int remainingCount;

        private IngredientMatchData(IIngredientCount ingredient, int index, int count) {
            this.ingredient = ingredient;
            this.index = index;
            this.count = count;
            this.remainingCount = count;
        }
    }
}
