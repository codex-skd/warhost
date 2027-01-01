package com.skd.warhost.mixin.client;

import com.skd.warhost.core.event.compat.WarhostClientEvents;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onScroll(JDD)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"),
            cancellable = true)
    private void warhost$onScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (WarhostClientEvents.MOUSE_SCROLL.invoker().onScroll(yOffset)) {
            ci.cancel();
        }
    }
}
