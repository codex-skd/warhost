package com.skd.warhost.core.init;

import com.skd.warhost.core.block.BlockResearchStation;
import com.skd.warhost.core.item.ItemBlockRotatableMetaTile;
import com.skd.warhost.core.tile.TileResearchStation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

public final class AWCoreBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "warhost");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "warhost");

    public static final DeferredHolder<Block, BlockResearchStation> RESEARCH_STATION = BLOCKS.register("research_station",
            () -> new BlockResearchStation(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredHolder<Item, ItemBlockRotatableMetaTile> RESEARCH_STATION_ITEM = ITEMS.register("research_station",
            () -> new ItemBlockRotatableMetaTile(RESEARCH_STATION.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileResearchStation>> RESEARCH_STATION_BE = BLOCK_ENTITIES.register("research_station",
            () -> BlockEntityType.Builder.of(TileResearchStation::new, RESEARCH_STATION.get()).build(null));

    private AWCoreBlocks() {
    }
}
