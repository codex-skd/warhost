package com.skd.warhost.automation.container;

import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.automation.tile.torque.TileStirlingGenerator;
import com.skd.warhost.core.container.ContainerTileBase;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.SlotItemHandler;

/** 1.12 ContainerStirlingGenerator. */
public class ContainerStirlingGenerator extends ContainerTileBase<TileStirlingGenerator> {
    public int guiHeight;
    public double energy;
    public int burnTime;
    public int burnTimeBase;

    public ContainerStirlingGenerator(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public ContainerStirlingGenerator(int containerId, Inventory inventory, BlockPos pos) {
        super(AWAutomationMenus.STIRLING_GENERATOR.get(), inventory, containerId, pos,
                ContainerLevelAccess.create(inventory.player.level(), pos),
                inventory.player.level().getBlockState(pos).getBlock());
        addSlot(new SlotItemHandler(tileEntity.fuelInventory, 0, 8 + 4 * 18, 8 + 12) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getBurnTime(RecipeType.SMELTING) > 0;
            }
        });
        guiHeight = addPlayerSlots(8 + 18 + 8 + 12 + 12) + 8;
    }

    @Override
    public void handlePacketData(CompoundTag tag) {
        if (tag.contains("energy")) {
            energy = tag.getDouble("energy");
        }
        if (tag.contains("burnTime")) {
            burnTime = tag.getInt("burnTime");
        }
        if (tag.contains("burnTimeBase")) {
            burnTimeBase = tag.getInt("burnTimeBase");
        }
        refreshGui();
    }

    @Override
    public void sendInitData() {
        sendState();
    }

    private void sendState() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("energy", energy);
        tag.putInt("burnTime", burnTime);
        tag.putInt("burnTimeBase", burnTimeBase);
        sendDataToClient(tag);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        double currentEnergy = tileEntity.getTorqueStored(null);
        int currentBurn = tileEntity.getBurnTime();
        int currentBase = tileEntity.getBurnTimeBase();
        if (currentEnergy != energy || currentBurn != burnTime || currentBase != burnTimeBase) {
            energy = currentEnergy;
            burnTime = currentBurn;
            burnTimeBase = currentBase;
            sendState();
        }
    }
}
