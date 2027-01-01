package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseBase;
import com.skd.warhost.automation.tile.warehouse2.TileWarehouseCraftingStation;
import com.skd.warhost.core.container.ContainerCraftingRecipeMemory;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.container.ICraftingContainer;
import com.skd.warhost.core.crafting.AWCraftingManager;
import com.skd.warhost.core.crafting.ICraftingRecipe;
import com.skd.warhost.core.inventory.ItemHashEntry;
import com.skd.warhost.core.inventory.ItemQuantityMap;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import com.skd.warhost.core.inventory.compat.CombinedInvWrapper;
import com.skd.warhost.core.inventory.compat.InvWrapper;
import com.skd.warhost.core.inventory.compat.PlayerInvWrapper;

import java.util.List;

/** 1.12 ContainerWarehouseCraftingStation. */
public class ContainerWarehouseCraftingStation extends ContainerTileBase<TileWarehouseCraftingStation> implements ICraftingContainer {
    private static final int BOOK_SLOT = 1;
    private static final int CRAFTING_SLOT = 0;
    private static final String CHANGE_LIST_TAG = "changeList";

    public final ContainerCraftingRecipeMemory containerCrafting;
    private final ItemQuantityMap itemMap = new ItemQuantityMap();
    private final ItemQuantityMap cache = new ItemQuantityMap();
    private boolean shouldUpdate = true;
    private IItemHandlerModifiable warehouseItemHandler;

