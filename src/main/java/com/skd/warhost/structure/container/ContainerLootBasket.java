package com.skd.warhost.structure.container;

import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.structure.init.AWStructureMenus;
import com.skd.warhost.structure.tile.TileLootBasket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import com.skd.warhost.core.inventory.compat.InvWrapper;

import java.util.Optional;

/** Loot basket inventory (1.12 ContainerLootBasket). */
public class ContainerLootBasket extends ContainerTileBase<TileLootBasket> {
    public ContainerLootBasket(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerLootBasket(int containerId, Inventory inventory, BlockPos pos) {
        super(AWStructureMenus.LOOT_BASKET.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                com.skd.warhost.core.Registration.LOOT_BASKET.get());
        int yBase = 18;
        int xBase = 8;
        for (int slot = 0; slot < tileEntity.getContainerSize(); slot++) {
            addSlot(new Slot(tileEntity, slot, xBase + (slot % 9) * 18, yBase + (slot / 9) * 18));
        }
        addPlayerSlots(xBase, yBase + (tileEntity.getContainerSize() / 9) * 18 + 13, 4);
    }

    public Optional<IItemHandler> getItemHandler() {
        return Optional.of(new InvWrapper(tileEntity));
    }
}
