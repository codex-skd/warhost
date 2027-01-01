package com.skd.warhost.automation.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.skd.warhost.automation.model.ModelTorqueJunction;
import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import com.skd.warhost.core.interfaces.ITorque.ITorqueTile;
import com.skd.warhost.vehicle.model.VehiclePart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/**
 * 1.12 TorqueJunctionRenderer. Also draws the distributor.
 *
 * The model is not turned with the block facing. The shared renderer flips it 180 degrees about Z
 * after the model transforms (VehiclePart applies part Z, then Y, then X), so the model parts end
 * up on these world sides:
 *   mountNorth -> NORTH (spin axis +Z)
 *   mountSouth -> SOUTH (spin axis -Z)
 *   mountEast  -> EAST  (spin axis -X)
 *   mountWest  -> WEST  (spin axis +X)
 *   mountUp    -> DOWN  (spin axis +Y)
 *   mountDown  -> UP    (spin axis -Y)
 * The up/down parts are therefore selected swapped for the world UP/DOWN sides.
 */
public class TorqueJunctionRenderer extends BaseTorqueRenderer<TileTorqueBase> {
    private final ModelTorqueJunction model = new ModelTorqueJunction();

    public TorqueJunctionRenderer(BlockEntityRendererProvider.Context context) {
        this(context, "torque_junction");
    }

    protected TorqueJunctionRenderer(BlockEntityRendererProvider.Context context, String textureBase) {
        super(context, textureBase);
    }

    @Override
    protected boolean rotatesWithFacing() {
        return false;
    }

    @Override
    protected void renderModel(TileTorqueBase tile, float partialTick, PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        boolean[] connected = new boolean[TileTorqueBase.DIRECTION_LENGTH];
        boolean any = false;
        if (tile.getLevel() != null) {
            for (Direction direction : Direction.values()) {
                connected[direction.ordinal()] = tile.getLevel().getBlockEntity(tile.getBlockPos().relative(direction)) instanceof ITorqueTile;
                any |= connected[direction.ordinal()];
            }
        }
        boolean all = !any;
        for (Direction direction : Direction.values()) {
            mountFor(direction).showModel = all || connected[direction.ordinal()];
            spinFor(direction).rotateAngleZ = tile.getClientOutputRotation(direction, partialTick);
        }
        model.render(poseStack, consumer, packedLight, packedOverlay);
    }

    private VehiclePart mountFor(Direction direction) {
        return switch (direction) {
            case NORTH -> model.mountNorth;
            case SOUTH -> model.mountSouth;
            case EAST -> model.mountEast;
            case WEST -> model.mountWest;
            case UP -> model.mountDown;
            case DOWN -> model.mountUp;
        };
    }

    private VehiclePart spinFor(Direction direction) {
        return switch (direction) {
            case NORTH -> model.spinNorth;
            case SOUTH -> model.spinSouth;
            case EAST -> model.spinEast;
            case WEST -> model.spinWest;
            case UP -> model.spinDown;
            case DOWN -> model.spinUp;
        };
    }
}
