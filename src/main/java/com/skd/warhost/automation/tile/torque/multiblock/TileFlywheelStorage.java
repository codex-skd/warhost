package com.skd.warhost.automation.tile.torque.multiblock;

import com.skd.warhost.automation.config.AWAutomationStatics;
import com.skd.warhost.automation.tile.torque.TileTorqueBase;
import com.skd.warhost.core.tile.TileUpdatable;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.12 TileFlywheelStorage, multiblock formation reduced to connected same-tier storage counting. */
public class TileFlywheelStorage extends TileUpdatable {
    private static final String CONTROLLER_POS_TAG = "controllerPos";
    private static final String IS_CONTROL_TAG = "isControl";
    private static final String SET_WIDTH_TAG = "setWidth";
    private static final String SET_HEIGHT_TAG = "setHeight";
    private static final String CLIENT_ENERGY_TAG = "clientEnergy";
    private static final int SIZE_CHECK_TICKS = 20;

    public BlockPos controllerPos;
    public boolean isControl = true;
    public int setWidth = 1;
    public int setHeight = 1;
    public double storedEnergy;
    public double maxEnergyStored = AWAutomationStatics.low_storage_energy_max;
    public double torqueLoss;
    public double rotation;
    public double lastRotationDiff;
    private int clientEnergy;
    private int clientDestEnergy;
    private int networkUpdateTicks;
    private int syncedSetWidth = 1;
    private int sizeCheckTicks;

    public TileFlywheelStorage(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileFlywheelStorage(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.FLYWHEEL_STORAGE_BE.get(), pos, state);
    }

    public void blockPlaced() {
        validateSetup();
    }

    public void blockBroken() {
    }

    private int tier() {
        if (getBlockState().getBlock() instanceof com.skd.warhost.automation.block.BlockFlywheelStorage storage) {
            return storage.getTier().getMeta();
        }
        return 0;
    }