    public ContainerWarehouseCraftingStation(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWarehouseCraftingStation(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WAREHOUSE_CRAFTING.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        containerCrafting = new ContainerCraftingRecipeMemory(tileEntity.craftingRecipeMemory, inventory.player) {
            @Override
            protected OnTakeResult handleOnTake(Player player, ItemStack stack) {
                if (warehouseItemHandler == null) {
                    return new OnTakeResult(InteractionResult.PASS, stack);
                }
                ICraftingRecipe recipe = tileEntity.craftingRecipeMemory.getRecipe();
                NonNullList<ItemStack> reusableStacks = AWCraftingManager.getReusableStacks(recipe,
                        CraftingInput.of(3, 3, tileEntity.craftingRecipeMemory.craftMatrix.getItems()));
                CombinedInvWrapper combinedHandler = new CombinedInvWrapper(new ItemStackHandler(reusableStacks), warehouseItemHandler);
                TileWarehouseBase warehouse = tileEntity.getWarehouse();
                List<ItemStack> resources = AWCraftingManager.getRecipeInventoryMatch(recipe,
                        containerCrafting.getCraftingStacks(),
                        s -> warehouse != null && warehouse.getCountOf(s) >= s.getCount(), combinedHandler);
                if (!resources.isEmpty()) {
                    resources = InventoryTools.removeItems(resources, reusableStacks);
                    InventoryTools.removeItems(warehouseItemHandler, resources);
                    List<ItemStack> remainingItems = InventoryTools.removeItems(
                            recipe.getRemainingItems(AWCraftingManager.fillCraftingMatrixFromInventory(resources)),
                            reusableStacks);
                    InventoryTools.insertOrDropItems(warehouseItemHandler, remainingItems, tileEntity.getLevel(), tileEntity.getBlockPos());
                    return new OnTakeResult(InteractionResult.SUCCESS, stack);
                }
                return new OnTakeResult(InteractionResult.PASS, stack);
            }

            @Override
            protected boolean canTakeStackFromOutput(Player player) {
                return true;
            }
        };
        for (net.minecraft.world.inventory.Slot slot : containerCrafting.getSlots()) {
            addSlot(slot);
        }
        int playerY = 8 + 3 * 18 + 8;
        addPlayerSlots(playerY);
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        if (warehouse != null) {
            warehouse.addCraftingViewer(this);
        }
    }

    @Override
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        containerCrafting.setOpening(true);
        super.initializeContents(stateId, items, carried);
        containerCrafting.setOpening(false);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId == CRAFTING_SLOT) {
            TileWarehouseBase warehouse = tileEntity.getWarehouse();
            warehouseItemHandler = warehouse != null ? warehouse.getItemHandler() : null;
        }
        super.clicked(slotId, button, clickType, player);
    }

    /** One craft per shift-click, paid for like a normal click. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack moved = super.quickMoveStack(player, index);
        if (index != CRAFTING_SLOT || moved.isEmpty()) {
            return moved;
        }
        net.minecraft.world.inventory.Slot craftingSlot = getSlot(CRAFTING_SLOT);
        ItemStack leftover = craftingSlot.getItem().copy();
        if (!leftover.isEmpty()) {
            craftingSlot.set(ItemStack.EMPTY);
            player.drop(leftover, false);
        }
        craftingSlot.onTake(player, ItemStack.EMPTY);
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        if (warehouse != null) {
            warehouse.removeCraftingViewer(this);
        }
        super.removed(player);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains(CHANGE_LIST_TAG)) {
            handleChangeList(tag.getList(CHANGE_LIST_TAG, Tag.TAG_COMPOUND));
        } else if (tag.contains("recipe")) {
            containerCrafting.handleRecipeUpdate(tag);
        }
        refreshGui();
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (shouldUpdate) {
            synchItemMaps();
            shouldUpdate = false;
        }
    }

    private void handleChangeList(ListTag changeList) {
        for (int i = 0; i < changeList.size(); i++) {
            itemMap.putEntryFromNBT(changeList.getCompound(i));
        }
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        if (warehouse != null) {
            warehouse.clearItemCache();
            warehouse.addItemsToCache(itemMap);
        }
    }

    private void synchItemMaps() {
        cache.clear();
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        if (warehouse != null) {
            warehouse.getItems(cache);
        }
        ListTag changeList = new ListTag();
        for (ItemHashEntry entry : itemMap.keySet()) {
            int qty = itemMap.getCount(entry);
            if (qty != cache.getCount(entry)) {
                qty = cache.getCount(entry);
                changeList.add(cache.writeEntryToNBT(entry));
                itemMap.put(entry, qty);
            }
        }
        for (ItemHashEntry entry : cache.keySet()) {
            if (!itemMap.contains(entry)) {
                changeList.add(cache.writeEntryToNBT(entry));
                itemMap.put(entry, cache.getCount(entry));
            }
        }
        if (!changeList.isEmpty()) {
            CompoundTag tag = new CompoundTag();
            tag.put(CHANGE_LIST_TAG, changeList);
            sendDataToClient(tag);
        }
    }

    public void onWarehouseInventoryUpdated() {
        shouldUpdate = true;
    }

    @Override
    public ContainerCraftingRecipeMemory getCraftingMemoryContainer() {
        return containerCrafting;
    }

    @Override
    public IItemHandlerModifiable[] getInventories() {
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        if (warehouse == null) {
            return new IItemHandlerModifiable[]{new PlayerInvWrapper(player.getInventory())};
        }
        return new IItemHandlerModifiable[]{warehouse.getItemHandler(), new PlayerInvWrapper(player.getInventory())};
    }

    @Override
    public boolean pushCraftingMatrixToInventories() {
        InvWrapper craftMatrixWrapper = new InvWrapper(tileEntity.craftingRecipeMemory.craftMatrix);
        List<ItemStack> craftingItems = InventoryTools.toNonNullList(InventoryTools.getItems(craftMatrixWrapper));
        TileWarehouseBase warehouse = tileEntity.getWarehouse();
        IItemHandlerModifiable inventories = warehouse == null
                ? new PlayerInvWrapper(player.getInventory())
                : new CombinedInvWrapper(warehouse.getItemHandler(), new PlayerInvWrapper(player.getInventory()));
        if (InventoryTools.insertItems(inventories, craftingItems, true).isEmpty()) {
            List<ItemStack> remainingItems = InventoryTools.insertItems(inventories, craftingItems, false);
            InventoryTools.emptyInventory(craftMatrixWrapper);
            if (!remainingItems.isEmpty()) {
                InventoryTools.insertItems(craftMatrixWrapper, remainingItems, false);
                return false;
            }
            return true;
        }
        return false;
    }
}
