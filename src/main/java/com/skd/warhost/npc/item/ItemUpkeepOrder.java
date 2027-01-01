package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.orders.UpkeepOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.List;

/** 1.12 ItemUpkeepOrder. */
public class ItemUpkeepOrder extends ItemOrders {
    public ItemUpkeepOrder(Properties properties) {
        super(properties);
    }

    @Override
    public List<BlockPos> getPositionsForRender(ItemStack stack) {
        return UpkeepOrder.getUpkeepOrder(stack)
                .map(order -> order.getUpkeepPosition().map(Collections::singletonList).orElse(Collections.emptyList()))
                .orElse(Collections.emptyList());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return openOrderMenu(player, player.getItemInHand(hand), AWNPCMenus.UPKEEP_ORDER.get(), "item.warhost.upkeep_order");
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        UpkeepOrder.getUpkeepOrder(stack).ifPresent(upkeepOrder -> {
            BlockPos hit = BlockTools.getBlockClickedOn(player, player.level(), false);
            if (hit != null) {
                if (upkeepOrder.addUpkeepPosition(player.level(), hit)) {
                    upkeepOrder.write(stack);
                    player.displayClientMessage(Component.translatable("guistrings.npc.upkeep_point_set"), true);
                }
            } else {
                AWNPCMenus.openItemOrder(player, AWNPCMenus.UPKEEP_ORDER.get(), Component.translatable("item.warhost.upkeep_order"));
            }
        });
    }
}
