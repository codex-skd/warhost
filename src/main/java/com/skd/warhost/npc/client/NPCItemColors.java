package com.skd.warhost.npc.client;

import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.npc.registry.FactionRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

/** 1.12 NPCItemColors plus the 1.21 shield blocking model property. */
@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NPCItemColors {
    public static final int FACTION_TOP_COLOR = 0xEF5757;

    private NPCItemColors() {
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 1) {
                String factionName = com.skd.warhost.npc.item.ItemNpcSpawner.getFaction(stack);
                return FactionRegistry.getFactionNames().contains(factionName)
                        ? FactionRegistry.getFaction(factionName).getColor() : -1;
            } else if (tintIndex == 2) {
                String factionName = com.skd.warhost.npc.item.ItemNpcSpawner.getFaction(stack);
                return FactionRegistry.getFactionNames().contains(factionName) ? FACTION_TOP_COLOR : -1;
            }
            return -1;
        }, AWNPCItems.NPC_SPAWNER.get());

        event.register((stack, tintIndex) ->
                com.skd.warhost.npc.item.ItemCoin.getMetal(stack).getColor(), AWNPCItems.COIN.get());
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            com.skd.warhost.structure.client.GateItemProperties.register();
            ResourceLocation blocking = ResourceLocation.withDefaultNamespace("blocking");
            registerBlocking(AWNPCItems.WOODEN_SHIELD.get(), blocking);
            registerBlocking(AWNPCItems.STONE_SHIELD.get(), blocking);
            registerBlocking(AWNPCItems.IRON_SHIELD.get(), blocking);
            registerBlocking(AWNPCItems.GOLD_SHIELD.get(), blocking);
            registerBlocking(AWNPCItems.DIAMOND_SHIELD.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_TRIBAL_1.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_TRIBAL_2.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_1.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_2.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_3.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_4.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_5.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_ROUND_6.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_WITCHBANE_1.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_WITCHBANE_2.get(), blocking);
            registerBlocking(AWNPCItems.SHIELD_BUFFLOKA.get(), blocking);
        });
    }

    private static void registerBlocking(net.minecraft.world.item.Item item, ResourceLocation blocking) {
        net.minecraft.client.renderer.item.ItemProperties.register(item, blocking,
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }
}
