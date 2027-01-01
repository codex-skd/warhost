package com.skd.warhost.core.input;

import net.minecraft.client.KeyMapping;

import java.util.LinkedHashSet;
import java.util.Set;

class InputCallbackDispatcher {
    private final Set<IInputCallback> inputCallbacks = new LinkedHashSet<>();
    private final KeyMapping keyBinding;

    InputCallbackDispatcher(KeyMapping keyBinding, IInputCallback initialCallback) {
        this.keyBinding = keyBinding;
        this.inputCallbacks.add(initialCallback);
    }

    KeyMapping getKeyBinding() {
        return keyBinding;
    }

    void addInputCallback(IInputCallback inputCallback) {
        inputCallbacks.add(inputCallback);
    }

    void onKeyPressed() {
        inputCallbacks.forEach(IInputCallback::onKeyPressed);
    }
}
