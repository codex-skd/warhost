package com.skd.warhost.core;

import com.skd.warhost.core.gamedata.WorldData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CoreEvents {
    @SubscribeEvent
    public static void handlePlayerFirstAWCraft(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        ItemStack crafted = event.getCrafting();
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
