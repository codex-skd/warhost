package com.skd.warhost.npc.init;

import com.skd.warhost.npc.block.BlockTownHall;
import com.skd.warhost.npc.tile.TileTownHall;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.skd.warhost.core.registry.compat.DeferredHolder;
import com.skd.warhost.core.registry.compat.DeferredRegister;

/** NPC blocks and block entities (1.12 AWNPCBlocks). */
public final class AWNPCBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "warhost");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "warhost");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "warhost");

    public static final DeferredHolder<Block, BlockTownHall> TOWN_HALL =
            BLOCKS.register("town_hall", BlockTownHall::new);
    public static final DeferredHolder<Item, com.skd.warhost.core.item.ItemBlockOwned> TOWN_HALL_ITEM =
            ITEMS.register("town_hall", () -> new com.skd.warhost.core.item.ItemBlockOwned(TOWN_HALL.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileTownHall>> TOWN_HALL_BE =
            BLOCK_ENTITIES.register("town_hall", () -> BlockEntityType.Builder.of(TileTownHall::new, TOWN_HALL.get()).build(null));

    private AWNPCBlocks() {
    }
}
