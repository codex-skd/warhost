package com.skd.warhost.structure.item;

import com.skd.warhost.structure.builder.StructureBuilder;
import com.skd.warhost.structure.render.StructureBoxRendering;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import com.skd.warhost.core.menu.compat.MenuOpener;

public class ItemStructureBuilder extends ItemBaseStructure implements com.skd.warhost.structure.event.IBoxRenderer,
        com.skd.warhost.core.input.IItemKeyInterface {
    private static final String LOCK_POS_TAG = "lockPos";

    public ItemStructureBuilder(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
        tooltip.add(Component.translatable("guistrings.current_structure").append(" ")
                .append(Component.translatable(settings.hasName() ? settings.name() : "guistrings.structure.no_selection")));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide() && !player.isShiftKeyDown() && player.isCreative()) {
            MenuOpener.open(player, new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                            new com.skd.warhost.structure.container.ContainerStructureSelection(id, inventory),
                            Component.translatable("container.warhost.structure_selection")));
        }
        if (player.isShiftKeyDown()) {
            CompoundTag tag = ItemData.tag(stack);
            tag.remove(LOCK_POS_TAG);
            ItemData.setTag(stack, tag);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean onKeyActionClient(Player player, ItemStack stack, ItemAltFunction altFunction) {
        return altFunction == ItemAltFunction.ALT_FUNCTION_1;
    }

    @Override
    public void onKeyAction(Player player, ItemStack stack, ItemAltFunction altFunction) {
        if (!player.level().isClientSide()) {
            buildFromPlayer(player, stack);
        }
    }

    @Override
    public void renderBox(Player player, InteractionHand hand, ItemStack stack, com.mojang.blaze3d.vertex.PoseStack poseStack,
                          com.mojang.blaze3d.vertex.VertexConsumer consumer, net.minecraft.world.phys.Vec3 cameraPos, float partialTick) {
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
        if (!settings.hasName() || !settings.hasBuildKey()) {
            return;
        }
        StructureTemplate template = StructureTemplateManager.get(settings.name());
        if (template == null) {
            return;
        }
        BlockPos hit = settings.buildKey();
        com.skd.warhost.structure.template.build.StructureBB bb = new com.skd.warhost.structure.template.build.StructureBB(
                hit, settings.face() == null ? player.getDirection() : settings.face(), template.getSize(), template.getOffset());
        StructureBoxRendering.drawBox(poseStack, consumer, bb.getAABB(), cameraPos, 1f, 1f, 1f);
        StructureBoxRendering.drawBox(poseStack, consumer, new net.minecraft.world.phys.AABB(hit), cameraPos, 1f, 0f, 0f);
    }

    public void buildFromPlayer(Player player, ItemStack stack) {
        if (player.level().isClientSide()) {
            return;
        }
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
        if (!settings.hasName()) {
            player.displayClientMessage(Component.translatable("guistrings.structure.no_selection"), false);
            return;
        }
        StructureTemplate template = StructureTemplateManager.get(settings.name());
        if (template == null) {
            player.displayClientMessage(Component.translatable("guistrings.template.not_found"), false);
            return;
        }
        HitResult hitResult = player.pick(5.0d, 0.0f, false);
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return;
        }
        BlockPos hit = blockHit.getBlockPos();
        Direction facing = player.getDirection();
        buildStructure(player, hit, facing, template);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
    }

    protected void buildStructure(Player player, BlockPos buildKey, Direction facing, StructureTemplate template) {
        new StructureBuilder(player.level(), template, facing, buildKey).instantConstruction();
    }
}
