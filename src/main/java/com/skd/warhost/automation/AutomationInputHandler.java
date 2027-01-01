package com.skd.warhost.automation;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.input.InputHandler;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/** 1.12 AutomationInputHandler: toggles work-bounds rendering. */
public final class AutomationInputHandler {
    private static final String KEYBIND_CATEGORY = "key.categories.warhost.automation";
    public static final KeyMapping TOGGLE_WORKBOUNDS_RENDER =
            new KeyMapping("key.warhost.toggle_workbounds_render", GLFW.GLFW_KEY_F8, KEYBIND_CATEGORY);

    public static void initKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_WORKBOUNDS_RENDER);
        InputHandler.registerCallback(TOGGLE_WORKBOUNDS_RENDER,
                () -> AWAutomationStatics.renderWorkBounds = !AWAutomationStatics.renderWorkBounds);
    }

    private AutomationInputHandler() {
    }
}
