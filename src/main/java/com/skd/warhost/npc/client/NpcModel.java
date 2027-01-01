package com.skd.warhost.npc.client;

import com.skd.warhost.npc.entity.NpcBase;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** 1.12 ModelNpc: player model with bow/block arm poses. */
public class NpcModel<T extends NpcBase> extends PlayerModel<T> {
    public NpcModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        ArmPose mainArmPose = ArmPose.EMPTY;
        ArmPose offArmPose = ArmPose.EMPTY;
        ItemStack mainHand = entity.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand = entity.getItemInHand(InteractionHand.OFF_HAND);
        if (entity.isUsingItem()) {
            if (entity.getUsedItemHand() == InteractionHand.MAIN_HAND && mainHand.getItem() instanceof BowItem) {
                mainArmPose = ArmPose.BOW_AND_ARROW;
            }
            if (entity.getUsedItemHand() == InteractionHand.OFF_HAND && entity.isBlocking()) {
                offArmPose = ArmPose.BLOCK;
            }
        }
        if (entity.getMainArm() == HumanoidArm.RIGHT) {
            rightArmPose = mainArmPose;
            leftArmPose = offArmPose;
        } else {
            leftArmPose = mainArmPose;
            rightArmPose = offArmPose;
        }
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
