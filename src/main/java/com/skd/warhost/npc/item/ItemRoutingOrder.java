package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.RayTraceUtils;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.RoutingOrder;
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

/** 1.12 ItemRoutingOrder. */
public class ItemRoutingOrder extends ItemOrders {
    public ItemRoutingOrder(Properties properties) {
        super(properties);
    }

    @Override
    public List<BlockPos> getPositionsForRender(ItemStack stack) {
        List<BlockPos> positions = new ArrayList<>();
        RoutingOrder order = RoutingOrder.getRoutingOrder(stack);
        if (order != null) {
            for (RoutingOrder.RoutePoint point : order.getEntries()) {
                positions.add(point.getTarget());
            }
        }
        return positions;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return openOrderMenu(player, player.getItemInHand(hand), AWNPCMenus.ROUTING_ORDER.get(), "item.warhost.routing_order");
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        RoutingOrder order = RoutingOrder.getRoutingOrder(stack);
        if (order == null) {
            return;
        }
        HitResult hit = RayTraceUtils.getPlayerTarget(player, 5, 0);
        if (hit instanceof BlockHitResult blockHit) {
            order.addRoutePoint(blockHit.getDirection(), blockHit.getBlockPos());
            order.write(stack);
            addMessage(player);
        }
    }
}