    private void validateSetup() {
        if (level == null || level.isClientSide()) {
            return;
        }
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            if (!level.hasChunkAt(worldPosition.relative(direction))) {
                return;
            }
        }
        int size = countConnected(new BlockPos.MutableBlockPos(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()), 27);
        double perBlock = switch (tier()) {
            case 1 -> AWAutomationStatics.med_storage_energy_max;
            case 2 -> AWAutomationStatics.high_storage_energy_max;
            default -> AWAutomationStatics.low_storage_energy_max;
        };
        double newMaxEnergy = perBlock * size;
        if (setWidth != size || setHeight != 1 || !isControl || !worldPosition.equals(controllerPos) || maxEnergyStored != newMaxEnergy) {
            setWidth = size;
            setHeight = 1;
            isControl = true;
            controllerPos = worldPosition;
            maxEnergyStored = newMaxEnergy;
            setChanged();
        }
        if (storedEnergy > maxEnergyStored) {
            storedEnergy = maxEnergyStored;
            setChanged();
        }
    }

    private int countConnected(BlockPos.MutableBlockPos current, int limit) {
        int count = 1;
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            if (count >= limit) {
                break;
            }
            BlockPos next = current.relative(direction);
            if (level.getBlockEntity(next) instanceof TileFlywheelStorage other
                    && other != this && other.getBlockState().getBlock() == getBlockState().getBlock()) {
                count++;
            }
        }
        return count;
    }

    public void tick() {
        if (level == null) {
            return;
        }
        if (level.isClientSide()) {
            if (!Mth.equal((float) clientEnergy, clientDestEnergy)) {
                if (networkUpdateTicks > 0) {
                    clientEnergy += (clientDestEnergy - clientEnergy) / networkUpdateTicks;
                    networkUpdateTicks--;
                } else {
                    clientEnergy = clientDestEnergy;
                }
            }
            double rpm = clientEnergy * 0.01d * 100.d;
            lastRotationDiff = -(rpm * AWAutomationStatics.rpmToRpt) * com.skd.warhost.core.util.Trig.TORADIANS;
            rotation = (rotation + lastRotationDiff) % (com.skd.warhost.core.util.Trig.PI * 2);
            return;
        }
        if (--sizeCheckTicks <= 0) {
            sizeCheckTicks = SIZE_CHECK_TICKS;
            validateSetup();
        }
        if (!isControl) {
            return;
        }
        double efficiency = switch (tier()) {
            case 1 -> AWAutomationStatics.med_efficiency_factor;
            case 2 -> AWAutomationStatics.high_efficiency_factor;
            default -> AWAutomationStatics.low_efficiency_factor;
        };
        torqueLoss = storedEnergy * (1.d - efficiency) * 0.1d;
        storedEnergy -= torqueLoss;
        if (storedEnergy < 0) {
            storedEnergy = 0;
        }
        if (--networkUpdateTicks <= 0) {
            networkUpdateTicks = AWAutomationStatics.energyMinNetworkUpdateFrequency;
            int percent = maxEnergyStored > 0 ? (int) (storedEnergy / maxEnergyStored * 100.d) : 0;
            boolean changed = false;
            if (percent != clientDestEnergy) {
                clientDestEnergy = percent;
                clientEnergy = percent;
                changed = true;
            }
            if (setWidth != syncedSetWidth) {
                syncedSetWidth = setWidth;
                changed = true;
            }
            if (changed) {
                setChanged();
                BlockTools.notifyBlockUpdate(this);
            }
        }
        double rpm = clientDestEnergy * 0.01d * 100.d;
        lastRotationDiff = -(rpm * AWAutomationStatics.rpmToRpt) * com.skd.warhost.core.util.Trig.TORADIANS;
        rotation = (rotation + lastRotationDiff) % (com.skd.warhost.core.util.Trig.PI * 2);
    }

    public float getRotation(float partialTick) {
        return (float) (rotation - lastRotationDiff * (1 - partialTick));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null) {
            tag.putLong(CONTROLLER_POS_TAG, controllerPos.asLong());
        }
        tag.putBoolean(IS_CONTROL_TAG, isControl);
        tag.putDouble("maxEnergy", maxEnergyStored);
        tag.putDouble("storedEnergy", storedEnergy);
        tag.putInt(SET_WIDTH_TAG, setWidth);
        tag.putInt(SET_HEIGHT_TAG, setHeight);
        tag.putInt(CLIENT_ENERGY_TAG, clientEnergy);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(CONTROLLER_POS_TAG)) {
            controllerPos = BlockPos.of(tag.getLong(CONTROLLER_POS_TAG));
        }
        if (tag.contains(IS_CONTROL_TAG)) {
            isControl = tag.getBoolean(IS_CONTROL_TAG);
        }
        if (tag.contains("maxEnergy")) {
            maxEnergyStored = tag.getDouble("maxEnergy");
        }
        if (tag.contains("storedEnergy")) {
            storedEnergy = tag.getDouble("storedEnergy");
        }
        if (tag.contains(SET_WIDTH_TAG)) {
            setWidth = Math.max(1, tag.getInt(SET_WIDTH_TAG));
        }
        if (tag.contains(SET_HEIGHT_TAG)) {
            setHeight = Math.max(1, tag.getInt(SET_HEIGHT_TAG));
        }
        if (tag.contains(CLIENT_ENERGY_TAG)) {
            clientEnergy = tag.getInt(CLIENT_ENERGY_TAG);
            clientDestEnergy = Mth.clamp(clientEnergy, 0, 100);
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putInt(CLIENT_ENERGY_TAG, clientDestEnergy);
        tag.putInt(SET_WIDTH_TAG, setWidth);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(CLIENT_ENERGY_TAG)) {
            clientDestEnergy = Mth.clamp(tag.getInt(CLIENT_ENERGY_TAG), 0, 100);
        }
        if (tag.contains(SET_WIDTH_TAG)) {
            setWidth = Math.max(1, tag.getInt(SET_WIDTH_TAG));
        }
    }
}
