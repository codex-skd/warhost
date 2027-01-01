package com.skd.warhost.core.client;

import com.skd.warhost.core.item.ItemResearchNotes;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Client-only bridge for item tooltips. Kept out of the common item class so dedicated servers
 * never resolve client classes while loading the item registry.
 */
public final class ClientResearchHelper {
    public static boolean isKnown(ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        String research = ItemResearchNotes.getResearchName(stack);
        return player != null && research != null
                && ResearchTracker.INSTANCE.hasPlayerCompleted(player.level(), player.getScoreboardName(), research);
    }

    private ClientResearchHelper() {
    }
}
