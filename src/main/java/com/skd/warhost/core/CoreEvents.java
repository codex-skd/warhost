package com.skd.warhost.core;

import com.skd.warhost.core.event.compat.WarhostServerEvents;
import com.skd.warhost.core.gamedata.WorldData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CoreEvents {
    public static void registerEvents() {
        WarhostServerEvents.ITEM_CRAFTED.register(CoreEvents::handlePlayerFirstAWCraft);
    }

    public static void handlePlayerFirstAWCraft(Player player, ItemStack crafted) {
        if (player.level().isClientSide()) {
            return;
        }
        if (crafted.isEmpty() || crafted.getItem() == Registration.MANUAL.get()) {
            return;
        }
        if (!BuiltInRegistries.ITEM.getKey(crafted.getItem()).getNamespace().equals("warhost")) {
            return;
        }
        WorldData data = WorldData.get((ServerLevel) player.level());
        if (!data.wasPlayerGivenManual(player)) {
            ItemEntity manualDrop = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(),
                    new ItemStack(Registration.MANUAL.get()));
            manualDrop.setPickUpDelay(0);
            player.level().addFreshEntity(manualDrop);
            data.addPlayerThatWasGivenManual(player);
        }
    }

    private CoreEvents() {
    }
}
