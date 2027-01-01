package com.skd.warhost.structure.tile;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.interfaces.IWorker;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.tile.TileUpdatable;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import com.skd.warhost.structure.builder.StructureBuilderTicked;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

public class TileStructureBuilder extends TileUpdatable implements IWorkSite {
    private static final String BUILDER_TAG = "builder";
    private static final String BB_MIN_TAG = "bbMin";
    private static final String BB_MAX_TAG = "bbMax";
    private Owner owner = Owner.EMPTY;

    private StructureBuilderTicked builder;
    private boolean shouldRemove = false;
    private boolean isStarted = false;
    private int workDelay = 20;

    private double maxEnergyStored;
    private double maxInput;
    private double storedEnergy;
    public StructureBB clientBB;

    public TileStructureBuilder(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        maxEnergyStored = Config.ENERGY_PER_WORK_UNIT.get() * 3;
        maxInput = Config.ENERGY_PER_WORK_UNIT.get();
    }

    public TileStructureBuilder(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.STRUCTURE_BUILDER_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileStructureBuilder te) {
        if (!level.isClientSide()) {
            te.update();
        }
    }

    @Override
    public Set<WorksiteUpgrade> getUpgrades() {
        return EnumSet.noneOf(WorksiteUpgrade.class);
    }

    @Override
    public Set<WorksiteUpgrade> getValidUpgrades() {
        return EnumSet.noneOf(WorksiteUpgrade.class);
    }

    @Override
    public void addUpgrade(WorksiteUpgrade upgrade) {
        // NOOP
    }

    @Override
    public void removeUpgrade(WorksiteUpgrade upgrade) {
        // NOOP
    }

    @Override
    public float getClientOutputRotation(Direction from, float delta) {
        return 0;
    }

    @Override
    public boolean useOutputRotation(@Nullable Direction from) {
        return false;
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        if (canInputTorque(from)) {
            if (energy + getTorqueStored(null) > getMaxTorque(null)) {
                energy = getMaxTorque(null) - getTorqueStored(null);
            }
            if (energy > getMaxTorqueInput(null)) {
                energy = getMaxTorqueInput(null);
            }
            storedEnergy += energy;
            return energy;
        }
        return 0;
    }

    @Override
    public double getMaxTorque(@Nullable Direction from) {
        return maxEnergyStored;
    }

    @Override
    public double getTorqueStored(@Nullable Direction from) {
        return storedEnergy;
    }

    @Override
    public double getMaxTorqueInput(@Nullable Direction from) {
        return maxInput;
    }

    @Override
    public boolean canInputTorque(@Nullable Direction from) {
        return true;
    }

    public void update() {
        if (level == null || level.isClientSide()) {
            return;
        }
        if (shouldRemove || builder == null || builder.invalid || builder.isFinished()) {
            shouldRemove = true;
            level.removeBlock(worldPosition, false);
            return;
        }
        if (builder.getWorld() == null) {
            builder.setWorld(level);
        }
        if (storedEnergy >= Config.ENERGY_PER_WORK_UNIT.get()) {
            storedEnergy -= Config.ENERGY_PER_WORK_UNIT.get();
            processWork();
        } else {
            if (workDelay-- <= 0) {
                processWork();
                workDelay = 20;
            }
        }
    }

    private void processWork() {
        isStarted = true;
        builder.tick();
    }

    @Override
    public void setOwner(Player player) {
        this.owner = player == null ? Owner.EMPTY : new Owner(player);
    }

    @Override
    public void setOwner(Owner owner) {
        this.owner = owner == null ? Owner.EMPTY : owner;
    }

    @Override
    public boolean isOwner(Player player) {
        return owner.isOwnerOrSameTeamOrFriend(player);
    }

    @Override
    public Owner getOwner() {
        return owner;
    }

    public void setBuilder(StructureBuilderTicked builder) {
        this.builder = builder;
    }

    public StructureBuilderTicked getBuilder() {
        return builder;
    }

    public boolean isStarted() {
        return isStarted;
    }

