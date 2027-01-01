package com.skd.warhost.gametest;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.block.BlockAdvancedLootChest;
import com.skd.warhost.structure.builder.StructureBuilder;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.converter.BlockStateConverter.AirFallback;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class StructureConversionGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-structure-test");
    private static final String SAMPLE_TEMPLATE = "/assets/warhost/template/AWTribalBrigand/BanditCampBirchSmall.aws";
    private static final String SAMPLE_NAME = "BanditCampBirchSmall";
    // High above the test platform so the volume starts as air and nothing skipped can hide behind terrain.
    private static final int BUILD_Y = 250;

    @GameTest(template = "empty")
    public static void convertsLegacyBlockStates(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth")) return;
        assertConverted(helper, "minecraft:planks", Map.of("variant", "spruce"),
                "minecraft:spruce_planks", Map.of());
        assertConverted(helper, "minecraft:log", Map.of("variant", "birch", "axis", "y"),
                "minecraft:birch_log", Map.of("axis", "y"));
        assertConverted(helper, "minecraft:stone", Map.of("variant", "granite"),
                "minecraft:granite", Map.of());
        assertConverted(helper, "minecraft:wool", Map.of("color", "silver"),
                "minecraft:light_gray_wool", Map.of());
        assertConverted(helper, "minecraft:stained_hardened_clay", Map.of("color", "red"),
                "minecraft:red_terracotta", Map.of());
        assertConverted(helper, "minecraft:stone_slab", Map.of("variant", "quartz", "half", "top"),
                "minecraft:quartz_slab", Map.of("type", "top"));
        assertConverted(helper, "minecraft:double_stone_slab", Map.of("variant", "brick"),
                "minecraft:brick_slab", Map.of("type", "double"));
        assertConverted(helper, "minecraft:quartz_block", Map.of("variant", "lines_y"),
                "minecraft:quartz_pillar", Map.of("axis", "y"));
        assertConverted(helper, "minecraft:leaves", Map.of("variant", "oak", "check_decay", "false", "decayable", "true"),
                "minecraft:oak_leaves", Map.of("persistent", "true"));
        assertConverted(helper, "minecraft:grass", Map.of(),
                "minecraft:grass_block", Map.of());
        assertConverted(helper, "minecraft:brown_mushroom_block", Map.of("variant", "east"),
                "minecraft:brown_mushroom_block", Map.of("up", "true", "east", "true", "north", "false"));
        assertState(helper, BlockStateConverter.convertFromRuleData(
                        "JSON:{blockState:{blockName:\"minecraft:bed\",properties:{part:\"head\",facing:\"east\",occupied:\"false\"}},bedColor:14}"),
                "minecraft:red_bed", Map.of("part", "head", "facing", "east", "occupied", "false"));
        assertConverted(helper, "minecraft:wooden_door",
                Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false"),
                "minecraft:oak_door",
                Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false"));
        assertConverted(helper, "rustic:barrel", Map.of(),
                "rustic_hearth:barrel", Map.of());
        assertConverted(helper, "rustic:tomato_crop", Map.of("age", "3"),
                "rustic_hearth:tomato_crop", Map.of());
        assertConverted(helper, "rustic:leaves_apple", Map.of("apple_age", "0"),
                "rustic_hearth:apple_leaves", Map.of());
        assertConverted(helper, "rustic:log", Map.of("variant", "olive", "axis", "y"),
                "rustic_hearth:olive_log", Map.of("axis", "y"));
        assertConverted(helper, "eplus:advanced_table", Map.of(),
                "enchanters_bench:advanced_table", Map.of());
        assertConverted(helper, "simplytea:tea_trunk", Map.of("type", "middle"),
                "steeped:tea_trunk", Map.of("type", "MIDDLE"));
        if (ModList.get().isLoaded("waystones")) {
            assertConverted(helper, "waystones:waystone", Map.of("base", "true", "facing", "north"),
                    "waystones:waystone", Map.of("half", "lower", "facing", "north"));
        }
        assertConverted(helper, "ancientwarfarestructure:advanced_spawner", Map.of(),
                "warhost:advanced_spawner", Map.of());
        BlockState legacyChest = BlockStateConverter.convertFromRuleData(
                "JSON:{blockState:{blockName:\"ancientwarfarestructure:advanced_loot_chest\","
                        + "properties:{facing:\"west\"}}}");
        assertState(helper, legacyChest, "warhost:advanced_loot_chest", Map.of("facing", "west"));
        if (BlockTools.rotateFacing(legacyChest, 1).getValue(BlockAdvancedLootChest.FACING) != Direction.NORTH) {
            helper.fail("Rotating a west-facing legacy advanced loot chest did not turn it north");
            return;
        }
        assertConverted(helper, "minecraft:torch", Map.of("facing", "north"),
                "minecraft:wall_torch", Map.of("facing", "north"));
        assertConverted(helper, "minecraft:torch", Map.of("facing", "up"),
                "minecraft:torch", Map.of());
        assertConverted(helper, "minecraft:redstone_torch", Map.of("facing", "east"),
                "minecraft:redstone_wall_torch", Map.of("facing", "east"));
        assertConverted(helper, "minecraft:unlit_redstone_torch", Map.of("facing", "up"),
                "minecraft:redstone_torch", Map.of("lit", "false"));
        assertConverted(helper, "minecraft:lit_furnace", Map.of("facing", "west"),
                "minecraft:furnace", Map.of("facing", "west", "lit", "true"));

        BlockStateConverter.resetAirFallbackCounts();
        assertAir(helper, "quark:something");
        if (BlockStateConverter.getAirFallbackCount(AirFallback.FOREIGN, "quark") != 1) {
            helper.fail("quark:something was not counted as a foreign air fallback");
            return;
        }
        assertAir(helper, "ancientwarfarestructure:loot_chest");
        if (BlockStateConverter.getAirFallbackCount(AirFallback.PORT_PENDING, "ancientwarfarestructure") != 1) {
            helper.fail("ancientwarfarestructure:loot_chest was not counted as port_pending");
            return;
        }
        assertAir(helper, "ancientwarfarestructure:gate_proxy");
        if (BlockStateConverter.getAirFallbackCount(AirFallback.PORT_PENDING, "ancientwarfarestructure") != 2) {
            helper.fail("ancientwarfarestructure:gate_proxy was not counted as port_pending");
            return;
        }
        assertAir(helper, "minecraft:foo");
        if (BlockStateConverter.getAirFallbackCount(AirFallback.UNKNOWN, "minecraft") != 1) {
            helper.fail("minecraft:foo was not counted as an unknown air fallback");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void convertsNewForeignSubstitutes(GameTestHelper helper) {
        int[] checked = {0};
        assertSub(helper, checked, "iceandfire:dread_torch", Map.of("facing", "up"),
                "minecraft:soul_torch", Map.of());
        assertSub(helper, checked, "iceandfire:dread_torch", Map.of("facing", "north"),
                "minecraft:soul_wall_torch", Map.of("facing", "north"));
        assertSub(helper, checked, "zawa:steelbar_door",
                Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false", "powered", "false"),
                "minecraft:iron_door",
                Map.of("facing", "south", "half", "lower", "hinge", "left", "open", "false"));
        assertSub(helper, checked, "zawa:bamboo", Map.of(), "minecraft:bamboo", Map.of());
        for (String skull : new String[]{"betteranimalsplus:hirschgeistskull_1", "betteranimalsplus:wolfhead_1",
                "betteranimalsplus:wolfhead_2", "betteranimalsplus:wolfhead_3", "betteranimalsplus:wolfhead_6",
                "betteranimalsplus:bearhead_1"}) {
            assertSub(helper, checked, skull, Map.of("facing", "north"),
                    "minecraft:skeleton_wall_skull", Map.of("facing", "north"));
        }
        assertSub(helper, checked, "betteranimalsplus:wolfhead_1", Map.of("facing", "up"),
                "minecraft:skeleton_skull", Map.of());
        assertSub(helper, checked, "byg:aspen_sapling", Map.of(), "minecraft:birch_sapling", Map.of());
        for (String flower : new String[]{"dungeontactics:flower_xp", "dungeontactics:flower_ailment",
                "dungeontactics:flower_tangle", "dungeontactics:flower_bark", "dungeontactics:flower_fade"}) {
            assertSub(helper, checked, flower, Map.of(), "minecraft:poppy", Map.of());
        }
        assertSub(helper, checked, "harvestcraft:chocolatesprinklecake", Map.of(), "minecraft:cake", Map.of());
        assertSub(helper, checked, "structurize:blocktimberframe_oak_horizontalnocap", Map.of(),
                "minecraft:oak_planks", Map.of());
        assertSub(helper, checked, "structurize:blocktimberframe_jungle_horizontalnocap", Map.of(),
                "minecraft:jungle_planks", Map.of());
        assertSub(helper, checked, "biomesoplenty:mud", Map.of(), "minecraft:mud", Map.of());
        assertSub(helper, checked, "minecraftfuture:grindstone", Map.of(), "minecraft:grindstone", Map.of());
        assertSub(helper, checked, "explorercraft:basalt", Map.of(), "minecraft:basalt", Map.of());
        assertSub(helper, checked, "spookybiomes:ghostly_planks", Map.of(), "minecraft:birch_planks", Map.of());
        assertSub(helper, checked, "mowziesmobs:painted_acacia_slab", Map.of("half", "bottom"),
                "minecraft:acacia_slab", Map.of("type", "bottom"));
        assertSub(helper, checked, "mowziesmobs:painted_acacia_slab", Map.of("half", "top"),
                "minecraft:acacia_slab", Map.of("type", "top"));
        assertSub(helper, checked, "iceandfire:chared_grass", Map.of(), "minecraft:coarse_dirt", Map.of());
        assertSub(helper, checked, "iceandfire:frozen_grass", Map.of(), "minecraft:snow_block", Map.of());
        assertSub(helper, checked, "iceandfire:frozen_dirt", Map.of(), "minecraft:snow_block", Map.of());
        assertSub(helper, checked, "iceandfire:frozen_stone", Map.of(), "minecraft:packed_ice", Map.of());
        assertSub(helper, checked, "iceandfire:frozen_cobblestone", Map.of(), "minecraft:packed_ice", Map.of());
        assertSub(helper, checked, "iceandfire:dragon_ice", Map.of(), "minecraft:packed_ice", Map.of());
        LOGGER.info("New foreign substitute conversions checked: {}", checked[0]);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void convertsVanillaSubstitutesForUnportedMods(GameTestHelper helper) {
        int[] checked = {0};
        // Ice and Fire
        assertSub(helper, checked, "iceandfire:goldpile", Map.of("layers", "3"),
                "minecraft:gold_ore", Map.of());
        assertSub(helper, checked, "iceandfire:dread_stone_stairs",
                Map.of("half", "top", "shape", "straight", "facing", "west"),
                "minecraft:polished_blackstone_brick_stairs",
                Map.of("half", "top", "shape", "straight", "facing", "west"));
        assertSub(helper, checked, "iceandfire:dread_stone_slab", Map.of("half", "top"),
                "minecraft:polished_blackstone_brick_slab", Map.of("type", "top"));
        assertSub(helper, checked, "iceandfire:dragon_bone_block", Map.of("axis", "y"),
                "minecraft:bone_block", Map.of("axis", "y"));
        assertSub(helper, checked, "iceandfire:lectern", Map.of("facing", "east"),
                "minecraft:lectern", Map.of("facing", "east"));
        // Pam's HarvestCraft
        assertSub(helper, checked, "harvestcraft:pamcorncrop", Map.of("age", "3"),
                "minecraft:wheat", Map.of("age", "7"));
        assertSub(helper, checked, "harvestcraft:pambeancrop", Map.of("age", "1"),
                "minecraft:wheat", Map.of("age", "2"));
        assertSub(helper, checked, "harvestcraft:pamdragonfruit", Map.of("age", "2"),
                "minecraft:sweet_berry_bush", Map.of("age", "2"));
        assertSub(helper, checked, "harvestcraft:pamcashew", Map.of("age", "2"),
                "minecraft:oak_sapling", Map.of());
        assertSub(helper, checked, "harvestcraft:apiary", Map.of("facing", "east"),
                "minecraft:beehive", Map.of("facing", "east"));
        // Quark
        assertSub(helper, checked, "quark:world_stone_bricks", Map.of("variant", "stone_marble_bricks"),
                "minecraft:quartz_bricks", Map.of());
        assertSub(helper, checked, "quark:marble", Map.of("variant", "stone_marble"),
                "minecraft:calcite", Map.of());
        assertSub(helper, checked, "quark:stained_clay_tiles_cyan_stairs",
                Map.of("half", "bottom", "shape", "straight", "facing", "south"),
                "minecraft:stone_brick_stairs",
                Map.of("half", "bottom", "shape", "straight", "facing", "south"));
        assertSub(helper, checked, "quark:stained_clay_tiles_cyan_slab", Map.of("half", "bottom"),
                "minecraft:stone_brick_slab", Map.of("type", "bottom"));
        assertSub(helper, checked, "quark:limestone_wall",
                Map.of("east", "false", "south", "false", "north", "false", "west", "false", "up", "false"),
                "minecraft:sandstone_wall",
                Map.of("east", "none", "south", "none", "north", "none", "west", "none"));
        // Ice and Fire blocks that now have substitutes must not fall back to air.
        assertSub(helper, checked, "iceandfire:dread_spawner", Map.of(),
                "minecraft:spawner", Map.of());
        assertSub(helper, checked, "iceandfire:pixie_house", Map.of("facing", "north"),
                "minecraft:red_mushroom_block", Map.of());
        assertSub(helper, checked, "iceandfire:dragon_ice_spikes", Map.of(),
                "minecraft:packed_ice", Map.of());
        assertSub(helper, checked, "iceandfire:sapphire_block", Map.of(),
                "minecraft:lapis_block", Map.of());
        assertSub(helper, checked, "iceandfire:dragonscale_silver", Map.of(),
                "minecraft:light_gray_glazed_terracotta", Map.of());
        assertSub(helper, checked, "harvestcraft:windygarden", Map.of(),
                "minecraft:sweet_berry_bush", Map.of());
        LOGGER.info("Unported mod substitute conversions checked: {}", checked[0]);
        helper.succeed();
    }

    private static void assertSub(GameTestHelper helper, int[] checked, String source, Map<String, String> properties,
                                  String expectedId, Map<String, String> expectedProperties) {
        checked[0]++;
        assertConverted(helper, source, properties, expectedId, expectedProperties);
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void convertsAndPlacesComfortsBeds(GameTestHelper helper) {
        if (!ModList.get().isLoaded("comforts")) {
            // Comforts is only on the client/server run classpath (its SpectreLib breaks GameTest
            // mock players), so this check runs only when the test server is started with it.
            LOGGER.info("convertsAndPlacesComfortsBeds skipped: Comforts is not loaded");
            helper.succeed();
            return;
        }
        assertConverted(helper, "comforts:hammock_white",
                Map.of("part", "foot", "facing", "west", "occupied", "false"),
                "comforts:hammock_white",
                Map.of("part", "foot", "facing", "west", "occupied", "false"));
        assertConverted(helper, "comforts:hammock_silver",
                Map.of("part", "foot", "facing", "north", "occupied", "false"),
                "comforts:hammock_light_gray",
                Map.of("part", "foot", "facing", "north", "occupied", "false"));
        assertConverted(helper, "comforts:sleeping_bag_pink",
                Map.of("part", "head", "facing", "east", "occupied", "false"),
                "comforts:sleeping_bag_pink",
                Map.of("part", "head", "facing", "east", "occupied", "false"));
        assertConverted(helper, "comforts:sleeping_bag_pink",
                Map.of("part", "head", "facing", "west", "occupied", "false"),
                "comforts:sleeping_bag_pink",
                Map.of("part", "head", "facing", "west", "occupied", "false"));

        for (int turns = 0; turns < 4; turns++) {
            if (!assertHammockPlacement(helper, turns)) {
                return;
            }
        }
        helper.succeed();
    }

    private static boolean assertHammockPlacement(GameTestHelper helper, int turns) {
        StructureTemplate template = comfortsHammockTemplate();
        BlockPos anchor = helper.absolutePos(new BlockPos(1, 0, 1));
        BlockPos origin = new BlockPos(anchor.getX() + turns * 8, BUILD_Y, anchor.getZ());
        StructureBuilder.build(helper.getLevel(), origin, template, turns);

        BlockPos footPos = BlockTools.rotateInArea(new BlockPos(1, 0, 1), 3, 3, turns).offset(origin);
        Direction facing = BlockTools.rotateFacing(Direction.NORTH, turns);
        BlockPos headPos = footPos.relative(facing);

        BlockState foot = helper.getLevel().getBlockState(footPos);
        BlockState head = helper.getLevel().getBlockState(headPos);
        if (!isTestHammock(foot) || foot.getValue(BedBlock.PART) != BedPart.FOOT
                || foot.getValue(BedBlock.FACING) != facing) {
            helper.fail("turns=" + turns + ": hammock foot at " + footPos + " is " + foot
                    + " instead of comforts:hammock_white[part=foot,facing=" + facing + "]");
            return false;
        }
        if (!isTestHammock(head) || head.getValue(BedBlock.PART) != BedPart.HEAD
                || head.getValue(BedBlock.FACING) != facing) {
            helper.fail("turns=" + turns + ": hammock head at " + headPos + " is " + head
                    + " instead of comforts:hammock_white[part=head,facing=" + facing + "]");
            return false;
        }
        return true;
    }

    private static StructureTemplate comfortsHammockTemplate() {
        StructureTemplate template = new StructureTemplate("comforts_hammock_test", 3, 1, 3, 0, 0, 0);
        short[] data = new short[9];
        data[4] = 1; // y=0, z=1, x=1
        template.setTemplateData(data);
        template.setBlockRules(Map.of(1, "comforts:hammock_white"));
        template.setBlockRuleData(Map.of(1, "JSON:{blockState:{blockName:\"comforts:hammock_white\","
                + "properties:{part:\"foot\",facing:\"north\",occupied:\"false\"}},"
                + "teData:{id:\"comforts:tile_entity_hammock\",occupied:0b}}"));
        template.setEntityRules(List.of());
        template.setValidationData(Map.of());
        return template;
    }

    private static boolean isTestHammock(BlockState state) {
        return ResourceLocation.fromNamespaceAndPath("comforts", "hammock_white")
                .equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void buildsSampleTemplate(GameTestHelper helper) {
        BlockStateConverter.resetAirFallbackCounts();
        StructureTemplateManager.loadFromResource(SAMPLE_TEMPLATE);
        StructureTemplate template = StructureTemplateManager.get(SAMPLE_NAME);
        if (template == null || template.getTemplateData() == null) {
            helper.fail("Could not load sample template " + SAMPLE_TEMPLATE);
            return;
        }

        BlockPos anchor = helper.absolutePos(new BlockPos(1, 0, 1));
        BlockPos origin = new BlockPos(anchor.getX(), BUILD_Y, anchor.getZ());
        StructureBuilder.build(helper.getLevel(), origin, template);
        // Snapshot before re-converting rules below, otherwise the expectation pass counts twice.
        Map<String, Long> pendingByNamespace = BlockStateConverter.getAirFallbackCounts(AirFallback.PORT_PENDING);
        Map<String, Long> foreignByNamespace = BlockStateConverter.getAirFallbackCounts(AirFallback.FOREIGN);
        Map<String, Long> unknownByNamespace = BlockStateConverter.getAirFallbackCounts(AirFallback.UNKNOWN);

        short[] data = template.getTemplateData();
        Map<Integer, String> rules = template.getBlockRules();
        Map<Integer, String> ruleData = template.getBlockRuleData();
        int sx = template.sizeX;
        int sy = template.sizeY;
        int sz = template.sizeZ;

        int nonZero = 0;
        int expectedNonAir = 0;
        int actualNonAir = 0;
        int expectedStone = 0;
        int unexpectedStone = 0;
        int planksOrLogs = 0;

        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int idx = (y * sx * sz) + (z * sx) + x;
                    if (idx >= data.length) continue;
                    int ruleId = data[idx];
                    if (ruleId == 0) continue;
                    nonZero++;
                    String blockName = rules.get(ruleId);
                    // Rules the parser did not store are skipped by the builder.
                    if (blockName == null) continue;

                    String rawRuleData = ruleData.get(ruleId);
                    BlockState expected = rawRuleData != null
                            ? BlockStateConverter.convertFromRuleData(rawRuleData)
                            : BlockStateConverter.convert(blockName, 0);
                    if (!expected.isAir()) expectedNonAir++;
                    if (expected.is(Blocks.STONE)) expectedStone++;

                    BlockPos pos = origin.offset(x - template.offsetX, y - template.offsetY, z - template.offsetZ);
                    BlockState actual = helper.getLevel().getBlockState(pos);
                    if (!actual.isAir()) actualNonAir++;
                    if (actual.is(Blocks.STONE)) {
                        if (!expected.is(Blocks.STONE)) unexpectedStone++;
                    }
                    if (actual.is(BlockTags.PLANKS) || actual.is(BlockTags.LOGS)) planksOrLogs++;
                }
            }
        }

        long portPending = sum(pendingByNamespace);
        long foreign = sum(foreignByNamespace);
        long unknown = sum(unknownByNamespace);
        int eligible = Math.max(0, nonZero - (int) (portPending + foreign));

        LOGGER.info("Sample template build: cells={}, expectedNonAir={}, actualNonAir={}, expectedPlanksOrLogs={}, " +
                        "expectedStone={}, unexpectedStone={}, portPending={}, foreign={}, unknown={}",
                nonZero, expectedNonAir, actualNonAir, planksOrLogs, expectedStone, unexpectedStone,
                portPending, foreign, unknown);
        LOGGER.info("Air fallbacks by namespace: port_pending={}, foreign={}, unknown={}",
                pendingByNamespace, foreignByNamespace, unknownByNamespace);

        if (nonZero == 0 || expectedNonAir == 0) {
            helper.fail("Sample template produced no block cells");
            return;
        }
        if (actualNonAir < eligible / 2) {
            helper.fail("Only " + actualNonAir + " non-air blocks were placed out of " + eligible + " eligible template cells");
            return;
        }
        if (planksOrLogs < 1) {
            helper.fail("Sample template did not place any planks or logs");
            return;
        }
        if (unexpectedStone > 0) {
            helper.fail("Missing rules produced " + unexpectedStone + " unexpected stone blocks");
            return;
        }
        helper.succeed();
    }

    private static void assertConverted(GameTestHelper helper, String blockName, Map<String, String> properties,
                                        String expectedId, Map<String, String> expectedProperties) {
        assertState(helper, BlockStateConverter.convert(blockName, properties), expectedId, expectedProperties);
    }

    private static void assertState(GameTestHelper helper, BlockState state,
                                    String expectedId, Map<String, String> expectedProperties) {
        ResourceLocation actualId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!actualId.toString().equals(expectedId)) {
            helper.fail("Converted to " + actualId + " instead of " + expectedId);
            return;
        }
        Map<String, String> actualProperties = new HashMap<>();
        state.getValues().forEach((property, value) -> actualProperties.put(property.getName(), value.toString()));
        for (Map.Entry<String, String> entry : expectedProperties.entrySet()) {
            String actual = actualProperties.get(entry.getKey());
            if (!entry.getValue().equals(actual)) {
                helper.fail(expectedId + " has " + entry.getKey() + "=" + actual
                        + " instead of " + entry.getValue());
                return;
            }
        }
    }

    private static void assertAir(GameTestHelper helper, String blockName) {
        BlockState state = BlockStateConverter.convert(blockName, Map.of());
        if (!state.isAir()) {
            helper.fail(blockName + " converted to " + BuiltInRegistries.BLOCK.getKey(state.getBlock())
                    + " instead of air");
        }
    }

    private static long sum(Map<String, Long> counts) {
        long total = 0L;
        for (long value : counts.values()) total += value;
        return total;
    }

    private StructureConversionGameTest() {
    }
}
