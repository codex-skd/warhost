package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.worksite.TileAutoCrafting;
import com.skd.warhost.core.container.ContainerCraftingRecipeMemory;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.container.ICraftingContainer;
import com.skd.warhost.core.util.InventoryTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.IItemHandlerModifiable;
import com.skd.warhost.core.inventory.compat.SlotItemHandler;
import com.skd.warhost.core.inventory.compat.CombinedInvWrapper;
import com.skd.warhost.core.inventory.compat.InvWrapper;
import com.skd.warhost.core.inventory.compat.PlayerInvWrapper;

import java.util.List;

/** 1.12 ContainerWorksiteAutoCrafting. */
public class ContainerWorksiteAutoCrafting extends ContainerTileBase<TileAutoCrafting> implements ICraftingContainer {
    private static final int BOOK_SLOT = 1;

    public final ContainerCraftingRecipeMemory containerCrafting;

    public ContainerWorksiteAutoCrafting(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerWorksiteAutoCrafting(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.WORKSITE_AUTO_CRAFTING.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        containerCrafting = new ContainerCraftingRecipeMemory(tileEntity.craftingRecipeMemory, inventory.player);
        for (Slot slot : containerCrafting.getSlots()) {
            addSlot(slot);
        }
        for (int y = 0; y < 2; y++) {
            int yPos = y * 18 + 8 + 4 * 18 + 4 + 4;
            for (int x = 0; x < 9; x++) {
                addSlot(new SlotItemHandler(tileEntity.resourceInventory, y * 9 + x, x * 18 + 8, yPos));
            }
        }
        int outputY = 8 + 3 * 18 + 4;
        for (int x = 0; x < 9; x++) {
            addSlot(new SlotItemHandler(tileEntity.outputInventory, x, x * 18 + 8, outputY) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        int playerY = 8 + 8 + 3 * 18 + 2 * 18 + 4 + 4 + 18;
        addPlayerSlots(playerY);
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("recipe")) {
            containerCrafting.handleRecipeUpdate(tag);
        }
        if (!player.level().isClientSide() && tag.contains("craft")) {
            tileEntity.tryCraftItem();
        }
    }

    @Override
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        containerCrafting.setOpening(true);
        super.initializeContents(stateId, items, carried);
        containerCrafting.setOpening(false);
    }

    public void craft() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("craft", true);
        sendDataToServer(tag);
    }

    @Override
    public ContainerCraftingRecipeMemory getCraftingMemoryContainer() {
        return containerCrafting;
    }

    @Override
    public IItemHandlerModifiable[] getInventories() {
        return new IItemHandlerModifiable[]{tileEntity.resourceInventory, tileEntity.outputInventory,
                new PlayerInvWrapper(player.getInventory())};
    }

    @Override
    public boolean pushCraftingMatrixToInventories() {
        IItemHandler craftMatrixWrapper = new InvWrapper(tileEntity.craftingRecipeMemory.craftMatrix);
        List<ItemStack> craftingItems = InventoryTools.toNonNullList(InventoryTools.getItems(craftMatrixWrapper));
        IItemHandler inventories = new CombinedInvWrapper(tileEntity.resourceInventory, new PlayerInvWrapper(player.getInventory()));
        if (InventoryTools.insertItems(inventories, craftingItems, true).isEmpty()) {
            InventoryTools.insertItems(inventories, craftingItems, false);
            InventoryTools.removeItems(craftMatrixWrapper, craftingItems);
            return true;
        }
        return false;
    }
}