    public void setTemplate(String templateName, Direction facing) {
        StructureTemplate template = StructureTemplateManager.get(templateName);
        if (template == null) {
            return;
        }
        BlockPos p = worldPosition.relative(facing, template.sizeZ - 1 - template.offsetZ + 1);
        this.builder = new StructureBuilderTicked(level, template, facing, p);
        setChanged();
    }

    public String getTemplateName() {
        return builder == null || builder.getTemplate() == null ? "" : builder.getTemplate().name;
    }

    public CompoundTag getProgress() {
        return builder == null ? new CompoundTag() : builder.serializeProgressData();
    }

    public void setProgress(CompoundTag progress) {
        if (builder != null && progress != null && !progress.isEmpty()) {
            builder.deserializeProgressData(progress);
        }
    }

    public void onBlockBroken(BlockState state) {
        // noop
    }

    public void onBlockClicked(Player player) {
        if (builder == null) {
            return;
        }
        if (builder.hasClearedArea()) {
            int pass = builder.getPass() + 1;
            int max = builder.getMaxPasses();
            float percent = builder.getPercentDoneWithPass() * 100.f;
            String perc = String.format("%.2f", percent) + "%";
            player.displayClientMessage(Component.translatable("guistrings.structure.builder.state", perc, pass, max), false);
        } else {
            float percent = builder.getPercentDoneClearing() * 100.f;
            String perc = String.format("%.2f", percent) + "%";
            player.displayClientMessage(Component.translatable("guistrings.structure.builder.clear_state", perc), false);
        }
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        if (builder == null) {
            return;
        }
        StructureBB bb = builder.getBoundingBox();
        tag.putLong(BB_MIN_TAG, bb.min.asLong());
        tag.putLong(BB_MAX_TAG, bb.max.asLong());
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(BB_MIN_TAG) && tag.contains(BB_MAX_TAG)) {
            clientBB = new StructureBB(BlockPos.of(tag.getLong(BB_MIN_TAG)), BlockPos.of(tag.getLong(BB_MAX_TAG)));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(BUILDER_TAG)) {
            builder = new StructureBuilderTicked();
            builder.readFromNBT(tag.getCompound(BUILDER_TAG));
        } else if (tag.contains("started") || tag.contains("storedEnergy")) {
            this.shouldRemove = true;
        }
        this.isStarted = tag.getBoolean("started");
        this.storedEnergy = tag.getDouble("storedEnergy");
        owner = Owner.deserializeFromNBT(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (builder != null) {
            CompoundTag builderTag = new CompoundTag();
            builder.writeToNBT(builderTag);
            tag.put(BUILDER_TAG, builderTag);
        }
        tag.putBoolean("started", isStarted);
        tag.putDouble("storedEnergy", storedEnergy);
        owner.serializeToNBT(tag);
    }

    // ****************************************** WORKSITE ******************************************

    @Override
    public boolean hasWork() {
        return storedEnergy < maxEnergyStored;
    }

    @Override
    public WorkType getWorkType() {
        return WorkType.CRAFTING;
    }

    @Override
    public Team getTeam() {
        return level == null ? null : level.getScoreboard().getPlayersTeam(owner.getName());
    }

    @Override
    public void addEnergyFromWorker(IWorker worker) {
        storedEnergy += Config.ENERGY_PER_WORK_UNIT.get() * worker.getWorkEffectiveness(getWorkType());
        if (storedEnergy > getMaxTorque(null)) {
            storedEnergy = getMaxTorque(null);
        }
    }

    @Override
    public void addEnergyFromPlayer(Player player) {
        storedEnergy += Config.ENERGY_PER_WORK_UNIT.get();
        if (storedEnergy > getMaxTorque(null)) {
            storedEnergy = getMaxTorque(null);
        }
    }

    @Override
    public double getMaxTorqueOutput(Direction from) {
        return 0;
    }

    @Override
    public boolean canOutputTorque(Direction towards) {
        return false;
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return 0;
    }
}
