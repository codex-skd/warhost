package com.skd.warhost.vehicle.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemArmor extends ItemBaseVehicle {
    private final String tooltipName;

    public ItemArmor(Properties properties, String registryName) {
        super(properties);
        this.tooltipName = "item." + registryName + ".tooltip";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipName).withStyle(ChatFormatting.GRAY));
    }
}
