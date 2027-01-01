package com.skd.warhost.structure.item;

import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.gates.types.Gate;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Optional;

/**
 * Gate spawner item. Gate construction lives in the structure entity/gates package which is not part
 * of S1; the two-position selection data is ported and construction is left as a hook.
 */
public class ItemGateSpawner extends ItemBaseStructure implements com.skd.warhost.structure.event.IBoxRenderer {
    private static final String AW_GATE_INFO_TAG = "AWGateInfo";

    public ItemGateSpawner(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = ItemData.tag(stack).getCompound(AW_GATE_INFO_TAG);
        tooltip.add(Component.translatable(tag.contains("pos1") && tag.contains("pos2")
                ? "guistrings.gate.construct" : "guistrings.gate.use_primary_item_key"));
        tooltip.add(Component.translatable("guistrings.gate.clear_item"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        CompoundTag root = ItemData.tag(stack);
        CompoundTag tag = root.getCompound(AW_GATE_INFO_TAG);
        if (player.isShiftKeyDown()) {
            root.remove(AW_GATE_INFO_TAG);
            ItemData.setTag(stack, root);
        } else if (tag.contains("pos1") && tag.contains("pos2")) {
            BlockPos pos1 = BlockPos.of(tag.getLong("pos1"));
            BlockPos pos2 = BlockPos.of(tag.getLong("pos2"));
            BlockPos avg = BlockTools.getAverageOf(pos1, pos2);
            int max = 10;
            max = Math.max(max, Math.abs(pos1.getX() - pos2.getX()));
            max = Math.max(max, Math.abs(pos1.getZ() - pos2.getZ()));
            if (player.distanceToSqr(avg.getX() + 0.5, pos1.getY() + 0.5, avg.getZ() + 0.5) > max
                    && player.distanceToSqr(avg.getX() + 0.5, pos2.getY() + 0.5, avg.getZ() + 0.5) > max) {
                player.displayClientMessage(Component.translatable("guistrings.gate.too_far"), false);
                return InteractionResultHolder.fail(stack);
            }
            if (!canSpawnGate(world, pos1, pos2)) {
                player.displayClientMessage(Component.translatable("guistrings.gate.exists"), false);
                return InteractionResultHolder.fail(stack);
            }
            Gate type = Gate.getGateByID(ItemData.tag(stack).getInt(Gate.GATE_TYPE_TAG));
            Optional<EntityGate> entity = Gate.constructGate(world, pos1, pos2, type, player.getDirection(), new Owner(player));
            if (entity.isPresent()) {
                world.addFreshEntity(entity.get());
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                tag.remove("pos1");
                tag.remove("pos2");
                root.put(AW_GATE_INFO_TAG, tag);
                ItemData.setTag(stack, root);
            } else {
                player.displayClientMessage(Component.translatable("guistrings.gate.need_to_clear"), false);
            }
        } else {
            selectPosition(player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    private static boolean canSpawnGate(Level level, BlockPos pos1, BlockPos pos2) {
        BlockPos min = BlockTools.getMin(pos1, pos2);
        BlockPos max = BlockTools.getMax(pos1, pos2);
        AABB newGateBB = new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1);
        for (EntityGate gate : level.getEntitiesOfClass(EntityGate.class, newGateBB)) {
            if (gate.getBoundingBoxForCulling().intersects(newGateBB)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void renderBox(Player player, InteractionHand hand, ItemStack stack, com.mojang.blaze3d.vertex.PoseStack poseStack,
                          com.mojang.blaze3d.vertex.VertexConsumer consumer, net.minecraft.world.phys.Vec3 cameraPos, float partialTick) {
        CompoundTag tag = ItemData.tag(stack).getCompound(AW_GATE_INFO_TAG);
        BlockPos p1;
        BlockPos p2;
        if (tag.contains("pos1")) {
            p1 = BlockPos.of(tag.getLong("pos1"));
            p2 = tag.contains("pos2") ? BlockPos.of(tag.getLong("pos2")) : BlockTools.getBlockClickedOn(player, player.level(), true);
        } else {
            p1 = BlockTools.getBlockClickedOn(player, player.level(), true);
            p2 = p1;
        }
        if (p1 == null || p2 == null) {
            return;
        }
        BlockPos min = BlockTools.getMin(p1, p2);
        BlockPos max = BlockTools.getMax(p1, p2);
        com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer,
                new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1), cameraPos, 1f, 1f, 1f);
    }

    public static void selectPosition(Player player, ItemStack stack) {
        HitResult hitResult = player.pick(5.0d, 0.0f, true);
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return;
        }
        BlockPos hit = blockHit.getBlockPos();
        CompoundTag root = ItemData.tag(stack);
        CompoundTag tag = root.getCompound(AW_GATE_INFO_TAG);
        if (!tag.contains("pos2")) {
            if (tag.contains("pos1")) {
                tag.putLong("pos2", hit.asLong());
            } else {
                tag.putLong("pos1", hit.asLong());
            }
        }
        root.put(AW_GATE_INFO_TAG, tag);
        ItemData.setTag(stack, root);
    }
}
