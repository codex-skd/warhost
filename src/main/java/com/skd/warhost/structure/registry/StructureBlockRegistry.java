package com.skd.warhost.structure.registry;

import com.google.gson.JsonObject;
import com.skd.warhost.core.registry.IRegistryDataParser;
import com.skd.warhost.core.util.parsing.BlockStateMatcher;
import com.skd.warhost.core.util.parsing.JsonHelper;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Mapping of block states to the items/resources needed to build them (1.12 StructureBlockRegistry). */
public final class StructureBlockRegistry {
    private StructureBlockRegistry() {
    }

    private static final Map<BlockStateMatcher, ItemStack> STATE_TO_ITEM = new HashMap<>();
    private static final Map<BlockStateMatcher, ItemStack> STATE_TO_REMAINING_ITEM = new HashMap<>();
    private static final Map<BlockStateMatcher, Integer> STATE_PASS = new HashMap<>();

    public static Optional<ItemStack> getItemStackFrom(BlockState state) {
        for (Map.Entry<BlockStateMatcher, ItemStack> entry : STATE_TO_ITEM.entrySet()) {
            if (entry.getKey().test(state)) {
                return Optional.of(entry.getValue().copy());
            }
        }
        Block block = state.getBlock();
        if (block == Blocks.AIR) {
            return Optional.empty();
        }
        ItemStack stack = new ItemStack(block.asItem());
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        updateCountForSpecialBlocks(state, stack);
        return Optional.of(stack);
    }

    private static void updateCountForSpecialBlocks(BlockState state, ItemStack stack) {
        if (state.getBlock() instanceof SlabBlock) {
            stack.setCount(2);
        } else if (state.getBlock() instanceof SnowLayerBlock && state.hasProperty(BlockStateProperties.LAYERS)) {
            stack.setCount(state.getValue(BlockStateProperties.LAYERS));
        }
    }

    public static ItemStack getRemainingStackFrom(BlockState state) {
        for (Map.Entry<BlockStateMatcher, ItemStack> entry : STATE_TO_REMAINING_ITEM.entrySet()) {
            if (entry.getKey().test(state)) {
                return entry.getValue().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    public static int getBuildPass(BlockState state) {
        for (Map.Entry<BlockStateMatcher, Integer> entry : STATE_PASS.entrySet()) {
            if (entry.getKey().test(state)) {
                return entry.getValue();
            }
        }
        return 0;
    }

    public static void clear() {
        STATE_TO_ITEM.clear();
        STATE_TO_REMAINING_ITEM.clear();
        STATE_PASS.clear();
    }

    public static class Parser implements IRegistryDataParser {
        private static final String BLOCK_PROPERTY = "block";

        @Override
        public String getName() {
            return "structure_blocks";
        }

        @Override
        public void parse(JsonObject json) {
            if (json.has("blockstate_to_item")) {
                STATE_TO_ITEM.putAll(JsonHelper.mapFromObjectArray(GsonHelper.getAsJsonArray(json, "blockstate_to_item"),
                        BLOCK_PROPERTY, "item", JsonHelper::getBlockStateMatcher, JsonHelper::getItemStack));
                STATE_TO_REMAINING_ITEM.putAll(JsonHelper.mapFromObjectArray(GsonHelper.getAsJsonArray(json, "blockstate_to_item"),
                        BLOCK_PROPERTY, "remaining_item", JsonHelper::getBlockStateMatcher,
                        element -> element == null ? ItemStack.EMPTY : JsonHelper.getItemStack(element)));
            }
            if (json.has("block_passes")) {
                STATE_PASS.putAll(JsonHelper.mapFromObjectArray(GsonHelper.getAsJsonArray(json, "block_passes"),
                        BLOCK_PROPERTY, "build_pass", JsonHelper::getBlockStateMatcher, element -> element.getAsInt()));
            }
        }
    }
}
