package com.skd.warhost.structure.item;

import com.skd.warhost.structure.scanner.StructureExporter;
import com.skd.warhost.structure.scanner.StructureScanner;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.util.ItemData;
import com.skd.warhost.structure.validation.StructureValidationType;
import com.skd.warhost.structure.validation.StructureValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ItemStructureScanner extends ItemBaseStructure {
    private static final String VALIDATOR_TAG = "validator";
    private static final String VALIDATION_TYPE_TAG = "validationType";
    private static final String STRUCTURE_NAME_TAG = "structureName";
    private static final String INCLUDE_TAG = "include";
    private static final String MOD_DEPENDENCIES_TAG = "mods";

    public ItemStructureScanner(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
        if (!settings.hasPos1()) {
            tooltip.add(Component.translatable("guistrings.structure.scanner.select_first_pos"));
        } else if (!settings.hasPos2()) {
            tooltip.add(Component.translatable("guistrings.structure.scanner.select_second_pos"));
        } else if (!settings.hasBuildKey()) {
            tooltip.add(Component.translatable("guistrings.structure.scanner.select_offset"));
        } else {
            tooltip.add(Component.translatable("guistrings.structure.scanner.click_to_process"));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (world.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        ItemStructureSettings scanSettings = ItemStructureSettings.getSettingsFor(stack);
        if (player.isShiftKeyDown()) {
            scanSettings.clearSettings();
            ItemStructureSettings.setSettingsFor(stack, scanSettings);
        } else if (readyToExport(scanSettings)) {
            BlockPos key = scanSettings.buildKey();
            if (player.distanceToSqr(key.getX() + 0.5d, key.getY(), key.getZ() + 0.5d) > 100) {
                player.displayClientMessage(Component.translatable("guistrings.structure.scanner.too_far"), false);
                return InteractionResultHolder.fail(stack);
            }
            player.displayClientMessage(Component.translatable("guistrings.structure.scanner.exporting"), false);
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.fail(stack);
            }
            serverPlayer.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                            new com.skd.warhost.structure.container.ContainerStructureScanner(id, inventory, BlockPos.ZERO, false),
                            Component.translatable("container.warhost.structure_scanner")),
                    (net.minecraft.network.FriendlyByteBuf buffer) -> {
                        buffer.writeBlockPos(BlockPos.ZERO);
                        buffer.writeBoolean(false);
                    });
        } else {
            selectPosition(player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    public static boolean readyToExport(ItemStack scanner) {
        return readyToExport(ItemStructureSettings.getSettingsFor(scanner));
    }

    private static boolean readyToExport(ItemStructureSettings scanSettings) {
        return scanSettings.hasPos1() && scanSettings.hasPos2() && scanSettings.hasBuildKey();
    }

    public static void setStructureName(ItemStack stack, String name) {
        ItemData.putString(stack, STRUCTURE_NAME_TAG, name);
    }

    public static String getStructureName(ItemStack stack) {
        return ItemData.tag(stack).getString(STRUCTURE_NAME_TAG);
    }

    public static void setValidator(ItemStack stack, StructureValidator validator) {
        ItemData.putString(stack, VALIDATOR_TAG, validator.getName());
    }

    public static StructureValidator getValidator(ItemStack stack) {
        String type = ItemData.tag(stack).getString(VALIDATOR_TAG);
        return StructureValidationType.getTypeFromName(type).orElse(StructureValidationType.GROUND).getValidator();
    }

    public static void setIncludeImmediately(ItemStack stack, boolean include) {
        ItemData.putBoolean(stack, INCLUDE_TAG, include);
    }

    public static boolean getIncludeImmediately(ItemStack stack) {
        return ItemData.tag(stack).getBoolean(INCLUDE_TAG);
    }

    public static boolean scanStructure(Level world, ItemStack scanner) {
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(scanner);
        StructureTemplate template = StructureScanner.scan(world, settings.getMin(), settings.getMax(), getStructureName(scanner));
        if (template == null) {
            return false;
        }
        try {
            StructureExporter.export(template, new File(getStructureName(scanner) + ".aws"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static Set<String> getModDependencies(ItemStack scanner) {
        ListTag list = ItemData.tag(scanner).getList(MOD_DEPENDENCIES_TAG, net.minecraft.nbt.Tag.TAG_STRING);
        java.util.Set<String> mods = new java.util.HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            mods.add(list.getString(i));
        }
        return mods.isEmpty() ? Collections.emptySet() : mods;
    }

    public static void setModDependencies(ItemStack scanner, Set<String> mods) {
        ListTag list = new ListTag();
        for (String mod : mods) {
            list.add(StringTag.valueOf(mod));
        }
        CompoundTag tag = ItemData.tag(scanner);
        tag.put(MOD_DEPENDENCIES_TAG, list);
        ItemData.setTag(scanner, tag);
    }

    public static void clearSettings(ItemStack scanner) {
        ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(scanner);
        settings.clearSettings();
        ItemStructureSettings.setSettingsFor(scanner, settings);
        CompoundTag tag = ItemData.tag(scanner);
        tag.remove(STRUCTURE_NAME_TAG);
        tag.remove(MOD_DEPENDENCIES_TAG);
        tag.remove(INCLUDE_TAG);
        tag.remove(VALIDATOR_TAG);
        ItemData.setTag(scanner, tag);
    }

    /** Position selection uses the block under the crosshair (the 1.12 ALT_ITEM_USE key is S2 input). */
    public static void selectPosition(Player player, ItemStack stack) {
        HitResult hitResult = player.pick(5.0d, 0.0f, false);
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return;
        }
        BlockPos hit = blockHit.getBlockPos();
        ItemStructureSettings scanSettings = ItemStructureSettings.getSettingsFor(stack);
        if (!scanSettings.hasPos1()) {
            scanSettings.setPos1(hit);
        } else if (!scanSettings.hasPos2()) {
            scanSettings.setPos2(hit);
        } else if (!scanSettings.hasBuildKey()) {
            scanSettings.setBuildKey(hit, player.getDirection());
        }
        ItemStructureSettings.setSettingsFor(stack, scanSettings);
    }
}
