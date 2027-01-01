package com.skd.warhost.vehicle.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

/**
 * A small compatibility wrapper for the 1.12 ModelRenderer used by the original vehicle
 * models. Geometry is baked through LayerDefinition/ModelPart; the wrapper only keeps the
 * 1.12 field names (rotationPoint*, rotateAngle*, offset*) so the model sources stay a
 * literal port (same boxes, pivots, order and animation values).
 */
public class VehiclePart {
    public float rotationPointX;
    public float rotationPointY;
    public float rotationPointZ;
    public float rotateAngleX;
    public float rotateAngleY;
    public float rotateAngleZ;
    public float offsetX;
    public float offsetY;
    public float offsetZ;
    public boolean mirror;
    public boolean showModel = true;

    private final List<float[]> boxes = new ArrayList<>();
    private final List<VehiclePart> children = new ArrayList<>();
    private int texU;
    private int texV;
    private int texW = 64;
    private int texH = 32;
    private ModelPart baked;

    public VehiclePart(int texU, int texV) {
        this.texU = texU;
        this.texV = texV;
    }

    public VehiclePart addBox(float x, float y, float z, float sizeX, float sizeY, float sizeZ) {
        boxes.add(new float[]{x, y, z, sizeX, sizeY, sizeZ});
        return this;
    }

    public VehiclePart setTextureOffset(int u, int v) {
        this.texU = u;
        this.texV = v;
        return this;
    }

    public VehiclePart setTextureSize(int width, int height) {
        this.texW = width;
        this.texH = height;
        return this;
    }

    public VehiclePart setRotationPoint(float x, float y, float z) {
        this.rotationPointX = x;
        this.rotationPointY = y;
        this.rotationPointZ = z;
        return this;
    }

    public void addChild(VehiclePart child) {
        this.children.add(child);
    }

    public void render(PoseStack pose, VertexConsumer buffer, int light, int overlay, float scale) {
        if (!showModel) {
            return;
        }
        this.bake();
        pose.pushPose();
        pose.translate((rotationPointX + offsetX) * scale, (rotationPointY + offsetY) * scale, (rotationPointZ + offsetZ) * scale);
        if (rotateAngleZ != 0.0F) {
            pose.mulPose(com.mojang.math.Axis.ZP.rotation(rotateAngleZ));
        }
        if (rotateAngleY != 0.0F) {
            pose.mulPose(com.mojang.math.Axis.YP.rotation(rotateAngleY));
        }
        if (rotateAngleX != 0.0F) {
            pose.mulPose(com.mojang.math.Axis.XP.rotation(rotateAngleX));
        }
        baked.render(pose, buffer, light, overlay);
        for (VehiclePart child : children) {
            child.render(pose, buffer, light, overlay, scale);
        }
        pose.popPose();
    }

    private void bake() {
        if (baked != null) {
            return;
        }
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder cubes = CubeListBuilder.create().texOffs(texU, texV);
        if (mirror) {
            cubes.mirror();
        }
        for (float[] box : boxes) {
            cubes.addBox(box[0], box[1], box[2], box[3], box[4], box[5]);
        }
        root.addOrReplaceChild("part", cubes, PartPose.ZERO);
        this.baked = LayerDefinition.create(mesh, Math.max(1, texW), Math.max(1, texH)).bakeRoot().getChild("part");
    }
}
