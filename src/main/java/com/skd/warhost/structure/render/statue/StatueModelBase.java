package com.skd.warhost.structure.render.statue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.structure.tile.EntityStatueInfo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Bone structure shared by the original biped/guardian/vex statue models (1.12 StatueModelBase). */
public class StatueModelBase extends EntityModel<Entity> implements IStatueModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("warhost", "statue"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

    private final ModelPart root;
    private final Set<String> partNames = new LinkedHashSet<>();

    public StatueModelBase(ModelPart root) {
        this.root = root;
        this.partNames.add("head");
        this.partNames.add("body");
        this.partNames.add("rightArm");
        this.partNames.add("leftArm");
        this.partNames.add("rightLeg");
        this.partNames.add("leftLeg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4f, 0f, -2f, 8f, 12f, 4f), PartPose.offset(0f, 0f, 0f));
        root.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(40, 16).addBox(-3f, -2f, -2f, 4f, 12f, 4f), PartPose.offset(-5f, 2f, 0f));
        root.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(40, 16).addBox(-1f, -2f, -2f, 4f, 12f, 4f), PartPose.offset(5f, 2f, 0f));
        root.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -2f, 4f, 12f, 4f), PartPose.offset(-2f, 12f, 0f));
        root.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(0, 16).addBox(-2f, 0f, -2f, 4f, 12f, 4f), PartPose.offset(2f, 12f, 0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    public void applyPartTransforms(Map<String, EntityStatueInfo.Transform> transforms) {
        for (Map.Entry<String, EntityStatueInfo.Transform> entry : transforms.entrySet()) {
            if (!root.hasChild(entry.getKey())) {
                continue;
            }
            ModelPart part = root.getChild(entry.getKey());
            EntityStatueInfo.Transform transform = entry.getValue();
            part.x += transform.getOffsetX();
            part.y += transform.getOffsetY();
            part.z += transform.getOffsetZ();
            part.xRot += transform.getRotationX();
            part.yRot += transform.getRotationY();
            part.zRot += transform.getRotationZ();
        }
    }

    @Override
    public Set<String> getModelPartNames() {
        return partNames;
    }

    @Override
    public ResourceLocation getTexture() {
        return TEXTURE;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
