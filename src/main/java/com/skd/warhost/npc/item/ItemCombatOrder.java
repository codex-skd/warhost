package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.CombatOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** 1.12 ItemCombatOrder. */
public class ItemCombatOrder extends ItemOrders {
    public ItemCombatOrder(Properties properties) {
        super(properties);
    }

    @Override
    public List<BlockPos> getPositionsForRender(ItemStack stack) {
        List<BlockPos> positions = new ArrayList<>();
        CombatOrder order = CombatOrder.getCombatOrder(stack);
        if (order != null) {
            for (int i = 0; i < order.size(); i++) {
                positions.add(order.get(i).above());
            }
        }
        return positions;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return openOrderMenu(player, player.getItemInHand(hand), AWNPCMenus.COMBAT_ORDER.get(), "item.warhost.combat_order");
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        CombatOrder order = CombatOrder.getCombatOrder(stack);
        if (order == null) {
            return;
        }
        if (player.isShiftKeyDown()) {
            order.clear();
            order.write(stack);
        } else {
            BlockPos pos = BlockTools.getBlockClickedOn(player, player.level(), false);
            if (pos != null) {
                order.addPatrolPoint(player.level(), pos);
                order.write(stack);
                addMessage(player);
            }
        }
    }
}
