package com.skd.warhost.npc;

import com.skd.warhost.npc.init.AWNPCEntities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NpcAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        AWNPCEntities.registerAttributes(event);
    }

    private NpcAttributes() {
    }
}
