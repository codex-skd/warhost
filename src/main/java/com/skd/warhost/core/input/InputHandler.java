package com.skd.warhost.core.input;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketItemMouseScroll;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class InputHandler {
    private static final String CATEGORY = "key.categories.warhost.core";
    public static final KeyMapping ALT_ITEM_USE_1 = new KeyMapping("key.warhost.alt_item_use_1", GLFW.GLFW_KEY_Z, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_2 = new KeyMapping("key.warhost.alt_item_use_2", GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_3 = new KeyMapping("key.warhost.alt_item_use_3", GLFW.GLFW_KEY_C, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_4 = new KeyMapping("key.warhost.alt_item_use_4", GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping ALT_ITEM_USE_5 = new KeyMapping("key.warhost.alt_item_use_5", GLFW.GLFW_KEY_B, CATEGORY);

    private static final Set<InputCallbackDispatcher> KEYBINDING_CALLBACKS = new LinkedHashSet<>();

    static {
        ALT_ITEM_USE_1.setKeyConflictContext(ItemKeyConflictContext.INSTANCE);
        ALT_ITEM_USE_2.setKeyConflictContext(ItemKeyConflictContext.INSTANCE);
        ALT_ITEM_USE_3.setKeyConflictContext(ItemKeyConflictContext.INSTANCE);
        ALT_ITEM_USE_4.setKeyConflictContext(ItemKeyConflictContext.INSTANCE);
        ALT_ITEM_USE_5.setKeyConflictContext(ItemKeyConflictContext.INSTANCE);
    }

    private InputHandler() {
    }

    public static void initKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(ALT_ITEM_USE_1);
        event.register(ALT_ITEM_USE_2);
        event.register(ALT_ITEM_USE_3);
        event.register(ALT_ITEM_USE_4);
        event.register(ALT_ITEM_USE_5);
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

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.screen != null || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        for (InputCallbackDispatcher dispatcher : KEYBINDING_CALLBACKS) {
            if (dispatcher.getKeyBinding().matches(event.getKey(), event.getScanCode())) {
                dispatcher.onKeyPressed();
            }
        }
    }

    @SubscribeEvent
    public static void onMouseEvent(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.isShiftKeyDown() || event.getDeltaY() == 0) {
            return;
        }
        Player player = minecraft.player;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof IScrollableItem scrollable) {
            if (event.getDeltaY() > 0) {
                if (scrollable.onScrollUp(player.level(), player, stack)) {
                    NetworkHandler.sendToServer(new PacketItemMouseScroll(true));
                }
            } else if (scrollable.onScrollDown(player.level(), player, stack)) {
                NetworkHandler.sendToServer(new PacketItemMouseScroll(false));
            }
            event.setCanceled(true);
        }
    }
}
