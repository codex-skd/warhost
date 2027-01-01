package com.skd.warhost.npc;

import com.skd.warhost.npc.init.AWNPCEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = "warhost")
public final class NpcAttributes {
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        AWNPCEntities.registerAttributes(event);
    }

    private NpcAttributes() {
    }
}
