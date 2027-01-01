package com.skd.warhost.structure.builder;

import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.util.LegacyItemStacks;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Applies the 1.12 tile entity payload ({@code teData}) of an .aws rule to the block entity that
 * was just placed. Missing or malformed data is ignored so one bad rule cannot abort a build.
 */
public final class TemplateTileData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TILE_DATA_KEY = "teData";

    /**
     * Extracts and parses the {@code teData} compound of a raw rule string. The scanner tracks
     * quoted strings so braces inside SNBT string values do not end the compound early.
     */
    public static Optional<CompoundTag> extractTileData(String ruleData) {
        return extractCompound(ruleData, TILE_DATA_KEY);
    }

    /**
     * Extracts a named SNBT compound from a raw .aws rule string.
     */
    public static Optional<CompoundTag> extractCompound(String ruleData, String key) {
        if (ruleData == null || ruleData.isEmpty()) return Optional.empty();
        int start = findCompoundStart(ruleData, key);
        if (start < 0) return Optional.empty();
        int end = findMatchingBrace(ruleData, start);
        if (end < 0) return Optional.empty();
        String snbt = ruleData.substring(start, end + 1);
        try {
            return Optional.of(TagParser.parseTag(snbt));
        } catch (Exception e) {
            LOGGER.debug("Could not parse {} from rule data: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Applies the rule's tile data to the block entity at {@code pos}. This must be called after
     * the final block state (including rotation) has been placed.
     */
    public static void apply(Level level, BlockPos pos, BlockState placedState, String ruleData) {
        if (level == null || pos == null || placedState == null || placedState.isAir() || ruleData == null) {
            return;
        }
        Optional<CompoundTag> extracted = extractTileData(ruleData);
        if (extracted.isEmpty()) return;
        try {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity == null) return;
            HolderLookup.Provider registries = level.registryAccess();
            CompoundTag teData = LegacyItemStacks.upgradeCompound(extracted.get().copy(), registries);
            if (teData == null) return;
            if (blockEntity instanceof Container container) {
                fillContainerItems(container, teData, registries);
            }
            if (blockEntity instanceof SpawnerBlockEntity spawner) {
                TemplateSpawnerData.apply(spawner, teData, level, pos);
            }
            if (blockEntity instanceof TemplateDataReceiver receiver) {
                receiver.applyTemplateData(teData);
            }
            if (blockEntity instanceof RandomizableContainerBlockEntity container) {
                applyContainerData(container, teData);
            }
            blockEntity.setChanged();
        } catch (Exception e) {
            LOGGER.debug("Could not apply teData at {}: {}", pos, e.getMessage());
        }
    }

    private static void fillContainerItems(Container container, CompoundTag teData, HolderLookup.Provider registries) {
        if (!teData.contains("Items", Tag.TAG_LIST)) {
            return;
        }
        ListTag items = teData.getList("Items", Tag.TAG_COMPOUND);
        for (Tag entry : items) {
            if (!(entry instanceof CompoundTag stackTag) || !stackTag.contains("id", Tag.TAG_STRING)) {
                continue;
            }
            ItemStack stack = ItemStack.parseOptional(registries, stackTag);
            if (stack.isEmpty() || !stackTag.contains("Slot", Tag.TAG_ANY_NUMERIC)) {
                continue;
            }
            int slot = stackTag.getInt("Slot");
            if (slot < 0 || slot >= container.getContainerSize()) {
                continue;
            }
            try {
                container.setItem(slot, stack);
            } catch (Exception e) {
                LOGGER.debug("Could not place legacy stack in slot {}: {}", slot, e.getMessage());
            }
        }
    }

    private static void applyContainerData(RandomizableContainerBlockEntity container, CompoundTag teData) {
        boolean changed = false;
        if (teData.contains("LootTable", Tag.TAG_STRING)) {
            String lootTable = teData.getString("LootTable").trim();
            if (lootTable.isEmpty() || "minecraft:".equals(lootTable)) {
                container.setLootTable(null);
                changed = true;
            } else {
                ResourceLocation tableId = ResourceLocation.tryParse(lootTable);
                if (tableId != null) {
                    // Resolve the approved 1.12 id to a 1.21 table before it reaches the registry.
                    ResourceLocation resolved = LootTableEquivalences.resolve(tableId);
                    container.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, resolved));
                    changed = true;
                }
            }
        }
        if (teData.contains("LootTableSeed", Tag.TAG_ANY_NUMERIC)) {
            container.setLootTableSeed(teData.getLong("LootTableSeed"));
            changed = true;
        }
        if (changed) container.setChanged();
    }

    private static int findCompoundStart(String text, String key) {
        boolean inString = false;
        char quote = 0;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == quote) {
                    inString = false;
                }
                continue;
            }
            if (c == '"' || c == '\'') {
                inString = true;
                quote = c;
                continue;
            }
            if (!text.startsWith(key, i)) continue;
            if (i > 0 && isIdentifierPart(text.charAt(i - 1))) continue;
            int cursor = i + key.length();
            if (cursor < text.length() && isIdentifierPart(text.charAt(cursor))) continue;
            while (cursor < text.length() && Character.isWhitespace(text.charAt(cursor))) cursor++;
            if (cursor >= text.length() || text.charAt(cursor) != ':') continue;
            cursor++;
            while (cursor < text.length() && Character.isWhitespace(text.charAt(cursor))) cursor++;
            if (cursor < text.length() && text.charAt(cursor) == '{') return cursor;
        }
        return -1;
    }

    private static int findMatchingBrace(String text, int openIndex) {
        int depth = 0;
        boolean inString = false;
        char quote = 0;
        boolean escaped = false;
        for (int i = openIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == quote) {
                    inString = false;
                }
                continue;
            }
            if (c == '"' || c == '\'') {
                inString = true;
                quote = c;
                continue;
            }
            if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private static boolean isIdentifierPart(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private TemplateTileData() {
    }
}
