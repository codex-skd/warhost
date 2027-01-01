package com.skd.warhost.npc.orders;

import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.WorldTools;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.item.ItemUpkeepOrder;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

public class UpkeepOrder {
    private static final String UPKEEP_POSITION_TAG = "upkeepPosition";
    private static final String ORDERS_TAG = "orders";
    private BlockPos upkeepPosition;
    private int upkeepDimension;
    private Direction blockSide = Direction.DOWN;
    private int upkeepAmount = 6000;

    public void changeBlockSide() {
        blockSide = Direction.from3DDataValue((blockSide.get3DDataValue() + 1) % 6);
    }

    public void removeUpkeepPoint() {
        upkeepPosition = null;
        blockSide = Direction.DOWN;
        upkeepDimension = 0;
        upkeepAmount = 6000;
    }

    public void setUpkeepAmount(int amt) {
        this.upkeepAmount = amt;
    }

    public Direction getUpkeepBlockSide() {
        return blockSide;
    }

    public int getUpkeepDimension() {
        return upkeepDimension;
    }

    public Optional<BlockPos> getUpkeepPosition() {
        return Optional.ofNullable(upkeepPosition);
    }

    public final int getUpkeepAmount() {
        return upkeepAmount;
    }

    public boolean addUpkeepPosition(Level level, BlockPos pos) {
        if (WorldTools.getTile(level, pos, BlockEntity.class).map(InventoryTools::isInventory).orElse(false)) {
            if (!AWNPCStatics.npcAllowUpkeepAnyInventory
                    && !(level.getBlockState(pos).getBlock() instanceof com.skd.warhost.npc.block.BlockTownHall)) {
                return false;
            }
            upkeepPosition = pos;
            upkeepDimension = level.dimension().location().hashCode();
            blockSide = Direction.DOWN;
            upkeepAmount = 6000;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Upkeep Orders[" + upkeepPosition + "]";
    }

    public static Optional<UpkeepOrder> getUpkeepOrder(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemUpkeepOrder) {
            UpkeepOrder order = new UpkeepOrder();
            CompoundTag data = NpcItemStackNbt.getSubTag(stack, ORDERS_TAG);
            if (!data.isEmpty()) {
                order.deserializeNBT(data);
            }
            return Optional.of(order);
        }
        return Optional.empty();
    }

    public void write(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof ItemUpkeepOrder) {
            NpcItemStackNbt.putSubTag(stack, ORDERS_TAG, serializeNBT());
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (getUpkeepPosition().isPresent()) {
            tag.putLong(UPKEEP_POSITION_TAG, upkeepPosition.asLong());
            tag.putInt("dim", upkeepDimension);
            tag.putByte("side", (byte) blockSide.get3DDataValue());
            tag.putInt("upkeepAmount", upkeepAmount);
        }
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains(UPKEEP_POSITION_TAG)) {
            upkeepPosition = BlockPos.of(tag.getLong(UPKEEP_POSITION_TAG));
            upkeepDimension = tag.getInt("dim");
            blockSide = Direction.from3DDataValue(tag.getByte("side"));
            upkeepAmount = tag.getInt("upkeepAmount");
        }
    }
}
