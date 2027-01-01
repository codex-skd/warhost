package com.skd.warhost.core.input;

import com.skd.warhost.core.event.compat.WarhostClientEvents;
import com.skd.warhost.core.input.compat.KeyContexts;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketItemMouseScroll;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashSet;
import java.util.Set;

public final class InputHandler {
    private static final String CATEGORY = "key.categories.warhost.core";
    public static final KeyMapping ALT_ITEM_USE_1 = new KeyMapping("key.warhost.alt_item_use_1", GLFW.GLFW_KEY_Z, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_2 = new KeyMapping("key.warhost.alt_item_use_2", GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_3 = new KeyMapping("key.warhost.alt_item_use_3", GLFW.GLFW_KEY_C, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_4 = new KeyMapping("key.warhost.alt_item_use_4", GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_5 = new KeyMapping("key.warhost.alt_item_use_5", GLFW.GLFW_KEY_B, CATEGORY);

    private static final Set<InputCallbackDispatcher> KEYBINDING_CALLBACKS = new LinkedHashSet<>();

    static {
        KeyContexts.set(ALT_ITEM_USE_1, ItemKeyConflictContext.INSTANCE);
        KeyContexts.set(ALT_ITEM_USE_2, ItemKeyConflictContext.INSTANCE);
        KeyContexts.set(ALT_ITEM_USE_3, ItemKeyConflictContext.INSTANCE);
        KeyContexts.set(ALT_ITEM_USE_4, ItemKeyConflictContext.INSTANCE);
        KeyContexts.set(ALT_ITEM_USE_5, ItemKeyConflictContext.INSTANCE);
    }

    private InputHandler() {
    }

    public static void initKeyBindings() {
        KeyBindingHelper.registerKeyBinding(ALT_ITEM_USE_1);
        KeyBindingHelper.registerKeyBinding(ALT_ITEM_USE_2);
        KeyBindingHelper.registerKeyBinding(ALT_ITEM_USE_3);
        KeyBindingHelper.registerKeyBinding(ALT_ITEM_USE_4);
        KeyBindingHelper.registerKeyBinding(ALT_ITEM_USE_5);
        initCallbacks();
    }

    private static void initCallbacks() {
        registerCallback(ALT_ITEM_USE_1, new ItemInputCallback(IItemKeyInterface.ItemAltFunction.ALT_FUNCTION_1));
        registerCallback(ALT_ITEM_USE_2, new ItemInputCallback(IItemKeyInterface.ItemAltFunction.ALT_FUNCTION_2));
        registerCallback(ALT_ITEM_USE_3, new ItemInputCallback(IItemKeyInterface.ItemAltFunction.ALT_FUNCTION_3));
        registerCallback(ALT_ITEM_USE_4, new ItemInputCallback(IItemKeyInterface.ItemAltFunction.ALT_FUNCTION_4));
        registerCallback(ALT_ITEM_USE_5, new ItemInputCallback(IItemKeyInterface.ItemAltFunction.ALT_FUNCTION_5));
    }

    public static void registerCallback(KeyMapping keyBinding, IInputCallback callback) {
        for (InputCallbackDispatcher dispatcher : KEYBINDING_CALLBACKS) {
            if (dispatcher.getKeyBinding().equals(keyBinding)) {
                dispatcher.addInputCallback(callback);
                return;
            }
        }
        KEYBINDING_CALLBACKS.add(new InputCallbackDispatcher(keyBinding, callback));
    }

    public static void onKeyInput(int key, int scanCode, int action, int modifiers) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.screen != null || action != GLFW.GLFW_PRESS) {
            return;
        }
        for (InputCallbackDispatcher dispatcher : KEYBINDING_CALLBACKS) {
            if (dispatcher.getKeyBinding().matches(key, scanCode)) {
                dispatcher.onKeyPressed();
            }
        }
    }

    public static boolean onMouseScroll(double deltaY) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.isShiftKeyDown() || deltaY == 0) {
            return false;
        }
        Player player = minecraft.player;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof IScrollableItem scrollable) {
            if (deltaY > 0) {
                if (scrollable.onScrollUp(player.level(), player, stack)) {
                    NetworkHandler.sendToServer(new PacketItemMouseScroll(true));
                }
            } else if (scrollable.onScrollDown(player.level(), player, stack)) {
                NetworkHandler.sendToServer(new PacketItemMouseScroll(false));
            }
            return true;
        }
        return false;
    }

    public static void registerEvents() {
        WarhostClientEvents.KEY_INPUT.register(InputHandler::onKeyInput);
        WarhostClientEvents.MOUSE_SCROLL.register(InputHandler::onMouseScroll);
    }
}
