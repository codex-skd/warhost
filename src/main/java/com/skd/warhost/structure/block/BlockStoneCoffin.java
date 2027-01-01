package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileCoffin;
import com.skd.warhost.structure.tile.TileStoneCoffin;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlockStoneCoffin extends BlockCoffin<TileStoneCoffin> {
    public static final EnumProperty<Variant> VARIANT = EnumProperty.create("variant", Variant.class);

    public BlockStoneCoffin(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(INVISIBLE, false).setValue(VARIANT, Variant.STONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @Override
    protected BlockState withAdditionalProperties(BlockState state) {
        return state.setValue(VARIANT, Variant.STONE);
    }

    @Override
    protected void setPlacementProperties(Level world, BlockPos pos, LivingEntity placer, ItemStack stack, TileStoneCoffin te) {
        te.setVariant(ItemData.tag(stack).contains("variant")
                ? Variant.fromName(ItemData.tag(stack).getString("variant")) : Variant.STONE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileStoneCoffin(Registration.STONE_COFFIN_BE.get(), pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.getValue(INVISIBLE)) {
            return List.of();
        }
        net.minecraft.world.level.block.entity.BlockEntity be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        String variant = be instanceof TileCoffin coffin ? coffin.getVariant().getName() : state.getValue(VARIANT).getName();
        ItemStack stack = new ItemStack(Registration.STONE_COFFIN_ITEM.get());
        ItemData.putString(stack, "variant", variant);
        return List.of(stack);
    }

    public enum Variant implements IVariant {
        STONE("stone"), SANDSTONE("sandstone"), PRISMARINE("prismarine"), DEMONIC("demonic");

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static Variant getDefault() {
            return STONE;
        }

        private static final Map<String, Variant> NAME_TO_VARIANT = new HashMap<>();

        static {
            for (Variant variant : values()) {
                NAME_TO_VARIANT.put(variant.name, variant);
            }
        }

        public static Variant fromName(String name) {
            return NAME_TO_VARIANT.getOrDefault(name, STONE);
        }
    }
}
