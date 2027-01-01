package com.skd.warhost.structure.render.gate;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.gates.IGateType;
import com.skd.warhost.structure.gates.types.GateDouble;
import com.skd.warhost.structure.gates.types.GateRotatingBridge;
import com.skd.warhost.structure.gates.types.GateSingle;
import com.skd.warhost.structure.model.ModelGateBridge;
import com.skd.warhost.structure.model.ModelGateIron;
import com.skd.warhost.structure.model.ModelGateWood;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class GateRenderer extends EntityRenderer<EntityGate> {
    private final ModelGateWood woodModel = new ModelGateWood();
    private final ModelGateIron ironModel = new ModelGateIron();
    private final ModelGateBridge bridgeModel = new ModelGateBridge();

    public GateRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityGate gate) {
        return gate.getGateType().getTexture();
    }

    @Override
    public void render(EntityGate gate, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockPos p1 = gate.pos1;
        BlockPos p2 = gate.pos2;
        if (p1 == null || p2 == null) {
            return;
        }
        int minX = Math.min(p1.getX(), p2.getX());
        int minY = Math.min(p1.getY(), p2.getY());
        int minZ = Math.min(p1.getZ(), p2.getZ());
        int maxX = Math.max(p1.getX(), p2.getX());
        int maxY = Math.max(p1.getY(), p2.getY());
        int maxZ = Math.max(p1.getZ(), p2.getZ());

        int w;
        if (maxX != minX) {
            w = maxX - minX + 1;
        } else if (maxZ != minZ) {
            w = maxZ - minZ + 1;
        } else {
            w = 1;
        }
        int h = maxY - minY + 1;

        IGateType type = gate.getGateType();
        boolean bridge = type.getGlobalID() == 12 || type instanceof GateRotatingBridge;
        boolean iron = !bridge && type.getModelType() == 1;
        boolean single = type instanceof GateSingle;
        boolean dbl = type instanceof GateDouble;
        int leftCols = (w + 1) / 2;
        int rightCols = w - leftCols;
        float edge = gate.prevEdgePosition + (gate.edgePosition - gate.prevEdgePosition) * partialTick;
        float edgeMax = gate.edgeMax;
        float halfW = w * 0.5f;

        Direction orientation = gate.gateOrientation == null ? Direction.NORTH : gate.gateOrientation;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(gate)));

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(yawForOrientation(orientation)));
        poseStack.scale(1f, -1f, -1f);

        if (bridge) {
            poseStack.pushPose();
            poseStack.translate(0d, -12f / 16f, 0d);
            poseStack.mulPose(Axis.XP.rotationDegrees(edge));
            poseStack.translate(0d, 12f / 16f, 0d);
        }

        for (int c = 0; c < w; c++) {
            boolean rightLeaf = false;
            int localC = c;
            int cols = w;
            if (dbl) {
                if (c < leftCols) {
                    cols = leftCols;
                    localC = c;
                } else {
                    cols = rightCols;
                    localC = c - leftCols;
                    rightLeaf = true;
                }
            }
            float cellX = c - halfW + 0.5f;
            float shiftX = 0f;
            if (single) {
                if (isOutside(cellX - 0.5f + edge, 1f, halfW)) {
                    continue;
                }
                shiftX = edge;
            } else if (dbl) {
                float sliding = edgeMax > 0f ? edge / edgeMax : 0f;
                if (rightLeaf) {
                    shiftX = sliding * rightCols;
                } else {
                    shiftX = -sliding * leftCols;
                }
                if (isOutside(cellX - 0.5f + shiftX, 1f, halfW)) {
                    continue;
                }
            }
            for (int r = 0; r < h; r++) {
                if (!bridge && !single && !dbl && r + edge >= h) {
                    continue;
                }
                float cellY = -r;
                if (!bridge && !single && !dbl) {
                    cellY -= edge;
                }
                poseStack.pushPose();
                poseStack.translate(cellX + shiftX, cellY, 0d);
                if (bridge) {
                    renderBridgeCell(bridgeModel, localC, r, cols, h, poseStack, consumer, packedLight);
                } else if (iron) {
                    renderIronCell(ironModel, localC, r, cols, h, poseStack, consumer, packedLight);
                } else {
                    renderWoodCell(woodModel, localC, r, cols, h, rightLeaf, poseStack, consumer, packedLight);
                }
                poseStack.popPose();
            }
        }

        if (bridge) {
            poseStack.popPose();
            renderBridgeRopes(bridgeModel, w, h, edge, poseStack, consumer, packedLight);
        }
        poseStack.popPose();
        super.render(gate, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static boolean isOutside(float min, float width, float halfW) {
        return min + width <= -halfW || min >= halfW;
    }

    private static float yawForOrientation(Direction orientation) {
        return switch (orientation) {
            case NORTH -> 180f;
            case EAST -> 90f;
            case SOUTH -> 0f;
            case WEST -> -90f;
            default -> 0f;
        };
    }

    private static void renderWoodCell(ModelGateWood model, int c, int r, int cols, int rows, boolean rightLeaf,
                                       PoseStack poseStack, VertexConsumer consumer, int light) {
        model.planks.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        boolean up = ((c + r) & 1) == 0;
        if (rightLeaf) {
            up = !up;
        }
        (up ? model.braceUp : model.braceDown).render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        if ((r & 1) == 0) {
            model.railLow.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        }
        if (r == rows - 1) {
            model.railHigh.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        }
        if (c == 0) {
            model.postLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            if ((r & 1) == 0) {
                model.capLowLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
            if (r == rows - 1) {
                model.capHighLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
        }
        if (c == cols - 1) {
            model.postRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            if ((r & 1) == 0) {
                model.capLowRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
            if (r == rows - 1) {
                model.capHighRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
        }
    }

    private static void renderIronCell(ModelGateIron model, int c, int r, int cols, int rows,
                                       PoseStack poseStack, VertexConsumer consumer, int light) {
        (r == 0 ? model.spikes : model.bars).render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        (r == rows - 1 ? model.beam : model.rail).render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        if (r == rows - 1) {
            if (c == 0) {
                model.beamCapLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
            if (c == cols - 1) {
                model.beamCapRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
        }
    }

    private static void renderBridgeCell(ModelGateBridge model, int c, int r, int cols, int rows,
                                         PoseStack poseStack, VertexConsumer consumer, int light) {
        model.planks.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        if (cols >= 4 && c == cols / 2) {
            model.beamMiddle.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        }
        if (c == 0) {
            model.beamLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            if (r == 0) {
                model.capLowLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
            if (r == rows - 1) {
                model.capHighLeft.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
        }
        if (c == cols - 1) {
            model.beamRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            if (r == 0) {
                model.capLowRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
            if (r == rows - 1) {
                model.capHighRight.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
            }
        }
    }

    private static void renderBridgeRopes(ModelGateBridge model, int w, int h, float edge,
                                          PoseStack poseStack, VertexConsumer consumer, int light) {
        float angleRad = (float) Math.toRadians(edge);
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);
        float yCorner = -16f * h + 6f;
        float yFixed = -16f * h + 4f;
        float yRelative = yCorner + 12f;
        float yRotated = -12f + yRelative * cos;
        float zRotated = yRelative * sin;
        float dy = yRotated - yFixed;
        float dz = zRotated;
        float distance = (float) Math.sqrt(dy * dy + dz * dz);
        if (distance < 4f) {
            return;
        }
        float scaleY = distance / 16f;
        float theta = (float) Math.atan2(-dz / distance, -dy / distance);
        float leftX = -8f * w + 5f;
        float rightX = 8f * w - 5f;
        drawRope(model, leftX / 16f, yFixed / 16f, theta, scaleY, poseStack, consumer, light);
        drawRope(model, rightX / 16f, yFixed / 16f, theta, scaleY, poseStack, consumer, light);
    }

    private static void drawRope(ModelGateBridge model, float x, float y, float theta, float scaleY,
                                 PoseStack poseStack, VertexConsumer consumer, int light) {
        poseStack.pushPose();
        poseStack.translate(x, y, 0d);
        poseStack.mulPose(Axis.XP.rotation(theta));
        poseStack.scale(1f, scaleY, 1f);
        model.rope.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 0.0625F);
        poseStack.popPose();
    }
}
