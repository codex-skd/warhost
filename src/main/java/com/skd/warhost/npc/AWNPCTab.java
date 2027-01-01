package com.skd.warhost.npc;

import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.item.ItemBardInstrument;
import com.skd.warhost.npc.item.ItemCommandBaton;
import com.skd.warhost.npc.item.ItemNpcSpawner;
import com.skd.warhost.npc.item.ItemOrders;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** 1.12 AWNPCTab ordering, exposed as a helper for the shared Warhost creative tab. */
public final class AWNPCTab {
    private AWNPCTab() {
    }

    public static void addItems(CreativeModeTab.Output output) {
        output.accept(AWNPCBlocks.TOWN_HALL_ITEM.get());
        for (var holder : AWNPCItems.ITEMS.getEntries()) {
            if (holder.get() instanceof ItemOrders) {
                output.accept(holder.get());
            }
        }
        for (var holder : AWNPCItems.ITEMS.getEntries()) {
            if (holder.get() instanceof ItemCommandBaton) {
                output.accept(holder.get());
            }
        }
        for (ItemStack stack : ItemBardInstrument.getDisplayItems()) {
            output.accept(stack);
        }
        for (ItemStack stack : ItemNpcSpawner.getDisplayItems()) {
            output.accept(stack);
        }
        for (var holder : AWNPCItems.ITEMS.getEntries()) {
            if (!(holder.get() instanceof ItemOrders) && !(holder.get() instanceof ItemCommandBaton)
                    && !(holder.get() instanceof ItemNpcSpawner)
                    && holder.get() != AWNPCItems.BARD_INSTRUMENT.get()
                    && holder.get() != AWNPCItems.COIN.get()) {
                output.accept(holder.get());
            }
        }
        for (ItemStack stack : com.skd.warhost.npc.item.ItemCoin.getDisplayItems()) {
            output.accept(stack);
        }
    }
}
