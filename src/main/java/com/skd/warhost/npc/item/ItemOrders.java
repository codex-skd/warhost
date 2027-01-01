package com.skd.warhost.npc.item;

import com.skd.warhost.core.input.IItemKeyInterface;
import com.skd.warhost.core.input.InputHandler;
import com.skd.warhost.npc.init.AWNPCMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 1.12 ItemOrders: shared behaviour of the five order items. */
public abstract class ItemOrders extends ItemBaseNPC implements IItemKeyInterface {
    protected ItemOrders(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("guistrings.npc.orders.open_gui"));
        tooltip.add(Component.translatable("guistrings.npc.orders.add_position",
                InputHandler.ALT_ITEM_USE_1.getTranslatedKeyMessage().getString()));
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    public abstract List<BlockPos> getPositionsForRender(ItemStack stack);

    protected InteractionResultHolder<ItemStack> openOrderMenu(Player player, ItemStack stack, MenuType<?> menuType, String titleKey) {
        if (!player.level().isClientSide()) {
            AWNPCMenus.openItemOrder(player, menuType, Component.translatable(titleKey));
        }
        return InteractionResultHolder.sidedSuccess(stack, player.level().isClientSide());
    }

    public void addMessage(Player player) {
        player.displayClientMessage(Component.translatable("guistrings.npc.orders.position_added"), true);
    }

    protected static InteractionHand handWithOrder(Player player, net.minecraft.world.item.Item item) {
        InteractionHand hand = com.skd.warhost.core.util.EntityTools.getHandHoldingItem(player, item);
        return hand == null ? InteractionHand.MAIN_HAND : hand;
    }

    protected static void writeToHeldOrder(Player player, ItemStack stack, Runnable writer) {
        writer.run();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
