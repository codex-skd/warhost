package com.skd.warhost.core.container;

import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.crafting.RecipeResourceLocation;
import com.skd.warhost.core.crafting.wrappers.NoRecipeWrapper;
import com.skd.warhost.core.event.compat.WarhostServerEvents;
import com.skd.warhost.core.inventory.SlotResearchCrafting;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketGui;
import com.skd.warhost.core.tile.CraftingRecipeMemory;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ContainerCraftingRecipeMemory {
    private static final String RECIPE_TAG = "recipe";
    private static final String FORCE_SET_TAG = "forceSet";

    private final SlotResearchCrafting craftingSlot;
    private final CraftingRecipeMemory craftingRecipeMemory;
    private final List<Slot> slots = new ArrayList<>();
    private List<ICraftingRecipe> recipes = new ArrayList<>();

    private boolean updatePending = false;
    private int selectedRecipeIndex = -1;
    private boolean recipeUpdateCooldown = false;
    private long cooldownTime = 0;
    private boolean isOpening = false;

    private final Level world;

    public ContainerCraftingRecipeMemory(CraftingRecipeMemory craftingRecipeMemory, Player player) {
        this.craftingRecipeMemory = craftingRecipeMemory;
        this.world = player.level();
        CraftingContainer inventory = craftingRecipeMemory.craftMatrix;

        craftingSlot = new SlotResearchCrafting(player, craftingRecipeMemory, inventory, craftingRecipeMemory.outputSlot, 0,
                3 * 18 + 3 * 18 + 8 + 18, 18 + 8) {
            @Override
            public boolean mayPickup(Player p) {
                return canTakeStackFromOutput(p);
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                // Shift-click hands over what is left in the slot, usually nothing: ask the recipe instead.
                ICraftingRecipe recipe = craftingRecipeMemory.getRecipe();
                ItemStack crafted = stack.isEmpty() && recipe != null
                        ? recipe.getCraftingResult(CraftingInput.of(3, 3, getCraftingStacks())) : stack.copy();
                OnTakeResult result = handleOnTake(p, stack);
                if (result.getResult() != InteractionResult.SUCCESS) {
                    super.onTake(p, stack);
                }
                if (!crafted.isEmpty()) {
                    WarhostServerEvents.ITEM_CRAFTED.invoker().onCrafted(p, crafted);
                }
                updateRecipes();
                updateSelectedRecipe();
            }
        };
        slots.add(craftingSlot);

        Slot slot = new SlotItemHandler(craftingRecipeMemory.bookSlot, 0, 8, 18 + 8) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CraftingRecipeMemory.getResearcherName(stack) != null;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                updateRecipes();
                updateSelectedRecipe();
            }
        };
        slots.add(slot);

        for (int y1 = 0; y1 < 3; y1++) {
            int y2 = y1 * 18 + 8;
            for (int x1 = 0; x1 < 3; x1++) {
                int x2 = x1 * 18 + 8 + 3 * 18;
                int slotNum = y1 * 3 + x1;
                slot = new Slot(inventory, slotNum, x2, y2) {
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        if (!isOpening) {
                            updateRecipes();
                            updateSelectedRecipe();
                        }
                    }
                };
                slots.add(slot);
            }
        }
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public List<Slot> getCraftingMatrixSlots() {
        return slots.subList(2, slots.size());
    }

    public List<ItemStack> getCraftingStacks() {
        List<ItemStack> ret = new ArrayList<>();
        getCraftingMatrixSlots().forEach(slot -> ret.add(slot.getItem()));
        return ret;
    }

    public CraftingContainer getCraftMatrix() {
        return craftingRecipeMemory.craftMatrix;
    }

    protected boolean canTakeStackFromOutput(Player player) {
        return false;
    }

    protected OnTakeResult handleOnTake(Player player, ItemStack stack) {
        return new OnTakeResult(InteractionResult.PASS, stack);
    }

    private void updateRecipes() {
        CraftingInput input = CraftingInput.of(3, 3, getCraftingStacks());
        recipes = AWCraftingManager.findMatchingRecipes(input, world, craftingRecipeMemory.getCrafterName());
        recipes.sort(Comparator.comparing(r -> r.getRegistryName().toString()));
        updateSelectedIndex();
    }

    private void updateSelectedIndex() {
        String current = craftingRecipeMemory.getRecipe() == null ? "" : craftingRecipeMemory.getRecipe().getRegistryName().toString();
        int index = -1;
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getRegistryName().toString().equals(current)) {
                index = i;
                break;
            }
        }
        setSelectedRecipeIndex(index != -1 ? index : (recipes.isEmpty() ? -1 : 0));
    }

    public void nextRecipe() {
        if (recipes.size() > 1) {
            setSelectedRecipeIndex(selectedRecipeIndex + 1 < recipes.size() ? selectedRecipeIndex + 1 : 0);
            updateSelectedRecipe();
            updateServer();
        }
    }

    public void previousRecipe() {
        if (recipes.size() > 1) {
            setSelectedRecipeIndex(selectedRecipeIndex - 1 >= 0 ? selectedRecipeIndex - 1 : recipes.size() - 1);
            updateSelectedRecipe();
            updateServer();
        }
    }

    private void setSelectedRecipeIndex(int newIndex) {
        if (selectedRecipeIndex != newIndex) {
            updatePending = true;
        }
        selectedRecipeIndex = newIndex;
    }

    private boolean isUpdatePending() {
        return updatePending;
    }

    private void updateSelectedRecipe() {
        if (isInRecipeUpdateCooldown()) {
            return;
        }
        craftingRecipeMemory.setRecipe(selectedRecipeIndex == -1 ? NoRecipeWrapper.INSTANCE : recipes.get(selectedRecipeIndex));
    }

    private void updateServer() {
        if (isUpdatePending()) {
            updatePending = false;
            if (craftingRecipeMemory.getRecipe() == null) {
                return;
            }
            CompoundTag data = new CompoundTag();
            data.putString(RECIPE_TAG, craftingRecipeMemory.getRecipe().getRegistryName().toString());
            NetworkHandler.sendToServer(new PacketGui(data));
        }
    }

    public List<ICraftingRecipe> getRecipes() {
        return recipes;
    }

    public void setRecipe(ICraftingRecipe recipe, boolean forceSet) {
        if (forceSet || (!isInRecipeUpdateCooldown() && recipes.stream().anyMatch(r -> r.getRegistryName().equals(recipe.getRegistryName())))) {
            craftingRecipeMemory.setRecipe(recipe);
            updateSelectedIndex();
        }
    }

    private boolean isInRecipeUpdateCooldown() {
        if (!world.isClientSide()) {
            return false;
        }
        if (recipeUpdateCooldown && world.getGameTime() > cooldownTime) {
            recipeUpdateCooldown = false;
        }
        return recipeUpdateCooldown;
    }

    public void handleRecipeUpdate(CompoundTag tag) {
        if (tag.contains(RECIPE_TAG)) {
            setRecipe(AWCraftingManager.getRecipe(RecipeResourceLocation.deserialize(tag.getString(RECIPE_TAG))),
                    tag.getBoolean(FORCE_SET_TAG));
            updateSelectedIndex();
            if (world.isClientSide() && tag.contains(FORCE_SET_TAG)) {
                recipeUpdateCooldown = true;
                cooldownTime = world.getGameTime() + 20;
            } else {
                updateClients(tag.getString(RECIPE_TAG));
            }
        }
    }

    private void updateClients(String recipeRegistryName) {
        updateClients(recipeRegistryName, false);
    }

    private void updateClients(String recipeRegistryName, boolean cooldown) {
        if (!world.isClientSide() && isUpdatePending()) {
            CompoundTag data = new CompoundTag();
            data.putString(RECIPE_TAG, recipeRegistryName);
            if (cooldown) {
                data.putBoolean(FORCE_SET_TAG, true);
            }
            NetworkHandler.sendToAllPlayers(new PacketGui(data));
        }
    }

    public void updateClients() {
        if (craftingRecipeMemory.getRecipe() != null) {
            updateClients(craftingRecipeMemory.getRecipe().getRegistryName().toString(), true);
        }
    }

    public void setUpdatePending() {
        updatePending = true;
    }

    public void setOpening(boolean opening) {
        isOpening = opening;
    }

    public class OnTakeResult {
        private final InteractionResult result;
        private final ItemStack stack;

        public OnTakeResult(InteractionResult result, ItemStack stack) {
            this.result = result;
            this.stack = stack;
        }

        public InteractionResult getResult() {
            return result;
        }

        public ItemStack getStack() {
            return stack;
        }
    }

    @Nullable
    public String getCrafterName() {
        return craftingRecipeMemory.getCrafterName();
    }
}
