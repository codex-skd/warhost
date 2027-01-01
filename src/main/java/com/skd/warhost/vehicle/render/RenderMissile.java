package com.skd.warhost.vehicle.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.missiles.MissileBase;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import com.skd.warhost.vehicle.render.missile.RenderArrow;
import com.skd.warhost.vehicle.render.missile.RenderMissileBase;
import com.skd.warhost.vehicle.render.missile.RenderShot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class RenderMissile extends EntityRenderer<MissileBase> {
    private final Map<IAmmo, RenderMissileBase> missileRenders = new HashMap<>();
    private final RenderArrow arrowRender = new RenderArrow();
    private final RenderShot shotRender = new RenderShot();

    public RenderMissile(EntityRendererProvider.Context context) {
        super(context);
        IAmmo[] shotAmmo = {
                AmmoRegistry.ammoStoneShot10, AmmoRegistry.ammoStoneShot15, AmmoRegistry.ammoStoneShot30,
                AmmoRegistry.ammoStoneShot45, AmmoRegistry.ammoFireShot10, AmmoRegistry.ammoFireShot15,
                AmmoRegistry.ammoFireShot30, AmmoRegistry.ammoFireShot45, AmmoRegistry.ammoClusterShot10,
                AmmoRegistry.ammoClusterShot15, AmmoRegistry.ammoClusterShot30, AmmoRegistry.ammoClusterShot45,
                AmmoRegistry.ammoPebbleShot10, AmmoRegistry.ammoPebbleShot15, AmmoRegistry.ammoPebbleShot30,
                AmmoRegistry.ammoPebbleShot45, AmmoRegistry.ammoNapalm10, AmmoRegistry.ammoNapalm15,
                AmmoRegistry.ammoNapalm30, AmmoRegistry.ammoNapalm45, AmmoRegistry.ammoExplosive10,
                AmmoRegistry.ammoExplosive15, AmmoRegistry.ammoExplosive30, AmmoRegistry.ammoExplosive45,
                AmmoRegistry.ammoHE10, AmmoRegistry.ammoHE15, AmmoRegistry.ammoHE30, AmmoRegistry.ammoHE45,
                AmmoRegistry.ammoIronShot5, AmmoRegistry.ammoIronShot10, AmmoRegistry.ammoIronShot15,
                AmmoRegistry.ammoIronShot25, AmmoRegistry.ammoGrapeShot5, AmmoRegistry.ammoGrapeShot10,
                AmmoRegistry.ammoGrapeShot15, AmmoRegistry.ammoGrapeShot25, AmmoRegistry.ammoCanisterShot5,
                AmmoRegistry.ammoCanisterShot10, AmmoRegistry.ammoCanisterShot15, AmmoRegistry.ammoCanisterShot25,
                AmmoRegistry.ammoBallShot, AmmoRegistry.ammoBallIronShot
        };
        for (IAmmo ammo : shotAmmo) {
            missileRenders.put(ammo, shotRender);
        }
        IAmmo[] arrowAmmo = {
                AmmoRegistry.ammoArrow, AmmoRegistry.ammoRocket, AmmoRegistry.ammoHwachaRocketFlame,
                AmmoRegistry.ammoHwachaRocketExplosive, AmmoRegistry.ammoHwachaRocketAirburst,
                AmmoRegistry.ammoBallistaBolt, AmmoRegistry.ammoBallistaBoltExplosive,
                AmmoRegistry.ammoBallistaBoltFlame, AmmoRegistry.ammoBallistaBoltIron
        };
        for (IAmmo ammo : arrowAmmo) {
            missileRenders.put(ammo, arrowRender);
        }
    }

    @Override
    public void render(MissileBase missile, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource bufferSource, int packedLight) {
        RenderMissileBase render = missileRenders.get(missile.ammoType);
        if (render == null) {
            render = shotRender;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(entityYaw - 90));
        pose.mulPose(Axis.XP.rotationDegrees(missile.getXRot() - 90));
        pose.scale(-1, -1, 1);
        float scale = missile.ammoType.getRenderScale();
        pose.scale(scale, scale, scale);
        render.renderMissile(missile, missile.ammoType, pose,
                bufferSource.getBuffer(RenderType.entityCutoutNoCull(missile.getTexture())),
                packedLight, OverlayTexture.NO_OVERLAY, partialTicks);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileBase entity) {
        return entity.getTexture();
    }
}
