package com.skd.warhost.vehicle.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemMisc extends ItemBaseVehicle {
    private final String itemTypeTooltip;

    public ItemMisc(Properties properties, String regName, VehicleItemType itemType) {
        super(properties);
        this.itemTypeTooltip = "item." + itemType.getItemTypeString() + ".tooltip";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(itemTypeTooltip).withStyle(ChatFormatting.GRAY));
    }

    public enum VehicleItemType {
        AMMO_MATERIAL("ammo_material"),
        VEHICLE_COMPONENT("vehicle_component");

        private final String itemType;

        VehicleItemType(String itemType) {
            this.itemType = itemType;
        }

        public String getItemTypeString() {
            return itemType;
        }
    }
}
