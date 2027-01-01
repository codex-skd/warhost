package com.skd.warhost.npc.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** 1.12 ItemMacuahuitl: iron sword repaired with obsidian. */
public class ItemMacuahuitl extends SwordItem {
    private final Tier material;

    public ItemMacuahuitl(Tier material) {
        super(material, new Item.Properties().stacksTo(1).durability(material.getUses() - 100)
                .rarity(Rarity.EPIC));
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.macuahuitl.tooltip"));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Blocks.OBSIDIAN.asItem()) || material.getRepairIngredient().test(repair)
                || super.isValidRepairItem(toRepair, repair);
    }
}
