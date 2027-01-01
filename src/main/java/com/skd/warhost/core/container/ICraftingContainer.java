package com.skd.warhost.core.container;

import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;

public interface ICraftingContainer {
    ContainerCraftingRecipeMemory getCraftingMemoryContainer();

    IItemHandlerModifiable[] getInventories();

    boolean pushCraftingMatrixToInventories();
}
