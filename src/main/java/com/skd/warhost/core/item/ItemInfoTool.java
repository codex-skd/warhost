package com.skd.warhost.core.item;

import com.mojang.serialization.JsonOps;
import com.skd.warhost.core.container.ContainerInfoTool;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ItemInfoTool extends ItemBaseCore {
    private static final String MODE_TAG = "mode";

    public ItemInfoTool(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.literal(getMode(stack).getDisplayName() + " mode"));
    }

    public void printItemInfo(Player player, ItemStack infoTool, ItemStack stack) {
        switch (getMode(infoTool)) {
            case INFO -> printSimpleMessage(player, stack);
            case JSON -> printJson(player, stack);
            case LOOT_ENTRY -> printLootEntry(player, stack);
        }
    }

    private void printSimpleMessage(Player player, ItemStack stack) {
        player.displayClientMessage(Component.literal("Item name: " + BuiltInRegistries.ITEM.getKey(stack.getItem())), false);
        player.displayClientMessage(Component.literal("Count: " + stack.getCount()), false);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.isEmpty()) {
            player.displayClientMessage(Component.literal("NBT: " + tag), false);
        }
    }

    private void printJson(Player player, ItemStack stack) {
        RegistryOps<com.google.gson.JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, player.level().registryAccess());
        String json = ItemStack.CODEC.encodeStart(ops, stack).result()
                .map(Object::toString).orElse("{}");
        player.displayClientMessage(Component.literal(json), false);
    }

    private void printLootEntry(Player player, ItemStack stack) {
        String json = "{\"type\":\"minecraft:item\",\"name\":\"" + BuiltInRegistries.ITEM.getKey(stack.getItem())
                + "\",\"weight\":1}";
        player.displayClientMessage(Component.literal(json), false);
    }

    private void printSimpleMessage(Player player, BlockState state) {
        player.displayClientMessage(Component.literal("Block name: " + BuiltInRegistries.BLOCK.getKey(state.getBlock())), false);
        if (!state.getProperties().isEmpty()) {
            player.displayClientMessage(Component.literal("Properties:"), false);
            for (net.minecraft.world.level.block.state.properties.Property<?> property : state.getProperties()) {
                @SuppressWarnings("rawtypes")
                Object value = state.getValue((net.minecraft.world.level.block.state.properties.Property) property);
                player.displayClientMessage(Component.literal(property.getName() + " : " + value), false);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        HitResult hit = player.pick(5.0D, 0.0F, true);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = level.getBlockState(blockHit.getBlockPos());
            switch (getMode(stack)) {
                case INFO -> printSimpleMessage(player, state);
                case JSON -> {
                    RegistryOps<com.google.gson.JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
                    String json = net.minecraft.world.level.block.state.BlockState.CODEC.encodeStart(ops, state).result()
                            .map(Object::toString).orElse("{}");
                    player.displayClientMessage(Component.literal(json), false);
                }
                case LOOT_ENTRY -> {
                    ItemStack picked = state.getBlock().getCloneItemStack(level, blockHit.getBlockPos(), state);
                    if (!picked.isEmpty()) {
                        printLootEntry(player, picked);
                    }
                }
            }
            return InteractionResultHolder.success(stack);
        }
        if (player.isShiftKeyDown()) {
            cycleMode(stack);
            return InteractionResultHolder.success(stack);
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ContainerInfoTool(id, inventory),
                Component.translatable("item.warhost.info_tool")));
        return InteractionResultHolder.success(stack);
    }

    private static void cycleMode(ItemStack stack) {
        Mode next = getMode(stack).cycle();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(MODE_TAG, next.name().toLowerCase(Locale.ROOT)));
    }

    private static Mode getMode(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return Mode.fromString(tag.getString(MODE_TAG));
    }

    enum Mode {
        INFO("Info"),
        JSON("JSON"),
        LOOT_ENTRY("Loot Entry");

        private final String displayName;

        Mode(String displayName) {
            this.displayName = displayName;
        }

        public Mode cycle() {
            return switch (this) {
                case INFO -> JSON;
                case JSON -> LOOT_ENTRY;
                case LOOT_ENTRY -> INFO;
            };
        }

        public static Mode fromString(String mode) {
            for (Mode value : values()) {
                if (value.name().toLowerCase(Locale.ROOT).equals(mode.toLowerCase(Locale.ROOT))) {
                    return value;
                }
            }
            return INFO;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
