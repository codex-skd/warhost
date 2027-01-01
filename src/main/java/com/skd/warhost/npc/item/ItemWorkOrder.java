package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.WorkOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ItemWorkOrder. */
public class ItemWorkOrder extends ItemOrders {
    public ItemWorkOrder(Properties properties) {
        super(properties);
    }

    @Override
    public List<BlockPos> getPositionsForRender(ItemStack stack) {
        List<BlockPos> positions = new ArrayList<>();
        WorkOrder order = WorkOrder.getWorkOrder(stack);
        if (order != null) {
            for (WorkOrder.WorkEntry entry : order.getEntries()) {
                positions.add(entry.getPosition());
            }
        }
        return positions;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return openOrderMenu(player, player.getItemInHand(hand), AWNPCMenus.WORK_ORDER.get(), "item.warhost.work_order");
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        WorkOrder order = WorkOrder.getWorkOrder(stack);
        if (order == null) {
            return;
        }
        BlockPos hit = BlockTools.getBlockClickedOn(player, player.level(), false);
        if (order.addWorkPosition(player.level(), hit)) {
            order.write(stack);
            addMessage(player);
        } else {
            AWNPCMenus.openItemOrder(player, AWNPCMenus.WORK_ORDER.get(), Component.translatable("item.warhost.work_order"));
        }
    }
}
