package com.skd.warhost.npc.client;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.npc.item.IExtendedReachWeapon;
import com.skd.warhost.npc.network.PacketExtendedReachAttack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;

/** 1.12 IExtendedReachWeapon.MouseClickHandler, moved to the NeoForge input event. */
@Mod.EventBusSubscriber(modid = "warhost", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NpcExtendedReachHandler {
    private NpcExtendedReachHandler() {
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IExtendedReachWeapon weapon)) {
            return;
        }
        EntityHitResult hit = getMouseOverExtended(player, weapon.getReach());
        if (hit != null && hit.getEntity() != player && hit.getEntity().isPickable()) {
            NetworkHandler.sendToServer(new PacketExtendedReachAttack(hit.getEntity().getId()));
            event.setSwingHand(true);
            event.setCanceled(true);
        }
    }

    private static EntityHitResult getMouseOverExtended(LocalPlayer player, float reach) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(reach));
        AABB box = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D);
        EntityHitResult result = ProjectileUtil.getEntityHitResult(player, eye, end, box,
                entity -> !entity.isSpectator() && entity.isPickable(), reach * reach);
        return result != null && result.getEntity() != player ? result : null;
    }
}
