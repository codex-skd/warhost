package com.skd.warhost.core.inventory;

import com.skd.warhost.core.tile.CraftingRecipeMemory;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Replacement for vanilla SlotCrafting. The 1.12 version decremented the matrix using the custom
 * recipe's ingredient counts; the 1.21 recipe API is handled by CraftingRecipeMemory.
 */
public class SlotResearchCrafting extends Slot {
    private final Player player;
    private final CraftingRecipeMemory craftingRecipeMemory;
    private int amountCrafted;

    public SlotResearchCrafting(Player player, CraftingRecipeMemory craftingRecipeMemory, CraftingContainer craftingInventory,
                                Container inventory, int slotIndex, int xPosition, int yPosition) {
        super(inventory, slotIndex, xPosition, yPosition);
        this.player = player;
        this.craftingRecipeMemory = craftingRecipeMemory;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int amount) {
        if (hasItem()) {
            amountCrafted += Math.min(amount, getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int amount) {
        amountCrafted += amount;
    }

    @Override
    protected void onSwapCraft(int numItemsCrafted) {
        amountCrafted += numItemsCrafted;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        if (amountCrafted > 0) {
            stack.onCraftedBy(player.level(), player, amountCrafted);
        }
        amountCrafted = 0;
        craftingRecipeMemory.consumeIngredients(player);
        super.onTake(player, stack);
    }

    public Player getPlayer() {
        return player;
    }
}
