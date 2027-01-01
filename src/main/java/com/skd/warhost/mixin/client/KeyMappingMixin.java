package com.skd.warhost.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.skd.warhost.core.input.compat.ContextualKeyMapping;
import com.skd.warhost.core.input.compat.IKeyConflictContext;
import com.skd.warhost.core.input.compat.KeyConflictContext;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements ContextualKeyMapping {
    @Shadow
    @Final
    private static Map<String, KeyMapping> ALL;

    @Shadow
    private InputConstants.Key key;

    @Shadow
    private int clickCount;

    @Shadow
    public abstract void setDown(boolean value);

    @Unique
    @Nullable
    private IKeyConflictContext warhost$context;

    @WrapOperation(
            method = "resetMapping()V",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object warhost$putContextualMapping(Map<InputConstants.Key, KeyMapping> map, Object key, Object mapping, Operation<Object> original) {
        if (mapping instanceof ContextualKeyMapping contextual && contextual.warhost$getContext() != null) {
            return null;
        }
        return original.call(map, key, mapping);
    }

    @Inject(method = "click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V", at = @At("TAIL"))
    private static void warhost$clickContextual(InputConstants.Key key, CallbackInfo ci) {
        for (KeyMapping mapping : ALL.values()) {
            if (mapping instanceof ContextualKeyMapping contextual) {
                IKeyConflictContext context = contextual.warhost$getContext();
                if (context != null && contextual.warhost$getKey().equals(key) && context.isActive()) {
                    contextual.warhost$incrementClickCount();
                }
            }
        }
    }

    @Inject(method = "set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", at = @At("TAIL"))
    private static void warhost$setContextual(InputConstants.Key key, boolean held, CallbackInfo ci) {
        for (KeyMapping mapping : ALL.values()) {
            if (mapping instanceof ContextualKeyMapping contextual) {
                IKeyConflictContext context = contextual.warhost$getContext();
                if (context != null && contextual.warhost$getKey().equals(key)) {
                    if (held) {
                        if (context.isActive()) {
                            contextual.warhost$setDown(true);
                        }
                    } else {
                        contextual.warhost$setDown(false);
                    }
                }
            }
        }
    }

    @ModifyReturnValue(method = "isDown()Z", at = @At("RETURN"))
    private boolean warhost$isDown(boolean original) {
        IKeyConflictContext context = this.warhost$context;
        return original && (context == null || context.isActive());
    }

    @ModifyReturnValue(method = "same(Lnet/minecraft/client/KeyMapping;)Z", at = @At("RETURN"))
    private boolean warhost$sameContext(boolean original, KeyMapping other) {
        IKeyConflictContext a = this.warhost$context;
        IKeyConflictContext b = other instanceof ContextualKeyMapping contextual ? contextual.warhost$getContext() : null;
        if (a == null && b == null) {
            return original;
        }
        if (a == null) {
            a = KeyConflictContext.IN_GAME;
        }
        if (b == null) {
            b = KeyConflictContext.IN_GAME;
        }
        return original && (a.conflicts(b) || b.conflicts(a));
    }

    @Unique
    @Override
    public IKeyConflictContext warhost$getContext() {
        return this.warhost$context;
    }

    @Unique
    @Override
    public void warhost$setContext(IKeyConflictContext context) {
        this.warhost$context = context;
    }

    @Unique
    @Override
    public InputConstants.Key warhost$getKey() {
        return this.key;
    }

    @Unique
    @Override
    public void warhost$incrementClickCount() {
        this.clickCount++;
    }

    @Unique
    @Override
    public void warhost$setDown(boolean value) {
        this.setDown(value);
    }
}
