package com.skd.warhost.automation.block;

public class BlockWarehouseStorage extends BlockBaseAutomation implements net.minecraft.world.level.block.EntityBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Size> SIZE =
            net.minecraft.world.level.block.state.properties.EnumProperty.create("size", Size.class);

    private final java.util.function.Supplier<? extends net.minecraft.world.level.block.entity.BlockEntityType<?>> type;

    public BlockWarehouseStorage(java.util.function.Supplier<? extends net.minecraft.world.level.block.entity.BlockEntityType<?>> type) {
        super();
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(SIZE, Size.SMALL));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> builder) {
        builder.add(SIZE);
    }

    @Override
    public com.skd.warhost.core.block.BlockRotationHandler.RotationType getRotationType() {
        return com.skd.warhost.core.block.BlockRotationHandler.RotationType.NONE;
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return type.get().create(pos, state);
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.block.entity.BlockEntityType<T> blockEntityType) {
        return (lvl, pos, st, be) -> {
            if (be instanceof com.skd.warhost.automation.tile.warehouse2.TileWarehouseStorage storage) {
                storage.tick();
            }
        };
    }

    public enum Size implements net.minecraft.util.StringRepresentable {
        SMALL, MEDIUM, LARGE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    @Override
    protected void onRemove(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level,
                             net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof com.skd.warhost.core.tile.IBlockBreakHandler handler) {
            handler.onBlockBroken(state);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
