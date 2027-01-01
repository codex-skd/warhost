package com.skd.warhost.vehicle.render;

import com.skd.warhost.core.util.Trig;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.VehicleMovementType;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = "warhost", value = Dist.CLIENT)
public class RenderOverlay {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!AWVehicleStatics.clientSettings.renderOverlay) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null || !(mc.player.getVehicle() instanceof VehicleBase vehicle)) {
            return;
        }
        renderVehicleOverlay(event.getGuiGraphics(), vehicle, mc);
    }

    private static void renderVehicleOverlay(GuiGraphics graphics, VehicleBase vehicle, Minecraft mc) {
        int white = 0xFFFFFFFF;
        int red = 0xFFFF0000;
        if (vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR1
                || vehicle.vehicleType.getMovementType() == VehicleMovementType.AIR2) {
            draw(graphics, mc, "Throttle: " + vehicle.moveHelper.throttle, 10, 10, white);
            draw(graphics, mc, "Pitch: " + vehicle.getXRot(), 10, 20, white);
            draw(graphics, mc, "Climb Rate: " + vehicle.getDeltaMovement().y * 20, 10, 30, white);
            draw(graphics, mc, "Elevation: " + vehicle.getY(), 10, 40, white);
        } else {
            draw(graphics, mc, "Range: " + vehicle.firingHelper.clientHitRange, 10, 10, white);
            draw(graphics, mc, "Pitch: " + vehicle.firingHelper.clientTurretPitch, 10, 20, white);
            draw(graphics, mc, "Yaw: " + vehicle.firingHelper.clientTurretYaw, 10, 30, white);
            draw(graphics, mc, "Velocity: " + vehicle.firingHelper.clientLaunchSpeed, 10, 40, white);
        }
        IAmmo ammo = vehicle.ammoHelper.getCurrentAmmoType();
        if (ammo != null) {
            int count = vehicle.ammoHelper.getCurrentAmmoCount();
            draw(graphics, mc, "Ammo: " + Component.translatable("item." + ammo.getRegistryName().getPath() + ".name").getString(),
                    10, 50, count > 0 ? white : red);
            draw(graphics, mc, "Count: " + count, 10, 60, count > 0 ? white : red);
        } else {
            draw(graphics, mc, "No Ammo Selected", 10, 50, red);
        }
        if (AWVehicleStatics.clientSettings.renderAdvOverlay) {
            float velocity = Trig.getVelocity(vehicle.getDeltaMovement().x, 0, vehicle.getDeltaMovement().z);
            draw(graphics, mc, "Velocity: " + velocity * 20.f + "m/s  max: " + vehicle.currentForwardSpeedMax * 20, 10, 70, white);
            draw(graphics, mc, "Yaw Rate: " + vehicle.moveHelper.getRotationSpeed() * 20.f, 10, 80, white);
        }
    }

    private static void draw(GuiGraphics graphics, Minecraft mc, String text, int x, int y, int color) {
        graphics.drawString(mc.font, text, x, y, color, true);
    }

    @SuppressWarnings("unused")
    private static String ammoName(IAmmo ammo) {
        return AmmoRegistry.getItemForAmmo(ammo) == null ? "" : ammo.getRegistryName().toString();
    }
}
