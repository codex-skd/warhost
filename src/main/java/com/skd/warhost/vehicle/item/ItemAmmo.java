package com.skd.warhost.vehicle.item;

import com.skd.warhost.vehicle.missiles.IAmmo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemAmmo extends ItemBaseVehicle {
    private final IAmmo ammo;

    public ItemAmmo(Properties properties, String registryName, IAmmo ammo) {
        super(properties);
        this.ammo = ammo;
    }

    public IAmmo getAmmoType() {
        return ammo;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item." + ammo.getRegistryName().getPath() + ".tooltip").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item." + ammo.getRegistryName().getPath() + ".tooltipVehicleList").withStyle(ChatFormatting.GRAY));
    }
}
