package com.skd.warhost.automation.worksite;

import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.tile.CraftingRecipeMemory;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.warhost.core.inventory.compat.CombinedInvWrapper;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** 1.12 TileAutoCrafting. */
public final class TileAutoCrafting extends WorksiteBounded {
    private static final String RESULT_TAG = "result";
    private static final String INGREDIENTS_TAG = "ingredients";
    private static final String RESOURCE_TAG = "resourceInventory";
    private static final String OUTPUT_TAG = "outputInventory";
    private static final String CRAFTING_TAG = "crafting";

    private ItemStack result = ItemStack.EMPTY;
    private final List<ItemStack> ingredients = new ArrayList<>();

    public final CraftingRecipeMemory craftingRecipeMemory = new CraftingRecipeMemory(this);

    public final ItemStackHandler outputInventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final ItemStackHandler resourceInventory = new ItemStackHandler(18) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public TileAutoCrafting(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileAutoCrafting(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.AUTO_CRAFTING_BE.get(), pos, state);
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.CRAFTING;
    }

    public void setRecipe(ItemStack result, List<ItemStack> ingredients) {
        this.result = result.copy();
        this.ingredients.clear();
        for (ItemStack stack : ingredients) {
            this.ingredients.add(stack.copy());
        }
        setChanged();
    }

    public ItemStack getResult() {
        return result;
    }

    public List<ItemStack> getIngredients() {
        return ingredients;
    }

    public boolean tryCraftItem() {
        ICraftingRecipe recipe = craftingRecipeMemory.getRecipe();
        if (recipe == null || !recipe.isValid() || level == null || level.isClientSide()) {
            return false;
        }
        NonNullList<ItemStack> reusableStacks = AWCraftingManager.getReusableStacks(recipe,
                CraftingInput.of(3, 3, craftingRecipeMemory.craftMatrix.getItems()));
        CombinedInvWrapper combined = new CombinedInvWrapper(resourceInventory, new ItemStackHandler(reusableStacks));
        List<ItemStack> resources = AWCraftingManager.getRecipeInventoryMatch(recipe,
                craftingRecipeMemory.getCraftingStacks(), s -> InventoryTools.hasCountOrMore(resourceInventory, s), combined);
        if (resources.isEmpty()) {
            return false;
        }
        resources = InventoryTools.removeItems(resources, reusableStacks);
        InventoryTools.removeItems(resourceInventory, resources);
        CraftingInput input = AWCraftingManager.fillCraftingMatrixFromInventory(resources);
        ItemStack crafted = recipe.getCraftingResult(input);
        if (crafted.isEmpty()) {
            return false;
        }
        List<ItemStack> remainingItems = InventoryTools.removeItems(recipe.getRemainingItems(input), reusableStacks);
        InventoryTools.insertOrDropItems(outputInventory, remainingItems, level, worldPosition);
        InventoryTools.insertOrDropItem(outputInventory, crafted, level, worldPosition);
        setChanged();
        return true;
    }

    @Override
    public boolean onBlockClicked(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (level != null && !level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWorksiteAutoCrafting(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        craftingRecipeMemory.dropInventory();
        if (level != null) {
            InventoryTools.dropItemsInWorld(level, outputInventory, worldPosition);
            InventoryTools.dropItemsInWorld(level, resourceInventory, worldPosition);
        }
        super.onBlockBroken(state);
    }

    @Override
    protected boolean processWork() {
        return tryCraftItem();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!result.isEmpty()) {
            tag.put(RESULT_TAG, result.save(registries));
        }
        CompoundTag list = new CompoundTag();
        for (int i = 0; i < ingredients.size(); i++) {
            list.put(Integer.toString(i), ingredients.get(i).save(registries));
        }
        tag.put(INGREDIENTS_TAG, list);
        tag.put(RESOURCE_TAG, resourceInventory.serializeNBT(registries));
        tag.put(OUTPUT_TAG, outputInventory.serializeNBT(registries));
        tag.put(CRAFTING_TAG, craftingRecipeMemory.writeToNBT(new CompoundTag(), registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        result = tag.contains(RESULT_TAG) ? ItemStack.parseOptional(registries, tag.getCompound(RESULT_TAG)) : ItemStack.EMPTY;
        ingredients.clear();
        CompoundTag list = tag.getCompound(INGREDIENTS_TAG);
        for (String key : list.getAllKeys()) {
            ingredients.add(ItemStack.parseOptional(registries, list.getCompound(key)));
        }
        resourceInventory.deserializeNBT(registries, tag.getCompound(RESOURCE_TAG));
        outputInventory.deserializeNBT(registries, tag.getCompound(OUTPUT_TAG));
        if (tag.contains(CRAFTING_TAG)) {
            craftingRecipeMemory.readFromNBT(tag.getCompound(CRAFTING_TAG), registries);
        }
    }
}
