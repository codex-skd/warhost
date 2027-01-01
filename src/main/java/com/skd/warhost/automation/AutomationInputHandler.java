package com.skd.warhost.automation;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.core.input.InputHandler;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/** 1.12 AutomationInputHandler: toggles work-bounds rendering. */
public final class AutomationInputHandler {
    private static final String KEYBIND_CATEGORY = "key.categories.warhost.automation";
    public static final KeyMapping TOGGLE_WORKBOUNDS_RENDER =
            new KeyMapping("key.warhost.toggle_workbounds_render", GLFW.GLFW_KEY_F8, KEYBIND_CATEGORY);

    public static void initKeyBindings() {
        KeyBindingHelper.registerKeyBinding(TOGGLE_WORKBOUNDS_RENDER);
        InputHandler.registerCallback(TOGGLE_WORKBOUNDS_RENDER,
                () -> AWAutomationStatics.renderWorkBounds = !AWAutomationStatics.renderWorkBounds);
    }

    private AutomationInputHandler() {
    }
}
