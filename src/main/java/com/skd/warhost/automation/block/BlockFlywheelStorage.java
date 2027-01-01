package com.skd.warhost.automation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class BlockFlywheelStorage extends BlockBaseAutomation implements EntityBlock {
    public static final EnumProperty<StorageSize> SIZE = EnumProperty.create("size", StorageSize.class);

    private final Supplier<? extends BlockEntityType<?>> type;

    public BlockFlywheelStorage(Supplier<? extends BlockEntityType<?>> type) {
        super();
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(SIZE, StorageSize.SMALL));
    }

    public TorqueTier getTier() {
        return TorqueTier.LIGHT;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIZE);
    }

    @Override
    public com.skd.warhost.core.block.BlockRotationHandler.RotationType getRotationType() {
        return com.skd.warhost.core.block.BlockRotationHandler.RotationType.NONE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type.get().create(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return (lvl, pos, st, be) -> {
            if (be instanceof com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage storage) {
                storage.tick();
            }
        };
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof com.skd.warhost.automation.tile.torque.multiblock.TileFlywheelStorage storage) {
            storage.blockPlaced();
        }
    }

    public enum StorageSize implements StringRepresentable {
        SMALL, MEDIUM, LARGE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
