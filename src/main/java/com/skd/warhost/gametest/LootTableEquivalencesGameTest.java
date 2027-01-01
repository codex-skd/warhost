package com.skd.warhost.gametest;

import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.init.AWStructureBlocks;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.tile.TileAdvancedLootChest;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * Verifies the approved 1.12 loot table mapping: targets and shipped inject tables exist, template
 * placement resolves the ids, and a dry run over the whole pack reports no unresolved references.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class LootTableEquivalencesGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-loot-table-test");
    private static final String[] TEMPLATE_ROOTS = {
            "/assets/warhost/template"
    };
    private static final String INJECT_NAMESPACE = "warhost";
    private static final String INJECT_PREFIX = "inject/chests/";
    private static final int INJECT_TABLES = 7;
    private static final int INJECT_ROLLS = 200;
    private static final int MAX_REPORTED_MISSING = 20;
    private static final String GENERATE_ENV = "WARHOST_GENERATE_LOOT";

    @GameTest(template = "empty")
    public static void substituteTargetsExist(GameTestHelper helper) {
        if (isGenerating()) {
            helper.succeed();
            return;
        }
        Set<ResourceLocation> targets = new LinkedHashSet<>(LootTableEquivalences.entries().values());
        targets.addAll(injectTables(helper));
        List<String> bad = new ArrayList<>();
        for (ResourceLocation target : targets) {
            LootTable table = helper.getLevel().getServer().reloadableRegistries()
                    .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, target));
            if (table == LootTable.EMPTY) bad.add(target.toString());
        }
        LOGGER.info("Loot table equivalence targets checked: {}, missingOrEmpty={}", targets.size(), bad);
        if (!LootTableEquivalences.hasEntry(ResourceLocation.parse("minecraft:chests/village_blacksmith"))) {
            helper.fail("Loot table equivalence resource was not loaded");
            return;
        }
        if (!bad.isEmpty()) {
            helper.fail("Substitute loot table targets are missing or empty: " + bad);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void injectTablesRollRegisteredItems(GameTestHelper helper) {
        List<ResourceLocation> tables = injectTables(helper);
        if (tables.size() != INJECT_TABLES) {
            helper.fail("Expected " + INJECT_TABLES + " warhost:" + INJECT_PREFIX + " tables but found " + tables);
            return;
        }
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        for (ResourceLocation id : tables) {
            List<ItemStack> rolled = roll(helper, id, INJECT_ROLLS, origin);
            if (rolled.isEmpty()) {
                helper.fail("Loot table " + id + " produced no items in " + INJECT_ROLLS + " rolls");
                return;
            }
            for (ItemStack stack : rolled) {
                if (stack.isEmpty()) continue;
                if (BuiltInRegistries.ITEM.getKey(stack.getItem()) == null) {
                    helper.fail("Loot table " + id + " produced unregistered item " + stack);
                    return;
                }
            }
            LOGGER.info("Inject loot table roll check: {} produced {} item stacks in {} rolls",
                    id, rolled.size(), INJECT_ROLLS);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vanillaBlacksmithIsRemapped(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:chest\"},"
                + "teData:{LootTable:\"minecraft:chests/village_blacksmith\",id:\"minecraft:chest\"}}";
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockState state = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof RandomizableContainerBlockEntity container)) {
            helper.fail("Chest block entity was not created at " + pos);
            return;
        }
        ResourceKey<LootTable> expected = ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.parse("minecraft:chests/village/village_weaponsmith"));
        if (!expected.equals(container.getLootTable())) {
            helper.fail("Remapped chest loot table was " + container.getLootTable() + " instead of " + expected);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void advancedLootChestIsRemapped(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"warhost:advanced_loot_chest\"},"
                + "teData:{id:\"warhost:advanced_loot_chest\",lootSettings:{hasLoot:1b,"
                + "lootTableName:\"ancientwarfare:inject/chests/simple_dungeon\",lootRolls:2}}}";
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 1));
        BlockState state = AWStructureBlocks.ADVANCED_LOOT_CHEST.get().defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof TileAdvancedLootChest chest)) {
            helper.fail("Advanced loot chest block entity was not created at " + pos);
            return;
        }
        ResourceLocation expected = ResourceLocation.parse("warhost:inject/chests/simple_dungeon");
        Optional<ResourceLocation> actual = chest.getLootSettings().getLootTableName();
        if (actual.isEmpty() || !expected.equals(actual.get())) {
            helper.fail("Advanced loot chest table was " + actual + " instead of " + expected);
            return;
        }
        if (!chest.getLootSettings().hasLoot()) {
            helper.fail("Advanced loot chest lost its hasLoot flag");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void allTemplateLootTablesResolve(GameTestHelper helper) {
        if (isGenerating()) {
            helper.succeed();
            return;
        }
        List<String> resources = new ArrayList<>();
        for (String root : TEMPLATE_ROOTS) {
            try {
                resources.addAll(FullPackConversionGameTest.listTemplates(root));
            } catch (Exception e) {
                LOGGER.warn("Could not enumerate templates under {}", root, e);
            }
        }
        Set<String> seen = new HashSet<>();
        resources.removeIf(resource -> !seen.add(resource.replace('\\', '/')));
        resources.sort(java.util.Comparator.naturalOrder());

        Map<String, Integer> totals = new TreeMap<>();
        Set<String> missing = new LinkedHashSet<>();
        int parsed = 0;
        int failed = 0;
        for (String resource : resources) {
            try (InputStream in = LootTableEquivalencesGameTest.class.getResourceAsStream(resource)) {
                if (in == null) {
                    failed++;
                    continue;
                }
                StructureTemplate template = TemplateLoader.load(in, resource);
                if (template == null || template.getBlockRuleData() == null) {
                    failed++;
                    continue;
                }
                parsed++;
                for (String ruleData : template.getBlockRuleData().values()) {
                    Optional<CompoundTag> extracted = TemplateTileData.extractTileData(ruleData);
                    if (extracted.isEmpty()) continue;
                    CompoundTag teData = extracted.get();
                    collectReference(helper, teData.getString("LootTable"), totals, missing);
                    CompoundTag lootSettings = teData.getCompound("lootSettings");
                    if (lootSettings.contains("lootTableName", Tag.TAG_STRING)) {
                        collectReference(helper, lootSettings.getString("lootTableName"), totals, missing);
                    }
                }
            } catch (Exception e) {
                failed++;
                LOGGER.warn("Failed to parse template {}: {}", resource, e.toString());
            }
        }

        long references = totals.values().stream().mapToLong(Integer::longValue).sum();
        LOGGER.info("Template loot table dry run: templatesParsed={}, templatesFailed={}, references={}, distinctTables={}",
                parsed, failed, references, totals.size());
        LOGGER.info("Template loot table dry run totals per resolved table: {}", totals);
        if (!missing.isEmpty()) {
            List<String> reported = missing.stream().limit(MAX_REPORTED_MISSING).toList();
            helper.fail("Resolved loot tables are missing (" + missing.size() + "): " + reported);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void generatedTablesRollRegisteredItems(GameTestHelper helper) {
        if (isGenerating()) {
            helper.succeed();
            return;
        }
        List<ResourceLocation> tables = generatedTables(helper);
        if (tables.isEmpty()) {
            helper.fail("No generated warhost:chests/** or warhost:entities/** loot tables were loaded");
            return;
        }
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        int totalStacks = 0;
        for (ResourceLocation id : tables) {
            List<ItemStack> rolled = roll(helper, id, INJECT_ROLLS, origin);
            if (rolled.isEmpty()) {
                helper.fail("Generated loot table " + id + " produced no items in " + INJECT_ROLLS + " rolls");
                return;
            }
            for (ItemStack stack : rolled) {
                if (stack.isEmpty()) continue;
                if (BuiltInRegistries.ITEM.getKey(stack.getItem()) == null) {
                    helper.fail("Generated loot table " + id + " produced unregistered item " + stack);
                    return;
                }
            }
            totalStacks += rolled.size();
        }
        LOGGER.info("Generated loot table roll check: tables={}, rollsPerTable={}, itemStacks={}",
                tables.size(), INJECT_ROLLS, totalStacks);
        helper.succeed();
    }

    private static boolean isGenerating() {
        return "1".equals(System.getenv(GENERATE_ENV));
    }

    private static void collectReference(GameTestHelper helper, String raw, Map<String, Integer> totals,
                                         Set<String> missing) {
        if (LootTableEquivalences.isEmptyId(raw)) return;
        ResourceLocation id = ResourceLocation.tryParse(raw.trim());
        if (id == null) {
            missing.add("unparseable:" + raw);
            return;
        }
        ResourceLocation resolved = LootTableEquivalences.resolve(id);
        totals.merge(resolved.toString(), 1, Integer::sum);
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, resolved));
        if (table == LootTable.EMPTY) {
            missing.add(resolved.toString());
        }
    }

    private static List<ResourceLocation> injectTables(GameTestHelper helper) {
        return helper.getLevel().getServer().reloadableRegistries().getKeys(Registries.LOOT_TABLE).stream()
                .filter(id -> INJECT_NAMESPACE.equals(id.getNamespace()) && id.getPath().startsWith(INJECT_PREFIX))
                .sorted(java.util.Comparator.comparing(ResourceLocation::toString))
                .toList();
    }

    private static List<ResourceLocation> generatedTables(GameTestHelper helper) {
        return helper.getLevel().getServer().reloadableRegistries().getKeys(Registries.LOOT_TABLE).stream()
                .filter(id -> INJECT_NAMESPACE.equals(id.getNamespace()))
                .filter(id -> id.getPath().startsWith("chests/") || id.getPath().startsWith("entities/"))
                .sorted(java.util.Comparator.comparing(ResourceLocation::toString))
                .toList();
    }

    private static List<ItemStack> roll(GameTestHelper helper, ResourceLocation id, int rolls, BlockPos origin) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
        if (table == LootTable.EMPTY) return List.of();
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(origin))
                .create(LootContextParamSets.CHEST);
        RandomSource random = RandomSource.create(0x5EEDL + id.hashCode());
        List<ItemStack> stacks = new ArrayList<>();
        for (int roll = 0; roll < rolls; roll++) {
            stacks.addAll(table.getRandomItems(params, random));
        }
        return stacks;
    }

    private LootTableEquivalencesGameTest() {
    }
}
