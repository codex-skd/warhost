package com.skd.warhost.core.item;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.container.ContainerBackpack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

public class ItemBackpack extends ItemBaseCore {
    public static final String SIZE_TAG = "backpackSize";

    public ItemBackpack(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int getSize(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Math.max(0, Math.min(3, tag.getInt(SIZE_TAG)));
    }

    public static int getSlots(ItemStack stack) {
        return (getSize(stack) + 1) * 9;
    }

    public static ItemStack createWithSize(Item item, int size) {
        ItemStack stack = new ItemStack(item);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(SIZE_TAG, Math.max(0, Math.min(3, size))));
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ContainerBackpack(id, inventory, hand),
                    Component.translatable("container.warhost.backpack")), buffer -> buffer.writeBoolean(hand == InteractionHand.MAIN_HAND));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("guistrings.core.backpack.size", getSlots(stack)));
        tooltipComponents.add(Component.translatable("guistrings.core.backpack.click_to_open"));
    }
}
