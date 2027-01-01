package com.skd.warhost.structure.block.entity;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.core.tile.CraftingRecipeMemory;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileEngineeringStation extends BlockEntity implements MenuProvider, Container, IRotatableTile {
    private final SimpleContainer inventory = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            TileEngineeringStation.this.setChanged();
        }
    };
    public final CraftingRecipeMemory craftingRecipeMemory = new CraftingRecipeMemory(this);
    public final ItemStackHandler extraSlots = new ItemStackHandler(18) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private Direction facing = Direction.NORTH;

    public TileEngineeringStation(BlockPos pos, BlockState state) {
        super(Registration.ENGINEERING_STATION_BE.get(), pos, state);
    }

    public Container getInventory() {
        return this.inventory;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inventory.getItems(), registries);
        craftingRecipeMemory.writeToNBT(tag, registries);
        tag.put("extraInventory", extraSlots.serializeNBT(registries));
        tag.putInt("facing", facing.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.inventory.getItems(), registries);
        craftingRecipeMemory.readFromNBT(tag, registries);
        extraSlots.deserializeNBT(registries, tag.getCompound("extraInventory"));
        facing = Direction.values()[tag.getInt("facing") % Direction.values().length];
    }

    public void onBlockBreak() {
        if (this.level != null) {
            craftingRecipeMemory.dropInventory();
            InventoryTools.dropItemsInWorld(this.level, extraSlots, this.worldPosition);
        }
    }

    @Override
    public Direction getPrimaryFacing() {
        return facing;
    }

    @Override
    public void setPrimaryFacing(Direction face) {
        this.facing = face;
        BlockTools.notifyBlockUpdate(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.warhost.engineering_station");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        ContainerLevelAccess access = this.level != null ? ContainerLevelAccess.create(this.level, this.worldPosition) : ContainerLevelAccess.NULL;
        return new ContainerEngineeringStation(containerId, inventory, this.worldPosition);
    }

    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }
}
