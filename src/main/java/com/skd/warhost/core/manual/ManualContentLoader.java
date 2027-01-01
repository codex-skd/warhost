package com.skd.warhost.core.manual;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class ManualContentLoader implements ResourceManagerReloadListener {
    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        ManualContentRegistry.clearContents();
        ManualContentRegistry.reload();
    }

    @Override
    public String getName() {
        return "warhost_manual";
    }
}
