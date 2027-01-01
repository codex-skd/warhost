package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.RayTraceUtils;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.TradeOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ItemTradeOrder. */
public class ItemTradeOrder extends ItemOrders {
    public ItemTradeOrder(Properties properties) {
        super(properties);
    }

    @Override
    public List<BlockPos> getPositionsForRender(ItemStack stack) {
        List<BlockPos> positions = new ArrayList<>();
        TradeOrder order = TradeOrder.getTradeOrder(stack);
        if (order != null && order.getRoute().size() > 0) {
            for (int i = 0; i < order.getRoute().size(); i++) {
                positions.add(order.getRoute().get(i).getPosition());
            }
        }
        return positions;
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1
                || altFunction == ItemAltFunction.ALT_FUNCTION_2
                || altFunction == ItemAltFunction.ALT_FUNCTION_3;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return openOrderMenu(player, player.getItemInHand(hand), AWNPCMenus.TRADE_ORDER.get(), "item.warhost.trade_order");
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        HitResult hit = RayTraceUtils.getPlayerTarget(player, 5, 0);
        if (!(hit instanceof BlockHitResult blockHit)) {
            return;
        }
        TradeOrder order = TradeOrder.getTradeOrder(stack);
        if (order == null) {
            return;
        }
        if (altFunction == ItemAltFunction.ALT_FUNCTION_1) {
            order.getRoute().addRoutePoint(blockHit.getBlockPos());
            order.write(stack);
        } else if (altFunction == ItemAltFunction.ALT_FUNCTION_2) {
            order.getRestockData().setDepositPoint(blockHit.getBlockPos(), blockHit.getDirection());
            order.write(stack);
        } else if (altFunction == ItemAltFunction.ALT_FUNCTION_3) {
            order.getRestockData().setWithdrawPoint(blockHit.getBlockPos(), blockHit.getDirection());
            order.write(stack);
        }
    }
}
