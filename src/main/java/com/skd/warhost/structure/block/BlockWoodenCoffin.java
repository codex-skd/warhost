package com.skd.warhost.structure.block;

import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.tile.TileCoffin;
import com.skd.warhost.structure.tile.TileWoodenCoffin;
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

public class BlockWoodenCoffin extends BlockCoffin<TileWoodenCoffin> {
    public static final EnumProperty<Variant> VARIANT = EnumProperty.create("variant", Variant.class);

    public BlockWoodenCoffin(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(INVISIBLE, false).setValue(VARIANT, Variant.OAK));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @Override
    protected BlockState withAdditionalProperties(BlockState state) {
        return state.setValue(VARIANT, Variant.OAK);
    }

    @Override
    protected void setPlacementProperties(Level world, BlockPos pos, LivingEntity placer, ItemStack stack, TileWoodenCoffin te) {
        boolean upright = !canPlaceHorizontal(world, pos, placer.getDirection(), placer);
        te.setUpright(upright);
        te.setVariant(ItemData.tag(stack).contains("variant")
                ? Variant.fromName(ItemData.tag(stack).getString("variant")) : Variant.OAK);
    }

    public static boolean canPlaceHorizontal(Level world, BlockPos pos, net.minecraft.core.Direction sidePlacedOn, LivingEntity placer) {
        net.minecraft.core.Direction facing = placer.getDirection();
        for (int offset = 1; offset < 3; offset++) {
            if (!com.skd.warhost.structure.util.MultiBlockHelper.mayPlaceAt(world, pos.relative(facing, offset), sidePlacedOn, false)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileWoodenCoffin(Registration.WOODEN_COFFIN_BE.get(), pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.getValue(INVISIBLE)) {
            return List.of();
        }
        net.minecraft.world.level.block.entity.BlockEntity be = params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        String variant = be instanceof TileCoffin coffin ? coffin.getVariant().getName() : state.getValue(VARIANT).getName();
        ItemStack stack = new ItemStack(Registration.WOODEN_COFFIN_ITEM.get());
        ItemData.putString(stack, "variant", variant);
        return List.of(stack);
    }

    public enum Variant implements IVariant {
        OAK("oak"), BIRCH("birch"), SPRUCE("spruce"), JUNGLE("jungle"), DARK_OAK("dark_oak"), ACACIA("acacia");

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
            return OAK;
        }

        private static final Map<String, Variant> NAME_TO_VARIANT = new HashMap<>();

        static {
            for (Variant variant : values()) {
                NAME_TO_VARIANT.put(variant.name, variant);
            }
        }

        public static Variant fromName(String name) {
            return NAME_TO_VARIANT.getOrDefault(name, OAK);
        }
    }
}
