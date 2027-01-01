package com.skd.warhost.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.skd.warhost.core.item.compat.ShieldItemMarker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyExpressionValue(
            method = "hurtCurrentlyUsedShield(F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean warhost$isShieldItem(boolean original) {
        return original || ((Player) (Object) this).getUseItem().getItem() instanceof ShieldItemMarker;
    }

    @ModifyExpressionValue(
            method = "disableShield()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;SHIELD:Lnet/minecraft/world/item/Item;", opcode = Opcodes.GETSTATIC))
    private Item warhost$shieldCooldownItem(Item original) {
        ItemStack useItem = ((Player) (Object) this).getUseItem();
        return useItem.getItem() instanceof ShieldItemMarker ? useItem.getItem() : original;
    }
}
