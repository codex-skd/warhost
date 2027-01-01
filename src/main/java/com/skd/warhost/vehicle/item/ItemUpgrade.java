package com.skd.warhost.vehicle.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemUpgrade extends ItemBaseVehicle {
    private final String tooltipName;

    public ItemUpgrade(Properties properties, String registryName) {
        super(properties);
        this.tooltipName = "item." + registryName + ".tooltip";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipName).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.vehicle_upgrade_tooltip").withStyle(ChatFormatting.GRAY));
    }
}
