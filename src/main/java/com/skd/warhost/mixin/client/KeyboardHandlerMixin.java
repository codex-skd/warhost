package com.skd.warhost.mixin.client;

import com.skd.warhost.core.event.compat.WarhostClientEvents;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress(JIIII)V", at = @At("TAIL"))
    private void warhost$keyPress(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        WarhostClientEvents.KEY_INPUT.invoker().onKey(key, scanCode, action, modifiers);
    }
}
