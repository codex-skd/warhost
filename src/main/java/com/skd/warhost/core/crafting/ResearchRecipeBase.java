package com.skd.warhost.core.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class ResearchRecipeBase implements Recipe<CraftingInput>, ICraftingRecipe {
    private final String neededResearch;
    private final NonNullList<Ingredient> input;
    private final List<Integer> counts;
    private final ItemStack output;
    private final int width;
    private final int height;
    private RecipeResourceLocation registryName = RecipeResourceLocation.NO_RECIPE_REGISTRY_NAME;

    protected ResearchRecipeBase(String research, List<Ingredient> input, List<Integer> counts, int width, int height, ItemStack output) {
        this.neededResearch = research == null ? "" : research;
        this.input = NonNullList.create();
        this.input.addAll(input == null ? List.of() : input);
        this.counts = new ArrayList<>();
        this.counts.addAll(counts == null ? List.of() : counts);
        this.width = width;
        this.height = height;
        this.output = output == null ? ItemStack.EMPTY : output.copy();
    }

    public String getResearch() {
        return neededResearch;
    }

    @Override
    public Optional<String> getNeededResearch() {
        return Optional.of(neededResearch);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return input;
    }

    @Override
    public List<IIngredientCount> getIngredientCounts() {
        List<IIngredientCount> ret = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            int count = i < counts.size() ? counts.get(i) : 1;
            ret.add(new IngredientCount(input.get(i), count));
        }
        return ret;
    }

    @Override
    public ItemStack getCraftingResult(CraftingInput inv) {
        return output.copy();
    }

    @Override
    public ItemStack getRecipeOutput() {
        return output;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        return NonNullList.withSize(Math.max(9, inv.size()), ItemStack.EMPTY);
    }

    @Override
    public RecipeResourceLocation getRegistryName() {
        return registryName;
    }

    public void setRegistryName(net.minecraft.resources.ResourceLocation registryName) {
        this.registryName = new RecipeResourceLocation(RecipeResourceLocation.RecipeType.RESEARCH, registryName);
    }

    @Override
    public int getRecipeWidth() {
        return width;
    }

    @Override
    public int getRecipeHeight() {
        return height;
    }

    public List<Integer> getRequiredCounts() {
        return counts;
    }

    @Override
    public boolean isValid() {
        return !output.isEmpty();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= this.width && height >= this.height;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output.copy();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
