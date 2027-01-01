package com.skd.warhost.core.tile;

import com.skd.warhost.core.Config;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.block.BlockResearchStation;
import com.skd.warhost.core.block.BlockRotationHandler.IRotatableTile;
import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.interfaces.ITorque.ITorqueTile;
import com.skd.warhost.core.interfaces.IWorkSite;
import com.skd.warhost.core.interfaces.IWorker;
import com.skd.warhost.core.upgrade.WorksiteUpgrade;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.core.util.WorldTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Team;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

public class TileResearchStation extends TileOwned implements IWorkSite, ITorqueTile, IInteractableTile, IRotatableTile, MenuProvider {
    public static final String ORIENTATION_TAG = "orientation";

    private Direction orientation = Direction.NORTH;

    public final ItemStackHandler bookInventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            if (level != null) {
                BlockState state = level.getBlockState(worldPosition);
                if (state.hasProperty(BlockResearchStation.HAS_BOOK)) {
                    level.setBlock(worldPosition, state.setValue(BlockResearchStation.HAS_BOOK, hasBook()), 3);
                }
            }
            setChanged();
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return CraftingRecipeMemory.getResearcherName(stack) != null ? super.insertItem(slot, stack, simulate) : stack;
        }
    };
    public final ItemStackHandler resourceInventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final LazyOptional<IItemHandler> resourceCapability = LazyOptional.of(() -> resourceInventory);

    private int startCheckDelay = 0;
    private final int startCheckDelayMax = 40;

    public boolean useAdjacentInventory;
    public Direction inventoryDirection = Direction.NORTH;
    public Direction inventorySide = Direction.NORTH;

    private final double maxEnergyStored = 1600;
    private final double maxInput = 100;
    private double storedEnergy;

    public TileResearchStation(BlockPos pos, BlockState state) {
        super(Registration.RESEARCH_STATION_BE.get(), pos, state);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return resourceCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        resourceCapability.invalidate();
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level != null) {
            InventoryTools.dropItemsInWorld(level, bookInventory, worldPosition);
            InventoryTools.dropItemsInWorld(level, resourceInventory, worldPosition);
        }
    }

    public boolean hasBook() {
        return !bookInventory.getStackInSlot(0).isEmpty();
    }

    public void tick() {
        if (level == null || level.isClientSide()) {
            return;
        }
        String name = getCrafterName();
        if (name == null) {
            return;
        }
        java.util.Optional<String> goal = com.skd.warhost.core.research.ResearchTracker.INSTANCE.getCurrentGoal(level, name);
        boolean started = goal.isPresent();
        if (started && storedEnergy >= Config.ENERGY_PER_RESEARCH_UNIT.get()) {
            workTick(name, goal.get(), 1);
        } else if (!started) {
            startCheckDelay--;
            if (startCheckDelay <= 0) {
                tryStartNextResearch(name);
            }
        }
    }

    private void workTick(String name, String goal, int tickCount) {
        com.skd.warhost.core.research.ResearchGoal researchGoal =
                com.skd.warhost.core.registry.ResearchRegistry.getResearch(goal);
        if (researchGoal == null) {
            return;
        }
        int progress = com.skd.warhost.core.research.ResearchTracker.INSTANCE.getProgress(level, name);
        progress += tickCount;
        if (progress >= researchGoal.getTotalResearchTime()) {
            com.skd.warhost.core.research.ResearchTracker.INSTANCE.finishResearch(level, name, goal);
            tryStartNextResearch(name);
        } else {
            com.skd.warhost.core.research.ResearchTracker.INSTANCE.setProgress(level, name, progress);
        }
        storedEnergy -= Config.ENERGY_PER_RESEARCH_UNIT.get();
        setChanged();
    }

    private void tryStartNextResearch(String name) {
        java.util.List<String> queue = com.skd.warhost.core.research.ResearchTracker.INSTANCE.getResearchQueueFor(level, name);
        if (!queue.isEmpty()) {
            String goalName = queue.get(0);
            com.skd.warhost.core.research.ResearchGoal goalInstance =
                    com.skd.warhost.core.registry.ResearchRegistry.getResearch(goalName);
            if (goalInstance != null) {
                boolean started = goalInstance.tryStart(resourceInventory);
                if (!started && useAdjacentInventory) {
                    net.minecraftforge.items.IItemHandler handler = WorldTools.getItemHandlerFromTile(level,
                            worldPosition.relative(inventoryDirection), inventorySide);
                    started = handler != null && goalInstance.tryStart(handler);
                }
                if (started) {
                    com.skd.warhost.core.research.ResearchTracker.INSTANCE.startResearch(level, name, goalName);
                }
            }
        }
        startCheckDelay = startCheckDelayMax;
    }

    @Nullable
    public String getCrafterName() {
        return CraftingRecipeMemory.getResearcherName(bookInventory.getStackInSlot(0));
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
    }

    @Override
    public void removeUpgrade(WorksiteUpgrade upgrade) {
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
    public double getMaxTorqueOutput(Direction from) {
        return 0;
    }

    @Override
    public boolean canOutputTorque(Direction towards) {
        return false;
    }

    @Override
    public double addTorque(@Nullable Direction from, double energy) {
        if (canInputTorque(from)) {
            if (energy + getTorqueStored(from) > getMaxTorque(from)) {
                energy = getMaxTorque(from) - getTorqueStored(from);
            }
            if (energy > getMaxTorqueInput(from)) {
                energy = getMaxTorqueInput(from);
            }
            storedEnergy += energy;
            setChanged();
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
    public boolean canInputTorque(Direction from) {
        return true;
    }

    @Override
    public double drainTorque(Direction from, double energy) {
        return 0;
    }

    @Override
    public boolean hasWork() {
        return storedEnergy < maxEnergyStored;
    }

    @Override
    public WorkType getWorkType() {
        return WorkType.RESEARCH;
    }

    @Override
    public Team getTeam() {
        return level == null ? null : level.getScoreboard().getPlayersTeam(getOwner().getName());
    }

    @Override
    public void addEnergyFromWorker(IWorker worker) {
        storedEnergy += Config.ENERGY_PER_WORK_UNIT.get() * worker.getWorkEffectiveness(getWorkType());
        if (storedEnergy > getMaxTorque(null)) {
            storedEnergy = getMaxTorque(null);
        }
        setChanged();
    }

    @Override
    public void addEnergyFromPlayer(Player player) {
        storedEnergy += Config.ENERGY_PER_WORK_UNIT.get();
        if (storedEnergy > getMaxTorque(null)) {
            storedEnergy = getMaxTorque(null);
        }
        setChanged();
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            serverPlayer.openMenu(this);
        }
        return true;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.warhost.research_station");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new com.skd.warhost.core.container.ContainerResearchStation(containerId, inventory, worldPosition);
    }

    @Override
    public Direction getPrimaryFacing() {
        return orientation;
    }

    @Override
    public void setPrimaryFacing(Direction face) {
        this.orientation = face;
    }

    @Override
    protected void writeUpdateNBT(CompoundTag tag) {
        super.writeUpdateNBT(tag);
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
    }

    @Override
    protected void handleUpdateNBT(CompoundTag tag) {
        super.handleUpdateNBT(tag);
        if (tag.contains(ORIENTATION_TAG)) {
            orientation = Direction.values()[tag.getInt(ORIENTATION_TAG) % Direction.values().length];
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("bookInventory", bookInventory.serializeNBT(registries));
        tag.put("resourceInventory", resourceInventory.serializeNBT(registries));
        tag.putBoolean("useAdjacentInventory", useAdjacentInventory);
        tag.putDouble("storedEnergy", storedEnergy);
        tag.putInt(ORIENTATION_TAG, orientation.ordinal());
        tag.putInt("inventoryDirection", inventoryDirection.ordinal());
        tag.putInt("inventorySide", inventorySide.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bookInventory.deserializeNBT(registries, tag.getCompound("bookInventory"));
        resourceInventory.deserializeNBT(registries, tag.getCompound("resourceInventory"));
        useAdjacentInventory = tag.getBoolean("useAdjacentInventory");
        storedEnergy = tag.getDouble("storedEnergy");
        if (tag.contains(ORIENTATION_TAG)) {
            orientation = Direction.values()[tag.getInt(ORIENTATION_TAG) % Direction.values().length];
        }
        inventoryDirection = Direction.values()[tag.getInt("inventoryDirection") % Direction.values().length];
        inventorySide = Direction.values()[tag.getInt("inventorySide") % Direction.values().length];
    }
}
