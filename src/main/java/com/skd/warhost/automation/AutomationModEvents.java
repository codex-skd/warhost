package com.skd.warhost.automation;

import com.skd.warhost.automation.chunkloader.AWChunkLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AutomationModEvents {
    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AWChunkLoader::register);
    }

    private AutomationModEvents() {
    }
}
