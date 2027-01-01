package com.skd.warhost.mixin;

import com.skd.warhost.core.event.compat.WarhostServerEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
    @Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("HEAD"), cancellable = true)
    private void warhost$allowEntityJoin(EntityAccess entityAccess, boolean existing, CallbackInfoReturnable<Boolean> cir) {
        if (entityAccess instanceof Entity entity
                && !WarhostServerEvents.ALLOW_ENTITY_JOIN.invoker().allow(entity, entity.level())) {
            cir.setReturnValue(false);
        }
    }
}
