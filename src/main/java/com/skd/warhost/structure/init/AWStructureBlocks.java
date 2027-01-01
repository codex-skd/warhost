package com.skd.warhost.structure.init;

import com.skd.warhost.structure.block.*;
import com.skd.warhost.structure.block.altar.*;
import com.skd.warhost.structure.item.*;
import com.skd.warhost.structure.tile.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

/** Structure blocks and their block items / block entity types (1.12 AWStructureBlocks). */
public final class AWStructureBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "warhost");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "warhost");

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(2.0f);
    }

    private static BlockBehaviour.Properties woodProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties stoneProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f).sound(SoundType.STONE);
    }

    public static final DeferredHolder<Block, BlockAdvancedSpawner> ADVANCED_SPAWNER = BLOCKS.register("advanced_spawner", () -> new BlockAdvancedSpawner(props().strength(2.0f).noOcclusion()));
    public static final DeferredHolder<Block, BlockGateProxy> GATE_PROXY = BLOCKS.register("gate_proxy", () -> new BlockGateProxy(props().strength(-1.0f, 3600000.0f).noOcclusion()));
    public static final DeferredHolder<Block, BlockDraftingStation> DRAFTING_STATION = BLOCKS.register("drafting_station", () -> new BlockDraftingStation(props().noOcclusion()));
    public static final DeferredHolder<Block, BlockStructureBuilder> STRUCTURE_BUILDER_TICKED = BLOCKS.register("structure_builder_ticked", () -> new BlockStructureBuilder(props()));
    public static final DeferredHolder<Block, BlockSoundBlock> SOUND_BLOCK = BLOCKS.register("sound_block", () -> new BlockSoundBlock(props()));
    public static final DeferredHolder<Block, BlockStructureScanner> STRUCTURE_SCANNER_BLOCK = BLOCKS.register("structure_scanner_block", () -> new BlockStructureScanner(woodProps()));
    public static final DeferredHolder<Block, BlockAdvancedLootChest> ADVANCED_LOOT_CHEST = BLOCKS.register("advanced_loot_chest", () -> new BlockAdvancedLootChest(woodProps().strength(2.5f).noOcclusion()));
    public static final DeferredHolder<Block, BlockFirePit> FIRE_PIT = BLOCKS.register("fire_pit", () -> new BlockFirePit(stoneProps().randomTicks().noOcclusion().noCollission().lightLevel(state -> state.getValue(BlockFirePit.LIT) ? 15 : 0)));
    public static final DeferredHolder<Block, BlockTotemPart> TOTEM_PART = BLOCKS.register("totem_part", () -> new BlockTotemPart(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockAltarShortCloth> ALTAR_SHORT_CLOTH = BLOCKS.register("altar_short_cloth", () -> new BlockAltarShortCloth(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockAltarLongCloth> ALTAR_LONG_CLOTH = BLOCKS.register("altar_long_cloth", () -> new BlockAltarLongCloth(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockAltarCandle> ALTAR_CANDLE = BLOCKS.register("altar_candle", () -> new BlockAltarCandle(stoneProps().noOcclusion().randomTicks().lightLevel(state -> 12)));
    public static final DeferredHolder<Block, BlockAltarLectern> ALTAR_LECTERN = BLOCKS.register("altar_lectern", () -> new BlockAltarLectern(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockAltarSun> ALTAR_SUN = BLOCKS.register("altar_sun", () -> new BlockAltarSun(woodProps().noOcclusion().lightLevel(state -> 12)));
    public static final DeferredHolder<Block, BlockProtectionFlag> PROTECTION_FLAG = BLOCKS.register("protection_flag", () -> new BlockProtectionFlag(woodProps().strength(2.0f, 6000000.0f).noOcclusion().noCollission().lightLevel(state -> 13)));
    public static final DeferredHolder<Block, BlockDecorativeFlag> DECORATIVE_FLAG = BLOCKS.register("decorative_flag", () -> new BlockDecorativeFlag(woodProps().strength(2.0f, 5.0f).noOcclusion().noCollission()));
    public static final DeferredHolder<Block, BlockGoldenIdol> GOLDEN_IDOL = BLOCKS.register("golden_idol", () -> new BlockGoldenIdol(props().noOcclusion()));
    public static final DeferredHolder<Block, BlockTotemCube> ORC_TOTEM_1 = BLOCKS.register("orc_totem_1", () -> new BlockTotemCube(stoneProps(), false));
    public static final DeferredHolder<Block, BlockTotemCube> ORC_TOTEM_2 = BLOCKS.register("orc_totem_2", () -> new BlockTotemCube(stoneProps(), false));
    public static final DeferredHolder<Block, BlockTotemCube> ORC_TOTEM_2_LIT = BLOCKS.register("orc_totem_2_lit", () -> new BlockTotemCube(stoneProps().lightLevel(state -> 14), true));
    public static final DeferredHolder<Block, BlockTotemCube> GOBLIN_TOTEM_1 = BLOCKS.register("goblin_totem_1", () -> new BlockTotemCube(stoneProps(), false));
    public static final DeferredHolder<Block, BlockTotemCube> GOBLIN_TOTEM_2 = BLOCKS.register("goblin_totem_2", () -> new BlockTotemCube(stoneProps(), false));
    public static final DeferredHolder<Block, BlockTotemCube> GOBLIN_TOTEM_2_LIT = BLOCKS.register("goblin_totem_2_lit", () -> new BlockTotemCube(stoneProps().lightLevel(state -> 14), true));
    public static final DeferredHolder<Block, BlockLootBasket> LOOT_BASKET = BLOCKS.register("loot_basket", () -> new BlockLootBasket(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockBrazierEmber> BRAZIER_EMBER = BLOCKS.register("brazier_ember", () -> new BlockBrazierEmber(stoneProps().noOcclusion().lightLevel(state -> state.getValue(BlockBrazierEmber.LIT) ? 6 : 0)));
    public static final DeferredHolder<Block, BlockBrazierFlame> BRAZIER_FLAME = BLOCKS.register("brazier_flame", () -> new BlockBrazierFlame(stoneProps().noOcclusion().lightLevel(state -> state.getValue(BlockBrazierFlame.LIT) ? 15 : 0)));
    public static final DeferredHolder<Block, BlockWoodenCoffin> WOODEN_COFFIN = BLOCKS.register("wooden_coffin", () -> new BlockWoodenCoffin(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockStoneCoffin> STONE_COFFIN = BLOCKS.register("stone_coffin", () -> new BlockStoneCoffin(stoneProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockStool> STOOL = BLOCKS.register("stool", () -> new BlockStool(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockUrn> URN = BLOCKS.register("urn", () -> new BlockUrn(stoneProps().strength(0.4f).noOcclusion()));
    public static final DeferredHolder<Block, BlockTable> TABLE = BLOCKS.register("table", () -> new BlockTable(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockTribalStool> TRIBAL_STOOL = BLOCKS.register("tribal_stool", () -> new BlockTribalStool(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockWoodenThrone> WOODEN_THRONE = BLOCKS.register("wooden_throne", () -> new BlockWoodenThrone(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockGoldenThrone> GOLDEN_THRONE = BLOCKS.register("golden_throne", () -> new BlockGoldenThrone(stoneProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockWoodenPost> WOODEN_POST = BLOCKS.register("wooden_post", () -> new BlockWoodenPost(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockIronCage> IRON_CAGE = BLOCKS.register("iron_cage", () -> new BlockIronCage(stoneProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockGibbet> GIBBET = BLOCKS.register("gibbet", () -> new BlockGibbet(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockStretchingRack> STRETCHING_RACK = BLOCKS.register("stretching_rack", () -> new BlockStretchingRack(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockStake> STAKE = BLOCKS.register("stake", () -> new BlockStake(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockBench> BENCH = BLOCKS.register("bench", () -> new BlockBench(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockTribalChair> TRIBAL_CHAIR = BLOCKS.register("tribal_chair", () -> new BlockTribalChair(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockScissorSeat> SCISSOR_SEAT = BLOCKS.register("scissor_seat", () -> new BlockScissorSeat(woodProps().noOcclusion()));
    public static final DeferredHolder<Block, BlockStatue> STATUE = BLOCKS.register("statue", () -> new BlockStatue(stoneProps().noOcclusion().noCollission()));
    public static final DeferredHolder<Block, BlockCoinStack> COIN_STACK_COPPER = BLOCKS.register("coin_stack_copper", () -> new BlockCoinStack(stoneProps().strength(0.3f, 0.4f).noOcclusion(), () -> AWStructureBlocks.COIN_STACK_COPPER_ITEM.get()));
    public static final DeferredHolder<Block, BlockCoinStack> COIN_STACK_SILVER = BLOCKS.register("coin_stack_silver", () -> new BlockCoinStack(stoneProps().strength(0.3f, 0.4f).noOcclusion(), () -> AWStructureBlocks.COIN_STACK_SILVER_ITEM.get()));
    public static final DeferredHolder<Block, BlockCoinStack> COIN_STACK_GOLD = BLOCKS.register("coin_stack_gold", () -> new BlockCoinStack(stoneProps().strength(0.3f, 0.4f).noOcclusion(), () -> AWStructureBlocks.COIN_STACK_GOLD_ITEM.get()));
    public static final DeferredHolder<Block, BlockCoinStack> COIN_STACK_ANCIENT = BLOCKS.register("coin_stack_ancient", () -> new BlockCoinStack(stoneProps().strength(0.3f, 0.4f).noOcclusion(), () -> AWStructureBlocks.COIN_STACK_ANCIENT_ITEM.get()));
    public static final DeferredHolder<Block, BlockGravestone> GRAVESTONE = BLOCKS.register("gravestone", () -> new BlockGravestone(stoneProps().strength(4.0f).noOcclusion()));

    // Block items
    public static final DeferredHolder<Item, ItemBlockAdvancedSpawner> ADVANCED_SPAWNER_ITEM = ITEMS.register("advanced_spawner", () -> new ItemBlockAdvancedSpawner(ADVANCED_SPAWNER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> DRAFTING_STATION_ITEM = ITEMS.register("drafting_station", () -> new BlockItem(DRAFTING_STATION.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockStructureBuilder> STRUCTURE_BUILDER_TICKED_ITEM = ITEMS.register("structure_builder_ticked", () -> new ItemBlockStructureBuilder(STRUCTURE_BUILDER_TICKED.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> SOUND_BLOCK_ITEM = ITEMS.register("sound_block", () -> new BlockItem(SOUND_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> STRUCTURE_SCANNER_BLOCK_ITEM = ITEMS.register("structure_scanner_block", () -> new BlockItem(STRUCTURE_SCANNER_BLOCK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ADVANCED_LOOT_CHEST_ITEM = ITEMS.register("advanced_loot_chest", () -> new BlockItem(ADVANCED_LOOT_CHEST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockFirePit> FIRE_PIT_ITEM = ITEMS.register("fire_pit", () -> new ItemBlockFirePit(FIRE_PIT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockTotemPart> TOTEM_PART_ITEM = ITEMS.register("totem_part", () -> new ItemBlockTotemPart(TOTEM_PART.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockColored> ALTAR_SHORT_CLOTH_ITEM = ITEMS.register("altar_short_cloth", () -> new ItemBlockColored(ALTAR_SHORT_CLOTH.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockColored> ALTAR_LONG_CLOTH_ITEM = ITEMS.register("altar_long_cloth", () -> new ItemBlockColored(ALTAR_LONG_CLOTH.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockColored> ALTAR_CANDLE_ITEM = ITEMS.register("altar_candle", () -> new ItemBlockColored(ALTAR_CANDLE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ALTAR_LECTERN_ITEM = ITEMS.register("altar_lectern", () -> new BlockItem(ALTAR_LECTERN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ALTAR_SUN_ITEM = ITEMS.register("altar_sun", () -> new BlockItem(ALTAR_SUN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockFlag> PROTECTION_FLAG_ITEM = ITEMS.register("protection_flag", () -> new ItemBlockFlag(PROTECTION_FLAG.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockFlag> DECORATIVE_FLAG_ITEM = ITEMS.register("decorative_flag", () -> new ItemBlockFlag(DECORATIVE_FLAG.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> GOLDEN_IDOL_ITEM = ITEMS.register("golden_idol", () -> new BlockItem(GOLDEN_IDOL.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ORC_TOTEM_1_ITEM = ITEMS.register("orc_totem_1", () -> new BlockItem(ORC_TOTEM_1.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ORC_TOTEM_2_ITEM = ITEMS.register("orc_totem_2", () -> new BlockItem(ORC_TOTEM_2.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> ORC_TOTEM_2_LIT_ITEM = ITEMS.register("orc_totem_2_lit", () -> new BlockItem(ORC_TOTEM_2_LIT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> GOBLIN_TOTEM_1_ITEM = ITEMS.register("goblin_totem_1", () -> new BlockItem(GOBLIN_TOTEM_1.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> GOBLIN_TOTEM_2_ITEM = ITEMS.register("goblin_totem_2", () -> new BlockItem(GOBLIN_TOTEM_2.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> GOBLIN_TOTEM_2_LIT_ITEM = ITEMS.register("goblin_totem_2_lit", () -> new BlockItem(GOBLIN_TOTEM_2_LIT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> LOOT_BASKET_ITEM = ITEMS.register("loot_basket", () -> new BlockItem(LOOT_BASKET.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockBrazierEmber> BRAZIER_EMBER_ITEM = ITEMS.register("brazier_ember", () -> new ItemBlockBrazierEmber(BRAZIER_EMBER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockBrazierFlame> BRAZIER_FLAME_ITEM = ITEMS.register("brazier_flame", () -> new ItemBlockBrazierFlame(BRAZIER_FLAME.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockWoodenCoffin> WOODEN_COFFIN_ITEM = ITEMS.register("wooden_coffin", () -> new ItemBlockWoodenCoffin(WOODEN_COFFIN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockStoneCoffin> STONE_COFFIN_ITEM = ITEMS.register("stone_coffin", () -> new ItemBlockStoneCoffin(STONE_COFFIN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, WoodItemBlock> STOOL_ITEM = ITEMS.register("stool", () -> new WoodItemBlock(STOOL.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> URN_ITEM = ITEMS.register("urn", () -> new BlockItem(URN.get(), new Item.Properties()));
    public static final DeferredHolder<Item, WoodItemBlock> TABLE_ITEM = ITEMS.register("table", () -> new WoodItemBlock(TABLE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> TRIBAL_STOOL_ITEM = ITEMS.register("tribal_stool", () -> new BlockItem(TRIBAL_STOOL.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> WOODEN_THRONE_ITEM = ITEMS.register("wooden_throne", () -> new BlockItem(WOODEN_THRONE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> GOLDEN_THRONE_ITEM = ITEMS.register("golden_throne", () -> new BlockItem(GOLDEN_THRONE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockPosts> WOODEN_POST_ITEM = ITEMS.register("wooden_post", () -> new ItemBlockPosts(WOODEN_POST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockPosts> IRON_CAGE_ITEM = ITEMS.register("iron_cage", () -> new ItemBlockPosts(IRON_CAGE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockPosts> GIBBET_ITEM = ITEMS.register("gibbet", () -> new ItemBlockPosts(GIBBET.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockStretchingRack> STRETCHING_RACK_ITEM = ITEMS.register("stretching_rack", () -> new ItemBlockStretchingRack(STRETCHING_RACK.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemMultiBlock> STAKE_ITEM = ITEMS.register("stake", () -> new ItemMultiBlock(STAKE.get(), new Item.Properties(), new net.minecraft.core.Vec3i(0, 0, 0), new net.minecraft.core.Vec3i(0, 2, 0)));
    public static final DeferredHolder<Item, WoodItemBlock> BENCH_ITEM = ITEMS.register("bench", () -> new WoodItemBlock(BENCH.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemMultiBlock> TRIBAL_CHAIR_ITEM = ITEMS.register("tribal_chair", () -> new ItemMultiBlock(TRIBAL_CHAIR.get(), new Item.Properties(), new net.minecraft.core.Vec3i(0, 0, 0), new net.minecraft.core.Vec3i(0, 1, 0)));
    public static final DeferredHolder<Item, ItemMultiBlock> SCISSOR_SEAT_ITEM = ITEMS.register("scissor_seat", () -> new ItemMultiBlock(SCISSOR_SEAT.get(), new Item.Properties(), new net.minecraft.core.Vec3i(0, 0, 0), new net.minecraft.core.Vec3i(0, 1, 0)));
    public static final DeferredHolder<Item, BlockItem> STATUE_ITEM = ITEMS.register("statue", () -> new BlockItem(STATUE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> COIN_STACK_COPPER_ITEM = ITEMS.register("coin_stack_copper", () -> new BlockItem(COIN_STACK_COPPER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> COIN_STACK_SILVER_ITEM = ITEMS.register("coin_stack_silver", () -> new BlockItem(COIN_STACK_SILVER.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> COIN_STACK_GOLD_ITEM = ITEMS.register("coin_stack_gold", () -> new BlockItem(COIN_STACK_GOLD.get(), new Item.Properties()));
    public static final DeferredHolder<Item, BlockItem> COIN_STACK_ANCIENT_ITEM = ITEMS.register("coin_stack_ancient", () -> new BlockItem(COIN_STACK_ANCIENT.get(), new Item.Properties()));
    public static final DeferredHolder<Item, ItemBlockGravestone> GRAVESTONE_ITEM = ITEMS.register("gravestone", () -> new ItemBlockGravestone(GRAVESTONE.get(), new Item.Properties()));

    // Block entity types
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileAdvancedSpawner>> ADVANCED_SPAWNER_BE = BLOCK_ENTITIES.register("advanced_spawner", () -> BlockEntityType.Builder.of(TileAdvancedSpawner::new, ADVANCED_SPAWNER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TEGateProxy>> GATE_PROXY_BE = BLOCK_ENTITIES.register("gate_proxy", () -> BlockEntityType.Builder.of(TEGateProxy::new, GATE_PROXY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileDraftingStation>> DRAFTING_STATION_BE = BLOCK_ENTITIES.register("drafting_station", () -> BlockEntityType.Builder.of(TileDraftingStation::new, DRAFTING_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStructureBuilder>> STRUCTURE_BUILDER_BE = BLOCK_ENTITIES.register("structure_builder", () -> BlockEntityType.Builder.of(TileStructureBuilder::new, STRUCTURE_BUILDER_TICKED.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileSoundBlock>> SOUND_BLOCK_BE = BLOCK_ENTITIES.register("sound_block", () -> BlockEntityType.Builder.of(TileSoundBlock::new, SOUND_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStructureScanner>> STRUCTURE_SCANNER_BE = BLOCK_ENTITIES.register("structure_scanner", () -> BlockEntityType.Builder.of(TileStructureScanner::new, STRUCTURE_SCANNER_BLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileAdvancedLootChest>> ADVANCED_LOOT_CHEST_BE = BLOCK_ENTITIES.register("advanced_loot_chest", () -> BlockEntityType.Builder.of(TileAdvancedLootChest::new, ADVANCED_LOOT_CHEST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTotemPart>> TOTEM_PART_BE = BLOCK_ENTITIES.register("totem_part", () -> BlockEntityType.Builder.of(TileTotemPart::new, TOTEM_PART.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileColored>> COLORED_BE = BLOCK_ENTITIES.register("colored", () -> BlockEntityType.Builder.of(TileColored::new, ALTAR_SHORT_CLOTH.get(), ALTAR_LONG_CLOTH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileAltarCandle>> ALTAR_CANDLE_BE = BLOCK_ENTITIES.register("altar_candle", () -> BlockEntityType.Builder.of(TileAltarCandle::new, ALTAR_CANDLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileProtectionFlag>> PROTECTION_FLAG_BE = BLOCK_ENTITIES.register("protection_flag", () -> BlockEntityType.Builder.of(TileProtectionFlag::new, PROTECTION_FLAG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileDecorativeFlag>> DECORATIVE_FLAG_BE = BLOCK_ENTITIES.register("decorative_flag", () -> BlockEntityType.Builder.of(TileDecorativeFlag::new, DECORATIVE_FLAG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileLootBasket>> LOOT_BASKET_BE = BLOCK_ENTITIES.register("loot_basket", () -> BlockEntityType.Builder.of(TileLootBasket::new, LOOT_BASKET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileWoodenCoffin>> WOODEN_COFFIN_BE = BLOCK_ENTITIES.register("wooden_coffin", () -> BlockEntityType.Builder.of(TileWoodenCoffin::new, WOODEN_COFFIN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStoneCoffin>> STONE_COFFIN_BE = BLOCK_ENTITIES.register("stone_coffin", () -> BlockEntityType.Builder.of(TileStoneCoffin::new, STONE_COFFIN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileUrn>> URN_BE = BLOCK_ENTITIES.register("urn", () -> BlockEntityType.Builder.of(TileUrn::new, URN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStake>> STAKE_BE = BLOCK_ENTITIES.register("stake", () -> BlockEntityType.Builder.of(TileStake::new, STAKE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileStatue>> STATUE_BE = BLOCK_ENTITIES.register("statue", () -> BlockEntityType.Builder.of(TileStatue::new, STATUE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileGravestone>> GRAVESTONE_BE = BLOCK_ENTITIES.register("gravestone", () -> BlockEntityType.Builder.of(TileGravestone::new, GRAVESTONE.get()).build(null));

    private AWStructureBlocks() {
    }
}
