package com.skd.warhost.core.input.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.KeyMapping;

@Environment(EnvType.CLIENT)
public final class KeyContexts {
    private KeyContexts() {
    }

    public static void set(KeyMapping mapping, IKeyConflictContext context) {
        ((ContextualKeyMapping) mapping).warhost$setContext(context);
        KeyMapping.resetMapping();
    }
}
