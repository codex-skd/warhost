package com.skd.warhost.structure.item;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Set;

public class ItemConstructionTool extends ItemBaseStructure implements com.skd.warhost.structure.event.IBoxRenderer {
    public ItemConstructionTool(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ConstructionSettings settings = getSettings(stack);
        tooltip.add(Component.translatable("guistrings.construction.mode").append(": " + settings.type));
        tooltip.add(Component.translatable("guistrings.construction.fill_block").append(": " + settings.block));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        ConstructionSettings settings = getSettings(stack);
        switch (settings.type) {
            case SOLID_FILL -> handleSolidFill(player, settings);
            case BOX_FILL -> handleBoxFill(player, settings);
            case LAKE_FILL -> handleLakeFill(player, settings);
            case LAYER_FILL -> handleLayerFill(player, settings);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    private BlockState fillState(ConstructionSettings settings) {
        Block block = settings.block == null ? Blocks.STONE : settings.block;
        return block.defaultBlockState();
    }

    private void handleSolidFill(Player player, ConstructionSettings settings) {
        if (settings.pos1 != null && settings.pos2 != null) {
            BlockPos min = getMin(settings.pos1, settings.pos2);
            BlockPos max = getMax(settings.pos1, settings.pos2);
            BlockState state = fillState(settings);
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                player.level().setBlock(pos, state, 3);
            }
        }
    }

    private void handleBoxFill(Player player, ConstructionSettings settings) {
        if (settings.pos1 == null || settings.pos2 == null) {
            return;
        }
        BlockPos min = getMin(settings.pos1, settings.pos2);
        BlockPos max = getMax(settings.pos1, settings.pos2);
        BlockState state = fillState(settings);
        for (int x = min.getX(); x <= max.getX(); x++) {
            for (int z = min.getZ(); z <= max.getZ(); z++) {
                player.level().setBlock(new BlockPos(x, max.getY(), z), state, 3);
                player.level().setBlock(new BlockPos(x, min.getY(), z), state, 3);
            }
        }
        for (int x = min.getX(); x <= max.getX(); x++) {
            for (int y = min.getY(); y <= max.getY(); y++) {
                player.level().setBlock(new BlockPos(x, y, min.getZ()), state, 3);
                player.level().setBlock(new BlockPos(x, y, max.getZ()), state, 3);
            }
        }
        for (int z = min.getZ(); z <= max.getZ(); z++) {
            for (int y = min.getY(); y <= max.getY(); y++) {
                player.level().setBlock(new BlockPos(min.getX(), y, z), state, 3);
                player.level().setBlock(new BlockPos(max.getX(), y, z), state, 3);
            }
        }
    }

    private void handleLakeFill(Player player, ConstructionSettings settings) {
        BlockPos pos = getClickedPos(player);
        if (pos == null) {
            return;
        }
        BlockState target = player.level().getBlockState(pos);
        Set<BlockPos> toFill = new FloodFillPathfinder(player.level(), pos, target.getBlock(), target, false, true).doFloodFill();
        BlockState state = fillState(settings);
        for (BlockPos p : toFill) {
            player.level().setBlock(p, state, 3);
        }
    }

    private void handleLayerFill(Player player, ConstructionSettings settings) {
        BlockPos pos = getClickedPos(player);
        if (pos == null) {
            return;
        }
        BlockState target = player.level().getBlockState(pos);
        Set<BlockPos> toFill = new FloodFillPathfinder(player.level(), pos, target.getBlock(), target, false, false).doFloodFill();
        BlockState state = fillState(settings);
        for (BlockPos p : toFill) {
            player.level().setBlock(p, state, 3);
        }
    }

    private BlockPos getClickedPos(Player player) {
        HitResult hitResult = player.pick(5.0d, 0.0f, player.isShiftKeyDown());
        return hitResult instanceof BlockHitResult blockHit ? blockHit.getBlockPos() : null;
    }

    private static BlockPos getMin(BlockPos p1, BlockPos p2) {
        return new BlockPos(Math.min(p1.getX(), p2.getX()), Math.min(p1.getY(), p2.getY()), Math.min(p1.getZ(), p2.getZ()));
    }

    private static BlockPos getMax(BlockPos p1, BlockPos p2) {
        return new BlockPos(Math.max(p1.getX(), p2.getX()), Math.max(p1.getY(), p2.getY()), Math.max(p1.getZ(), p2.getZ()));
    }

    @Override
    public void renderBox(Player player, InteractionHand hand, ItemStack stack, com.mojang.blaze3d.vertex.PoseStack poseStack,
                          com.mojang.blaze3d.vertex.VertexConsumer consumer, net.minecraft.world.phys.Vec3 cameraPos, float partialTick) {
        ConstructionSettings settings = getSettings(stack);
        if (!settings.hasPos1()) {
            return;
        }
        BlockPos p1 = settings.pos1();
        BlockPos p2 = settings.hasPos2() ? settings.pos2() : getClickedPos(player);
        if (p2 == null) {
            p2 = p1;
        }
        BlockPos min = getMin(p1, p2);
        BlockPos max = getMax(p1, p2);
        com.skd.warhost.structure.render.StructureBoxRendering.drawBox(poseStack, consumer,
                new net.minecraft.world.phys.AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1),
                cameraPos, 1f, 1f, 1f);
    }

