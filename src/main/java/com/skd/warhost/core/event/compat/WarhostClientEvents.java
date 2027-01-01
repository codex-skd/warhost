package com.skd.warhost.core.event.compat;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class WarhostClientEvents {
    @FunctionalInterface
    public interface KeyInput {
        void onKey(int key, int scanCode, int action, int modifiers);
    }

    @FunctionalInterface
    public interface MouseScroll {
        boolean onScroll(double deltaY);
    }

    public static final Event<KeyInput> KEY_INPUT = EventFactory.createArrayBacked(
            KeyInput.class, listeners -> (key, scanCode, action, modifiers) -> {
                for (KeyInput listener : listeners) {
                    listener.onKey(key, scanCode, action, modifiers);
                }
            });

    public static final Event<MouseScroll> MOUSE_SCROLL = EventFactory.createArrayBacked(
            MouseScroll.class, listeners -> deltaY -> {
                for (MouseScroll listener : listeners) {
                    if (listener.onScroll(deltaY)) {
                        return true;
                    }
                }
                return false;
            });

    private WarhostClientEvents() {
    }
}
