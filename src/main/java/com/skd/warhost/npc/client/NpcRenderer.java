package com.skd.warhost.npc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.npc.ai.NpcAI;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.skin.NpcSkinSettings;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** 1.12 RenderNpcBase: player-model renderer with names, health and AI task icons. */
public class NpcRenderer<T extends NpcBase> extends MobRenderer<T, NpcModel<T>> {
    private final NpcModel<T> normalModel;
    private final NpcModel<T> slimModel;
    private final List<Integer> renderTasks = new ArrayList<>();

    public NpcRenderer(EntityRendererProvider.Context context) {
        super(context, new NpcModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.normalModel = this.model;
        this.slimModel = new NpcModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new net.minecraft.client.model.HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new net.minecraft.client.model.HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public void render(T npc, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model = npc.getSkinSettings().renderFemaleModel(npc) ? slimModel : normalModel;
        super.render(npc, entityYaw, partialTick, poseStack, buffer, packedLight);
        if (AWNPCStatics.renderAI) {
            renderNpcAITasks(npc, poseStack, buffer, packedLight);
        }
    }

    @Override
    protected void setupRotations(T npc, PoseStack poseStack, float ageInTicks, float bodyYaw, float partialTick, float scale) {
        if (npc.isSleeping()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(npc.getBedOrientationInDegrees()));
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
            return;
        }
        super.setupRotations(npc, poseStack, ageInTicks, bodyYaw, partialTick, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(T npc) {
        NpcSkinSettings skin = npc.getSkinSettings();
        if (skin.getSkinType() == NpcSkinSettings.SkinType.PLAYER) {
            return NpcSkinTextureManager.ensureRegistered(NpcSkinTextureManager.getPlayerSkin(skin.getPlayerName()));
        }
        return NpcSkinTextureManager.ensureRegistered(npc.getTexture());
    }

    @Override
    protected boolean shouldShowName(T npc) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        return npc.isHostileTowards(player) ? AWNPCStatics.renderHostileNames : AWNPCStatics.renderFriendlyNames;
    }

    @Override
    protected void renderNameTag(T npc, Component name, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean hostile = npc.isHostileTowards(player);
        boolean canCommand = npc instanceof NpcPlayerOwned owned
                && owned.hasCommandPermissions(player.getUUID(), player.getName().getString());
        String text = npc.getCustomName() == null ? name.getString() : npc.getCustomName().getString();
        boolean addHealth = hostile ? AWNPCStatics.renderHostileHealth : AWNPCStatics.renderFriendlyHealth;
        if (addHealth) {
            text += " " + String.format("%.1f", npc.getHealth());
        }
        Component label = Component.literal(text);
        PlayerTeam npcTeam = npc.getTeam();
        PlayerTeam playerTeam = player.getTeam();
        if (AWNPCStatics.renderTeamColors && npcTeam != null && npcTeam != playerTeam) {
            label = npcTeam.getFormattedName(label);
        } else {
            label = Component.literal((hostile ? ChatFormatting.RED : canCommand ? ChatFormatting.WHITE
                    : ChatFormatting.DARK_GRAY) + text);
        }
        super.renderNameTag(npc, label, poseStack, buffer, packedLight, partialTick);
    }

    private void renderNpcAITasks(NpcBase npc, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !npc.hasLineOfSight(player)) {
            return;
        }
        if (!(npc instanceof NpcPlayerOwned owned)
                || !owned.hasCommandPermissions(player.getUUID(), player.getName().getString())) {
            return;
        }
        int tasks = npc.getAITasks();
        if (tasks == 0) {
            return;
        }
        renderTasks.clear();
        for (int i = 0; i < NpcAI.NUMBER_OF_TASKS; i++) {
            int mask = 1 << i;
            if ((tasks & mask) != 0) {
                renderTasks.add(mask);
            }
        }
        if (renderTasks.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0D, npc.getBbHeight() + 0.5D, 0.0D);
        poseStack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        poseStack.scale(0.025F, -0.025F, 0.025F);
        Matrix4f matrix = poseStack.last().pose();
        int offset = (renderTasks.size() * 20) / 2;
        for (int i = 0; i < renderTasks.size(); i++) {
            ResourceLocation icon = getIconFor(renderTasks.get(i));
            if (icon != null) {
                renderIcon(matrix, buffer, icon, -offset + i * 20, packedLight);
            }
        }
        poseStack.popPose();
    }

    private void renderIcon(Matrix4f matrix, MultiBufferSource buffer, ResourceLocation texture, int x, int packedLight) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        float half = 8.0F;
        consumer.addVertex(matrix, x - half, -half, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x - half, half, 0.0F).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x + half, half, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x + half, -half, 0.0F).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
    }

    private static ResourceLocation getIconFor(int task) {
        String path = switch (task) {
            case NpcAI.TASK_ATTACK -> "task_attack";
            case NpcAI.TASK_UPKEEP -> "task_upkeep";
            case NpcAI.TASK_IDLE_HUNGRY -> "task_upkeep2";
            case NpcAI.TASK_GO_HOME -> "task_home";
            case NpcAI.TASK_WORK -> "task_work";
            case NpcAI.TASK_PATROL -> "task_patrol";
            case NpcAI.TASK_GUARD -> "task_guard";
            case NpcAI.TASK_FOLLOW -> "task_follow";
            case NpcAI.TASK_WANDER -> "task_wander";
            case NpcAI.TASK_MOVE -> "task_move";
            case NpcAI.TASK_ALARM -> "task_alarm";
            case NpcAI.TASK_FLEE -> "task_flee";
            case NpcAI.TASK_SLEEP -> "task_sleep";
            case NpcAI.TASK_RAIN -> "task_rain";
            default -> null;
        };
        return path == null ? null : ResourceLocation.fromNamespaceAndPath("warhost", "textures/entity/npc/ai/" + path + ".png");
    }
}