    public static ConstructionSettings getSettings(ItemStack item) {
        ConstructionSettings settings = new ConstructionSettings();
        CompoundTag tag = ItemData.tag(item).getCompound("constructionSettings");
        if (!tag.isEmpty()) {
            settings.readFromNBT(tag);
        }
        return settings;
    }

    public static void writeConstructionSettings(ItemStack item, ConstructionSettings settings) {
        CompoundTag root = ItemData.tag(item);
        root.put("constructionSettings", settings.writeToNBT(new CompoundTag()));
        ItemData.setTag(item, root);
    }

    public static class ConstructionSettings {
        Block block;
        int meta;
        BlockPos pos1;
        BlockPos pos2;
        ConstructionType type = ConstructionType.SOLID_FILL;

        protected void readFromNBT(CompoundTag tag) {
            if (tag.contains("pos1")) {
                pos1 = BlockPos.of(tag.getLong("pos1"));
            }
            if (tag.contains("pos2")) {
                pos2 = BlockPos.of(tag.getLong("pos2"));
            }
            if (tag.contains("block")) {
                ResourceLocation id = ResourceLocation.tryParse(tag.getString("block"));
                block = id == null ? null : BuiltInRegistries.BLOCK.get(id);
            }
            meta = tag.getInt("meta");
            if (tag.contains("type")) {
                type = ConstructionType.get(tag.getInt("type"));
            }
        }

        protected CompoundTag writeToNBT(CompoundTag tag) {
            if (block != null) {
                tag.putString("block", BuiltInRegistries.BLOCK.getKey(block).toString());
            }
            tag.putInt("meta", meta);
            if (pos1 != null) {
                tag.putLong("pos1", pos1.asLong());
            }
            if (pos2 != null) {
                tag.putLong("pos2", pos2.asLong());
            }
            tag.putInt("type", type.ordinal());
            return tag;
        }

        public boolean hasPos1() {
            return pos1 != null;
        }

        public boolean hasPos2() {
            return pos2 != null;
        }

        public BlockPos pos1() {
            return pos1;
        }

        public BlockPos pos2() {
            return pos2;
        }
    }

    public enum ConstructionType {
        LAKE_FILL, LAYER_FILL, SOLID_FILL, BOX_FILL;

        public ConstructionType next() {
            int ordinal = ordinal() + 1;
            return values()[ordinal >= values().length ? 0 : ordinal];
        }

        public static ConstructionType get(int index) {
            return index >= 0 && index < values().length ? values()[index] : SOLID_FILL;
        }
    }
}
