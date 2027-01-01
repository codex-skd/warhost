package com.skd.warhost.automation.worksite;

import com.skd.warhost.automation.block.BlockWorksiteBase;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.interfaces.ITorque.TorqueCell;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.interfaces.IWorker;
import com.skd.warhost.core.tile.TileOwned;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import com.skd.warhost.core.util.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

/** 1.12 TileWorksiteBase, adapted to a ticking BlockEntity. */
public abstract class WorksiteBase extends TileOwned implements IInteractableTile, IRotatableTile, IWorkSite {
    private static final String UPGRADES_TAG = "upgrades";
    private static final String ORIENTATION_TAG = "orientation";
    private static final String ACTIVE_TAG = "active";

    private double efficiencyBonusFactor;
    private final EnumSet<WorksiteUpgrade> upgrades = EnumSet.noneOf(WorksiteUpgrade.class);
    private Direction orientation = Direction.NORTH;
    protected final TorqueCell torqueCell;
    private int workRetryDelay = 20;
    private boolean active;
    private int timeSinceLastActiveCheck;

    protected WorksiteBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        torqueCell = new TorqueCell(32, 0, com.skd.warhost.core.Config.ENERGY_PER_WORK_UNIT.get() * 3, 1);
    }

    public final void tick() {
        if (level == null || level.isClientSide() || level.hasNeighborSignal(worldPosition)) {
            return;
        }
        if (workRetryDelay > 0) {
            workRetryDelay--;
        } else {
            boolean hasWork = hasWork() && torqueCell.getEnergy() >= getEnergyPerAction();
            if (timeSinceLastActiveCheck < 0) {
                boolean nowActive = torqueCell.getEnergy() > 0;
                if (active != nowActive) {
                    active = nowActive;
                    BlockWorksiteBase.updateActive(level, worldPosition, active);
                }
                timeSinceLastActiveCheck = 60;
            } else {
                timeSinceLastActiveCheck--;
            }
            if (hasWork && processWork()) {
                torqueCell.setEnergy(torqueCell.getEnergy() - getEnergyPerAction());
                setChanged();
            } else if (hasWork) {
                workRetryDelay = 20;
            }
        }
        updateWorksite();
    }

    protected double getEnergyPerAction() {
        return WorksiteImplementation.getEnergyPerActivation(efficiencyBonusFactor);
    }

    protected boolean processWork() {
        return false;
    }

    protected void updateWorksite() {
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (level != null && !level.isClientSide()) {
            com.skd.warhost.automation.init.AWAutomationMenus.openWorksite(player, worldPosition);
        }
        return true;
    }

    @Override
    public final Set<WorksiteUpgrade> getUpgrades() {
        return upgrades;
    }

    @Override
    public Set<WorksiteUpgrade> getValidUpgrades() {
        return EnumSet.of(WorksiteUpgrade.ENCHANTED_TOOLS_1, WorksiteUpgrade.ENCHANTED_TOOLS_2,
                WorksiteUpgrade.TOOL_QUALITY_1, WorksiteUpgrade.TOOL_QUALITY_2, WorksiteUpgrade.TOOL_QUALITY_3);
    }

    @Override
    public void onBlockBroken(BlockState state) {
        for (WorksiteUpgrade upgrade : upgrades) {
            com.skd.warhost.core.util.InventoryTools.dropItemInWorld(level,
                    com.skd.warhost.automation.item.ItemWorksiteUpgrade.getStack(upgrade), worldPosition);
        }
        efficiencyBonusFactor = 0;
        upgrades.clear();
    }

    @Override
    public void addUpgrade(WorksiteUpgrade upgrade) {
        upgrades.add(upgrade);
        updateEfficiency();
        BlockTools.notifyBlockUpdate(this);
        setChanged();
    }

    @Override
    public void removeUpgrade(WorksiteUpgrade upgrade) {
        upgrades.remove(upgrade);
        updateEfficiency();
        BlockTools.notifyBlockUpdate(this);
        setChanged();
    }

    public int getFortune() {
        if (upgrades.contains(WorksiteUpgrade.ENCHANTED_TOOLS_2)) {
            return 2;
        }
        return upgrades.contains(WorksiteUpgrade.ENCHANTED_TOOLS_1) ? 1 : 0;
    }

    public boolean isActive() {
        return active;
    }

    public void onBoundsAdjusted() {
    }

    public void onPostBoundsAdjusted() {
    }

    public boolean userAdjustableBlocks() {
        return false;
    }

    public void openAltGui(Player player) {
    }

    private void updateEfficiency() {
        efficiencyBonusFactor = WorksiteImplementation.getEfficiencyFactor(upgrades);
    }

    @Override
    public boolean hasWork() {
        return torqueCell.getEnergy() < torqueCell.getMaxEnergy();
    }

    @Override
    public void addEnergyFromWorker(IWorker worker) {
        addTorque(null, com.skd.warhost.core.Config.ENERGY_PER_WORK_UNIT.get()
                * worker.getWorkEffectiveness(getWorkType()) * com.skd.warhost.automation.config.AWAutomationStatics.hand_cranked_generator_output);
    }

    @Override
    public void addEnergyFromPlayer(Player player) {
        addTorque(null, com.skd.warhost.core.Config.ENERGY_PER_WORK_UNIT.get()
                * com.skd.warhost.automation.config.AWAutomationStatics.hand_cranked_generator_output);
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        return torqueCell.addEnergy(energy);
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        return torqueCell.getMaxEnergy();
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        return torqueCell.getEnergy();
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        return torqueCell.getMaxTickInput();
    }

    @Override
    public boolean canInputTorque(Direction from) {
        return true;
    }

    @Override
    public double getMaxTorqueOutput(Direction from) {
        return 0;
    }

    @Override
    public boolean canOutputTorque(Direction from) {
        return false;
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return 0;
    }

    @Override
    public boolean useOutputRotation(@Nullable Direction from) {
        return false;
    }

    @Override
    public float getClientOutputRotation(Direction from, float delta) {
        return 0;
    }

    @Nullable
    @Override
    public Team getTeam() {
        if (level == null) {
            return null;
        }
        return level.getScoreboard().getPlayersTeam(getOwner().getName());
    }

    @Override
    public Direction getPrimaryFacing() {
        return orientation;
    }

    @Override
    public void setPrimaryFacing(Direction face) {
        orientation = face;
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(BlockWorksiteBase.FACING)) {
                level.setBlock(worldPosition, state.setValue(BlockWorksiteBase.FACING, face), 3);
            }
        }
        BlockTools.notifyBlockUpdate(this);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("storedEnergy", torqueCell.getEnergy());
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
        tag.putBoolean(ACTIVE_TAG, active);
        int[] ug = new int[upgrades.size()];
        int i = 0;
        for (WorksiteUpgrade upgrade : upgrades) {
            ug[i++] = upgrade.ordinal();
        }
        tag.putIntArray(UPGRADES_TAG, ug);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        torqueCell.setEnergy(tag.getDouble("storedEnergy"));
        orientation = Direction.values()[Math.floorMod(tag.getInt(ORIENTATION_TAG), Direction.values().length)];
        active = tag.getBoolean(ACTIVE_TAG);
        upgrades.clear();
        for (int id : tag.getIntArray(UPGRADES_TAG)) {
            if (id >= 0 && id < WorksiteUpgrade.values().length) {
                upgrades.add(WorksiteUpgrade.values()[id]);
            }
        }
        updateEfficiency();
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
        tag.putBoolean(ACTIVE_TAG, active);
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(ORIENTATION_TAG)) {
            orientation = Direction.values()[Math.floorMod(tag.getInt(ORIENTATION_TAG), Direction.values().length)];
        }
        active = tag.getBoolean(ACTIVE_TAG);
    }
}
