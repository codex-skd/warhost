package com.skd.warhost.core.gui;

import com.skd.warhost.core.container.ContainerResearchBook;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.ResearchRecipeBase;
import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.core.gui.elements.Checkbox;
import com.skd.warhost.core.gui.elements.CompositeScrolled;
import com.skd.warhost.core.gui.elements.ItemSlot;
import com.skd.warhost.core.gui.elements.Label;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.research.ResearchGoal;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GuiResearchBook extends GuiContainerBase<ContainerResearchBook> {

    private ResearchRecipeBase selectedRecipe = null;
    private ResearchGoal selectedGoal = null;

    private CompositeScrolled area;
    private CompositeScrolled detailsArea;

    private boolean researchMode = true;

    private Checkbox modeBox;

    public GuiResearchBook(ContainerResearchBook menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 400;
        this.imageHeight = 240;
    }

    @Override
    public void initElements() {
        area = new CompositeScrolled(this, 0, 40, imageWidth / 2, imageHeight - 40);
        addGuiElement(area);
        modeBox = new Checkbox(8, 8, 16, 16, "guistrings.research.research_mode") {
            @Override
            public void onToggled() {
                researchMode = checked();
                refreshGui();
            }
        };
        modeBox.setChecked(researchMode);
        addGuiElement(modeBox);

        detailsArea = new CompositeScrolled(this, imageWidth / 2, 40, imageWidth / 2, imageHeight - 40);
        addGuiElement(detailsArea);
    }

    @Override
    public void setupElements() {
        area.clearElements();
        detailsArea.clearElements();
        modeBox.setChecked(researchMode);
        if (researchMode) {
            addResearchModeControls();
        } else {
            addRecipeModeControls();
        }
    }

    private void addRecipeModeControls() {
        int totalHeight = 8;

        for (ResearchRecipeBase recipe : AWCraftingManager.getRecipes().stream()
                .sorted(java.util.Comparator.comparing(r -> r.getRecipeOutput().getHoverName().getString()))
                .collect(Collectors.toCollection(LinkedHashSet::new))) {
            area.addGuiElement(new RecipeButton(8, totalHeight, recipe));
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);

        totalHeight = 8;
        detailsArea.addGuiElement(getRecipeButton(8, totalHeight, selectedRecipe));
        totalHeight += 14;

        if (selectedRecipe != null) {
            String depResearch = selectedRecipe.getNeededResearch().orElse("");
            boolean canShow = minecraft != null && minecraft.level != null && minecraft.player != null
                    && ResearchTracker.INSTANCE.hasPlayerCompleted(minecraft.level, minecraft.player.getScoreboardName(), depResearch);
            int recipeWidth = 3;
            int recipeHeight = 3;

            if (selectedRecipe instanceof com.skd.warhost.core.crafting.ShapedResearchRecipe) {
                recipeWidth = selectedRecipe.getRecipeWidth();
                recipeHeight = selectedRecipe.getRecipeHeight();
            }

            if (canShow) {
                NonNullList<ItemStack> ingredients = NonNullList.withSize(recipeWidth * recipeHeight, ItemStack.EMPTY);
                for (int i = 0; i < selectedRecipe.getIngredients().size(); i++) {
                    Ingredient ingredient = selectedRecipe.getIngredients().get(i);
                    ItemStack[] stacks = ingredient.getItems();
                    if (stacks.length > 0) {
                        ingredients.set(i, stacks[0]);
                    }
                }
                for (int i = 0; i < recipeWidth; i++) {
                    for (int j = 0; j < recipeHeight; j++) {
                        detailsArea.addGuiElement(new ItemSlot(9 + 18 * i, totalHeight + 18 * j, ingredients.get(i + j * recipeWidth), this));
                    }
                }
                totalHeight += (recipeHeight - 1) * 9;
                detailsArea.addGuiElement(new Label(8 + 18 * (recipeWidth + 1), totalHeight + 2, "->"));
            }
            detailsArea.addGuiElement(new ItemSlot(9 + 18 * (recipeWidth + 2), totalHeight, selectedRecipe.getRecipeOutput(), this));
            if (canShow) {
                totalHeight += (recipeHeight + 1) * 9;
            } else {
                totalHeight += 20;
            }
            detailsArea.addGuiElement(new Label(8, totalHeight, "guistrings.research.research_needed"));
            totalHeight += 14;
            ResearchGoal goal = ResearchRegistry.getResearch(depResearch);
            if (goal != null) {
                detailsArea.addGuiElement(new GoalButton(8, totalHeight, goal));
            }
        }
    }

    private void addResearchModeControls() {
        List<ResearchGoal> goals = new ArrayList<>(ResearchRegistry.getAllResearchGoals());
        goals.sort(new ResearchSorter());
        int totalHeight = 8;
        for (ResearchGoal goal : goals) {
            area.addGuiElement(new GoalButton(8, totalHeight, goal));
            totalHeight += 12;
        }
        area.setAreaSize(totalHeight);

        totalHeight = 8;
        detailsArea.addGuiElement(getResearchButton(8, totalHeight, selectedGoal));
        totalHeight += 16;

        if (selectedGoal != null) {
            List<ResearchRecipeBase> list = new ArrayList<>();
            for (ResearchRecipeBase recipe : AWCraftingManager.getRecipes()) {
                if (recipe.getNeededResearch().orElse("").equals(selectedGoal.getName())) {
                    list.add(recipe);
                }
            }
            if (!list.isEmpty()) {
                detailsArea.addGuiElement(new Label(8, totalHeight, "guistrings.research.researched_items"));
                totalHeight += 14;
                for (int i = 0; i < list.size(); i++) {
                    detailsArea.addGuiElement(new RecipeSlot(i, totalHeight, list.get(i), this));
                }
                totalHeight += 18 * (1 + list.size() / 9);
            }
            Set<String> deps = selectedGoal.getDependencies();
            if (!deps.isEmpty()) {
                detailsArea.addGuiElement(new Label(8, totalHeight, "guistrings.research.research_needed"));
                totalHeight += 14;
                for (String dep : deps) {
                    ResearchGoal goal = ResearchRegistry.getResearch(dep);
                    if (goal != null) {
                        detailsArea.addGuiElement(new GoalButton(8, totalHeight, goal));
                        totalHeight += 12;
                    }
                }
            }
        }
    }

    private class RecipeSlot extends ItemSlot {

        private final ResearchRecipeBase researched;

        public RecipeSlot(int i, int totalHeight, ResearchRecipeBase recipe, ITooltipRenderer render) {
            super(8 + (18 * (i % 9)), totalHeight + 18 * (i / 9), recipe.getRecipeOutput(), render);
            setRenderItemQuantity(false);
            researched = recipe;
        }

        @Override
        public void onSlotClicked(ItemStack stack, boolean rightClicked) {
            selectedRecipe = researched;
            researchMode = false;
            refreshGui();
        }
    }

    private Button getRecipeButton(int topLeftX, int topLeftY, ResearchRecipeBase recipe) {
        return new Button(topLeftX, topLeftY, 160, 12,
                recipe == null ? "guistrings.no_selection" : recipe.getRecipeOutput().getHoverName().getString());
    }

    private class RecipeButton extends Button {
        final ResearchRecipeBase recipe;

        public RecipeButton(int topLeftX, int topLeftY, ResearchRecipeBase recipe) {
            super(topLeftX, topLeftY, 160, 12,
                    recipe == null ? "guistrings.no_selection" : recipe.getRecipeOutput().getHoverName().getString());
            this.recipe = recipe;
        }

        @Override
        protected void onPressed() {
            selectedRecipe = recipe;
            refreshGui();
        }
    }

    private Button getResearchButton(int topLeftX, int topLeftY, ResearchGoal goal) {
        return new Button(topLeftX, topLeftY, 160, 10,
                goal == null ? "guistrings.no_selection" : goal.getUnlocalizedName());
    }

    private class GoalButton extends Button {
        final ResearchGoal goal;

        public GoalButton(int topLeftX, int topLeftY, ResearchGoal goal) {
            super(topLeftX, topLeftY, 160, 10,
                    goal == null ? "guistrings.no_selection" : goal.getUnlocalizedName());
            this.goal = goal;
        }

        @Override
        protected void onPressed() {
            selectedGoal = goal;
            researchMode = true;
            refreshGui();
        }
    }

    private static class ResearchSorter implements java.util.Comparator<ResearchGoal> {
        @Override
        public int compare(ResearchGoal arg0, ResearchGoal arg1) {
            return I18n.get(arg0.getUnlocalizedName()).compareTo(I18n.get(arg1.getUnlocalizedName()));
        }
    }
}
