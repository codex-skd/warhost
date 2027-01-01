package com.skd.warhost.gametest;

import com.skd.warhost.structure.builder.TemplateTileData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Optional;

/**
 * Verifies that the 1.12 teData payload of a rule reaches the placed block entity without making
 * template building fragile.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class TemplateTileDataGameTest {
    private static final String SIMPLE_DUNGEON = "minecraft:chests/simple_dungeon";
    private static final long SAMPLE_SEED = -5085291158849905657L;

    @GameTest(template = "empty")
    public static void appliesChestLootTableAndSeed(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:chest\",properties:{facing:\"west\"}},"
                + "teData:{LootTable:\"minecraft:chests/simple_dungeon\",LootTableSeed:-5085291158849905657L,"
                + "id:\"minecraft:chest\",Lock:\"\"}}";
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockState state = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof RandomizableContainerBlockEntity container)) {
            helper.fail("Chest block entity was not created at " + pos);
            return;
        }
        ResourceKey<?> expectedTable = ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.parse(SIMPLE_DUNGEON));
        if (!expectedTable.equals(container.getLootTable())) {
            helper.fail("Chest loot table was " + container.getLootTable() + " instead of " + expectedTable);
            return;
        }
        if (container.getLootTableSeed() != SAMPLE_SEED) {
            helper.fail("Chest loot seed was " + container.getLootTableSeed() + " instead of " + SAMPLE_SEED);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void emptyLootTableClearsLoot(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:chest\"},"
                + "teData:{LootTable:\"minecraft:\",LootTableSeed:123L,id:\"minecraft:chest\"}}";
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 1));
        BlockState state = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof RandomizableContainerBlockEntity container)) {
            helper.fail("Chest block entity was not created at " + pos);
            return;
        }
        if (container.getLootTable() != null) {
            helper.fail("Bare minecraft: loot table was applied as " + container.getLootTable());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void malformedOrMissingTileDataDoesNotThrow(GameTestHelper helper) {
        BlockPos malformedPos = helper.absolutePos(new BlockPos(3, 1, 1));
        BlockState malformedState = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(malformedPos, malformedState, 3);
        String unbalanced = "JSON:{blockState:{blockName:\"minecraft:chest\"},"
                + "teData:{LootTable:\"minecraft:chests/simple_dungeon\"";
        TemplateTileData.apply(helper.getLevel(), malformedPos, malformedState, unbalanced);
        if (!helper.getLevel().getBlockState(malformedPos).is(Blocks.CHEST)) {
            helper.fail("Unbalanced teData removed the placed chest");
            return;
        }

        BlockPos missingPos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockState missingState = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(missingPos, missingState, 3);
        String missing = "JSON:{blockState:{blockName:\"minecraft:chest\",properties:{facing:\"north\"}}}";
        TemplateTileData.apply(helper.getLevel(), missingPos, missingState, missing);
        if (!helper.getLevel().getBlockState(missingPos).is(Blocks.CHEST)) {
            helper.fail("Rule without teData removed the placed chest");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void extractsNestedTileDataWithQuotedBraces(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:chest\"},"
                + "teData:{id:\"minecraft:chest\",Lock:\"{nested} braces } {\","
                + "Display:{Name:\"{text}\"},LootTable:\"minecraft:chests/simple_dungeon\",LootTableSeed:42L}}";
        Optional<CompoundTag> extracted = TemplateTileData.extractTileData(ruleData);
        if (extracted.isEmpty()) {
            helper.fail("Extractor returned no compound for nested teData");
            return;
        }
        CompoundTag teData = extracted.get();
        if (!"{nested} braces } {".equals(teData.getString("Lock"))) {
            helper.fail("Quoted braces were cut: Lock=" + teData.getString("Lock"));
            return;
        }
        if (!"{text}".equals(teData.getCompound("Display").getString("Name"))) {
            helper.fail("Nested compound was not preserved: Display=" + teData.getCompound("Display"));
            return;
        }
        if (!SIMPLE_DUNGEON.equals(teData.getString("LootTable"))) {
            helper.fail("LootTable was " + teData.getString("LootTable") + " instead of " + SIMPLE_DUNGEON);
            return;
        }
        if (teData.getLong("LootTableSeed") != 42L) {
            helper.fail("LootTableSeed was " + teData.getLong("LootTableSeed") + " instead of 42");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void appliesVanillaSpawnerCreatureAndSettings(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 2);
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:mob_spawner\"},"
                + "teData:{id:\"minecraft:mob_spawner\",SpawnData:{id:\"minecraft:zombie\"},"
                + "Delay:20s,MinSpawnDelay:100s,MaxSpawnDelay:800s,SpawnCount:4s,"
                + "MaxNearbyEntities:6s,RequiredPlayerRange:16s,SpawnRange:4s}}";
        SpawnerBlockEntity spawner = placeSpawner(helper, relativePos, ruleData);
        if (spawner == null) {
            return;
        }
        if (!hasSpawnerEntity(helper, spawner, helper.absolutePos(relativePos), EntityType.ZOMBIE)) {
            return;
        }
        CompoundTag saved = spawner.getSpawner().save(new CompoundTag());
        if (saved.getShort("MinSpawnDelay") != 100) {
            helper.fail("Spawner MinSpawnDelay was " + saved.getShort("MinSpawnDelay") + " instead of 100");
            return;
        }
        if (saved.getShort("SpawnRange") != 4) {
            helper.fail("Spawner SpawnRange was " + saved.getShort("SpawnRange") + " instead of 4");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void appliesLegacyRenamedSpawnerCreature(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(2, 1, 2);
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:mob_spawner\"},"
                + "teData:{id:\"minecraft:mob_spawner\",SpawnData:{id:\"minecraft:zombie_pigman\"}}}";
        SpawnerBlockEntity spawner = placeSpawner(helper, relativePos, ruleData);
        if (spawner == null) {
            return;
        }
        if (!hasSpawnerEntity(helper, spawner, helper.absolutePos(relativePos), EntityType.ZOMBIFIED_PIGLIN)) {
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void unknownSpawnerCreatureLeavesSpawnerEmpty(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(3, 1, 2);
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:mob_spawner\"},"
                + "teData:{id:\"minecraft:mob_spawner\",SpawnData:{id:\"minecraft:not_a_mob\"}}}";
        SpawnerBlockEntity spawner = placeSpawner(helper, relativePos, ruleData);
        if (spawner == null) {
            return;
        }
        Entity display = spawner.getSpawner().getOrCreateDisplayEntity(helper.getLevel(), helper.absolutePos(relativePos));
        if (display != null) {
            helper.fail("Unknown spawner id produced " + display.getType() + " instead of an empty spawner");
            return;
        }
        helper.succeed();
    }

    private static SpawnerBlockEntity placeSpawner(GameTestHelper helper, BlockPos relativePos, String ruleData) {
        BlockPos pos = helper.absolutePos(relativePos);
        BlockState state = Blocks.SPAWNER.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof SpawnerBlockEntity spawner)) {
            helper.fail("Spawner block entity was not created at " + pos);
            return null;
        }
        return spawner;
    }

    private static boolean hasSpawnerEntity(GameTestHelper helper, SpawnerBlockEntity spawner,
                                            BlockPos pos, EntityType<?> expected) {
        Entity display = spawner.getSpawner().getOrCreateDisplayEntity(helper.getLevel(), pos);
        if (display == null) {
            helper.fail("Spawner at " + pos + " has no entity instead of " + expected);
            return false;
        }
        if (display.getType() != expected) {
            helper.fail("Spawner at " + pos + " spawns " + display.getType() + " instead of " + expected);
            return false;
        }
        return true;
    }

    private TemplateTileDataGameTest() {
    }
}
