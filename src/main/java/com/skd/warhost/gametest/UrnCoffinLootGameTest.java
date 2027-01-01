package com.skd.warhost.gametest;

import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.init.AWStructureBlocks;
import com.skd.warhost.structure.tile.LootSettings;
import com.skd.warhost.structure.tile.TileCoffin;
import com.skd.warhost.structure.tile.TileStoneCoffin;
import com.skd.warhost.structure.tile.TileUrn;
import com.skd.warhost.structure.tile.TileWoodenCoffin;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Verifies that the legacy 1.12 tile entity payload of urns and coffins keeps its loot settings when
 * a structure template placed it, and that the configured loot still reaches the world when the
 * container is broken or opened.
 */
@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class UrnCoffinLootGameTest {
    private static final ResourceLocation URN_LOOT_TABLE = ResourceLocation.parse("warhost:chests/brigand");
    private static final ResourceLocation WOODEN_COFFIN_LOOT_TABLE = ResourceLocation.parse("warhost:chests/undead");
    private static final ResourceLocation STONE_COFFIN_LOOT_TABLE =
            ResourceLocation.parse("warhost:chests/gravestone_medium_value");

    @GameTest(template = "empty")
    public static void urnKeepsLegacyLootAndDropsOnBreak(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        String ruleData = "JSON:{blockState:{blockName:\"warhost:urn\"},"
                + "teData:{id:\"ancientwarfarestructure:urn_tile\",lootSettings:{"
                + "lootRolls:2,splashPotion:0b,hasMessage:0b,hasLoot:1b,"
                + "lootTableName:\"ancientwarfare:chests/brigand\",spawnEntity:0b}}}";
        if (!placeWithTemplateData(helper, pos, AWStructureBlocks.URN.get(), ruleData)) {
            return;
        }
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof TileUrn urn)) {
            helper.fail("Urn block entity was not created at " + pos);
            return;
        }
        if (!assertLootSettings(helper, "urn", urn.getLootSettings(), URN_LOOT_TABLE, 2)) {
            return;
        }

        helper.getLevel().destroyBlock(pos, false);
        int dropped = countDroppedItems(helper, pos);
        if (dropped <= 0) {
            helper.fail("Breaking the urn dropped no items from " + URN_LOOT_TABLE);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void woodenCoffinKeepsLegacyLootAndDropsOnBreak(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 2));
        String ruleData = "JSON:{blockState:{blockName:\"warhost:wooden_coffin\","
                + "properties:{variant:\"oak\",invisible:\"false\"}},"
                + "teData:{variant:\"spruce\",lootSettings:{lootRolls:1,splashPotion:0b,hasLoot:1b,"
                + "lootTableName:\"ancientwarfare:chests/undead\",spawnEntity:0b,entity:\"minecraft:\"},"
                + "id:\"ancientwarfarestructure:wooden_coffin\",opening:0b,upright:0b,open:0b,"
                + "direction:\"east\"}}";
        if (!placeWithTemplateData(helper, pos, AWStructureBlocks.WOODEN_COFFIN.get(), ruleData)) {
            return;
        }
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof TileWoodenCoffin coffin)) {
            helper.fail("Wooden coffin block entity was not created at " + pos);
            return;
        }
        if (!assertLootSettings(helper, "wooden coffin", coffin.getLootSettings(),
                WOODEN_COFFIN_LOOT_TABLE, 1)) {
            return;
        }

        helper.getLevel().destroyBlock(pos, false);
        int dropped = countDroppedItems(helper, pos);
        if (dropped <= 0) {
            helper.fail("Breaking the wooden coffin dropped no items from " + WOODEN_COFFIN_LOOT_TABLE);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void stoneCoffinKeepsLegacyLootAndDropsWhenOpened(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 3));
        String ruleData = "JSON:{blockState:{blockName:\"warhost:stone_coffin\","
                + "properties:{variant:\"prismarine\",invisible:\"false\"}},"
                + "teData:{variant:\"prismarine\",lootSettings:{lootRolls:1,splashPotion:0b,hasLoot:1b,"
                + "lootTableName:\"ancientwarfare:chests/gravestone_medium_value\",spawnEntity:0b},"
                + "id:\"ancientwarfarestructure:stone_coffin\",opening:0b,open:0b,direction:\"south\"}}";
        if (!placeWithTemplateData(helper, pos, AWStructureBlocks.STONE_COFFIN.get(), ruleData)) {
            return;
        }
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof TileStoneCoffin coffin)) {
            helper.fail("Stone coffin block entity was not created at " + pos);
            return;
        }
        if (!assertLootSettings(helper, "stone coffin", coffin.getLootSettings(),
                STONE_COFFIN_LOOT_TABLE, 1)) {
            return;
        }

        BlockState state = helper.getLevel().getBlockState(pos);
        coffin.open();
        for (int tick = 0; tick <= 61; tick++) {
            TileCoffin.tick(helper.getLevel(), pos, state, coffin);
        }
        int dropped = countDroppedItems(helper, pos);
        if (dropped <= 0) {
            helper.fail("Opening the stone coffin dropped no items from " + STONE_COFFIN_LOOT_TABLE);
            return;
        }
        helper.succeed();
    }

    private static boolean placeWithTemplateData(GameTestHelper helper, BlockPos pos, Block block,
                                                 String ruleData) {
        BlockState state = block.defaultBlockState();
        if (!helper.getLevel().setBlock(pos, state, 3)) {
            helper.fail("Could not place " + block + " at " + pos);
            return false;
        }
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);
        return true;
    }

    private static boolean assertLootSettings(GameTestHelper helper, String name, LootSettings settings,
                                              ResourceLocation expectedTable, int expectedRolls) {
        if (!settings.hasLoot()) {
            helper.fail("Legacy " + name + " lost its hasLoot flag");
            return false;
        }
        ResourceLocation actual = settings.getLootTableName().orElse(null);
        if (!expectedTable.equals(actual)) {
            helper.fail("Legacy " + name + " loot table was " + actual + " instead of " + expectedTable);
            return false;
        }
        if (settings.getLootRolls() != expectedRolls) {
            helper.fail("Legacy " + name + " loot rolls were " + settings.getLootRolls()
                    + " instead of " + expectedRolls);
            return false;
        }
        return true;
    }

    private static int countDroppedItems(GameTestHelper helper, BlockPos pos) {
        int count = 0;
        for (ItemEntity item : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0))) {
            count += item.getItem().getCount();
        }
        return count;
    }

    private UrnCoffinLootGameTest() {
    }
}
