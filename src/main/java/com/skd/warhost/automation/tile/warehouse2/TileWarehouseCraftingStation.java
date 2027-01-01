package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.tile.CraftingRecipeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TileWarehouseCraftingStation. */
public class TileWarehouseCraftingStation extends TileWarehouseBase {
    private static final String CRAFTING_TAG = "crafting";

    public final CraftingRecipeMemory craftingRecipeMemory = new CraftingRecipeMemory(this);

    public TileWarehouseCraftingStation(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileWarehouseCraftingStation(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.WAREHOUSE_CRAFTING_BE.get(), pos, state);
    }

    public TileWarehouseBase getWarehouse() {
        if (level == null) {
            return null;
        }
        for (int i = 1; i <= 3; i++) {
            if (level.getBlockEntity(worldPosition.below(i)) instanceof TileWarehouseBase warehouse) {
                return warehouse;
            }
        }
        return null;
    }

    @Override
    public boolean onBlockClicked(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (level != null && !level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWarehouseCrafting(player, worldPosition);
        }
        return true;
    }

    @Override
    public void onBlockBroken(BlockState state) {
        super.onBlockBroken(state);
        craftingRecipeMemory.dropInventory();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(CRAFTING_TAG, craftingRecipeMemory.writeToNBT(new CompoundTag(), registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(CRAFTING_TAG)) {
            craftingRecipeMemory.readFromNBT(tag.getCompound(CRAFTING_TAG), registries);
        }
    }
}
