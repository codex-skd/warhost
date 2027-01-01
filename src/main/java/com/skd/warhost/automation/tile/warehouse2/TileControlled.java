package com.skd.warhost.automation.tile.warehouse2;

import com.skd.warhost.core.tile.TileOwned;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class TileControlled extends TileOwned implements IControlledTile {
    private static final String CONTROLLER_TAG = "controllerPos";
    private BlockPos controllerPos;

    protected TileControlled(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Optional<IControllerTile> getController() {
        if (controllerPos != null && level != null) {
            if (level.getBlockEntity(controllerPos) instanceof IControllerTile controller) {
                return Optional.of(controller);
            }
        }
        return Optional.empty();
    }

    @Override
    public void setController(IControllerTile controller) {
        controllerPos = controller == null ? null : controller.getPosisition();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null) {
            tag.putLong(CONTROLLER_TAG, controllerPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        controllerPos = tag.contains(CONTROLLER_TAG) ? BlockPos.of(tag.getLong(CONTROLLER_TAG)) : null;
    }
}
