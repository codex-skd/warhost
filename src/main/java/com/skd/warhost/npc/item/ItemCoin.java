package com.skd.warhost.npc.item;

import com.skd.warhost.core.util.NBTBuilder;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 1.12 ItemCoin: eight coins place a decorative coin stack of the matching metal. */
public class ItemCoin extends ItemBaseNPC {
    private static final String METAL_TAG = "metal";

    public ItemCoin() {
        super(new Item.Properties());
    }

    public static ItemStack getCoinStack(CoinMetal metal, int stackSize) {
        ItemStack stack = new ItemStack(com.skd.warhost.npc.init.AWNPCItems.COIN.get(), stackSize);
        CompoundTag tag = new CompoundTag();
        tag.putString(METAL_TAG, metal.getName());
        NpcItemStackNbt.setCustomData(stack, tag);
        return stack;
    }

    public static List<ItemStack> getDisplayItems() {
        List<ItemStack> items = new java.util.ArrayList<>();
        for (CoinMetal metal : CoinMetal.values()) {
            items.add(getCoinStack(metal, 1));
        }
        return items;
    }

    public static boolean isSpecificCoin(ItemStack stack, CoinMetal coinMetal) {
        return stack.getItem() == com.skd.warhost.npc.init.AWNPCItems.COIN.get() && getMetal(stack) == coinMetal;
    }

    private static Block getCoinBlock(CoinMetal metal) {
        return switch (metal) {
            case ANCIENT -> com.skd.warhost.structure.init.AWStructureBlocks.COIN_STACK_ANCIENT.get();
            case GOLD -> com.skd.warhost.structure.init.AWStructureBlocks.COIN_STACK_GOLD.get();
            case SILVER -> com.skd.warhost.structure.init.AWStructureBlocks.COIN_STACK_SILVER.get();
            case COPPER -> com.skd.warhost.structure.init.AWStructureBlocks.COIN_STACK_COPPER.get();
        };
    }

    public static CoinMetal getMetal(ItemStack stack) {
        String name = NpcItemStackNbt.getCustomData(stack).getString(METAL_TAG);
        CoinMetal metal = CoinMetal.byName(name);
        return metal == null ? CoinMetal.COPPER : metal;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "." + getMetal(stack).getName();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level world = context.getLevel();
        if (stack.getCount() < 8) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        BlockState state = world.getBlockState(pos);
        if (!state.canBeReplaced()) {
            pos = pos.relative(facing);
        }
        Block coinBlock = getCoinBlock(getMetal(stack));
        if (coinBlock == null || !world.getBlockState(pos).canBeReplaced()) {
            return InteractionResult.FAIL;
        }
        world.setBlock(pos, coinBlock.defaultBlockState(), Block.UPDATE_ALL);
        stack.shrink(8);
        world.playSound(null, pos, com.skd.warhost.structure.init.AWStructureSounds.COIN_STACK_INTERACT.get(),
                SoundSource.PLAYERS, 0.5F, 1.0F);
        return InteractionResult.sidedSuccess(world.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (getMetal(stack) == CoinMetal.ANCIENT) {
            tooltip.add(Component.translatable("item.coin.ancient.tooltip",
                    ChatFormatting.DARK_AQUA.toString() + ChatFormatting.ITALIC));
        }
    }

    public enum CoinMetal {
        ANCIENT("ancient", 0x445948),
        GOLD("gold", 0xFFD700),
        SILVER("silver", 0xC0C0C0),
        COPPER("copper", 0xB87333);

        private static final Map<String, CoinMetal> VALUES = new HashMap<>();
        private final String name;
        private final int color;

        static {
            for (CoinMetal metal : values()) {
                VALUES.put(metal.getName(), metal);
            }
        }

        CoinMetal(String name, int color) {
            this.name = name;
            this.color = color;
        }

        public String getName() {
            return name;
        }

        public static CoinMetal byName(String name) {
            return VALUES.get(name);
        }

        public int getColor() {
            return color;
        }
    }
}
