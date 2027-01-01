package com.skd.warhost.npc.tile;

import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.tile.IBlockBreakHandler;
import com.skd.warhost.core.tile.TileOwned;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.container.ContainerTownHall;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.item.ItemNpcSpawner;
import com.skd.warhost.npc.util.NpcItemStackNbt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** 1.12 TileTownHall: town broadcast, death notices and the town-hall inventory. */
public class TileTownHall extends TileOwned implements IInteractableTile, IBlockBreakHandler {
    public boolean alarmActive = false;

    public String name = "Unnamed";
    private int broadcastRange = AWNPCStatics.townMaxRange;
    private int updateDelayTicks = 0;
    private boolean isActive = true;
    private boolean isNeglected = false;

    private final List<NpcDeathEntry> deathNotices = new ArrayList<>();
    private final ItemStackHandler inventory = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> inventory);
    private final List<ContainerTownHall> viewers = new ArrayList<>();

    public TileTownHall(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileTownHall(BlockPos pos, BlockState state) {
        this(com.skd.warhost.npc.init.AWNPCBlocks.TOWN_HALL_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileTownHall townHall) {
        townHall.tick();
    }

    public void tick() {
        if (level == null || level.isClientSide()) {
            return;
        }
        updateDelayTicks--;
        if (updateDelayTicks <= 0 && isActive) {
            broadcast();
            updateDelayTicks = AWNPCStatics.townUpdateFreq;
        }
    }

    public void addViewer(ContainerTownHall viewer) {
        if (!viewers.contains(viewer)) {
            viewers.add(viewer);
        }
    }

    public void removeViewer(ContainerTownHall viewer) {
        while (viewers.contains(viewer)) {
            viewers.remove(viewer);
        }
    }

    private void broadcast() {
        AABB bb = new AABB(worldPosition.getX() - broadcastRange, worldPosition.getY() - broadcastRange / 2.0D,
                worldPosition.getZ() - broadcastRange, worldPosition.getX() + broadcastRange + 1,
                worldPosition.getY() + broadcastRange / 2.0D + 1, worldPosition.getZ() + broadcastRange + 1);
        List<NpcPlayerOwned> entities = level.getEntitiesOfClass(NpcPlayerOwned.class, bb);
        for (NpcPlayerOwned npc : entities) {
            if (npc.hasCommandPermissions(getOwner())) {
                npc.handleTownHallBroadcast(worldPosition);
            }
        }
    }

    public void clearDeathNotices() {
        deathNotices.clear();
        informViewers();
    }

    public void informViewers() {
        for (ContainerTownHall viewer : new ArrayList<>(viewers)) {
            viewer.onTownHallDeathListUpdated();
        }
    }

    public void handleNpcDeath(NpcPlayerOwned npc, DamageSource source) {
        boolean canRes = true;
        deathNotices.add(new NpcDeathEntry(npc, source, canRes));
        informViewers();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return inventoryCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        inventoryCapability.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        ListTag entryList = new ListTag();
        for (NpcDeathEntry entry : deathNotices) {
            entryList.add(entry.writeToNBT(new CompoundTag()));
        }
        tag.put("deathNotices", entryList);
        tag.putString("name", name);
        tag.putInt("range", broadcastRange);
        tag.putBoolean("alarmActive", alarmActive);
        tag.putBoolean("isActive", isActive);
        tag.putBoolean("isNeglected", isNeglected);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        ListTag entryList = tag.getList("deathNotices", Tag.TAG_COMPOUND);
        deathNotices.clear();
        for (int i = 0; i < entryList.size(); i++) {
            deathNotices.add(new NpcDeathEntry(entryList.getCompound(i)));
        }
        if (tag.contains("name")) {
            name = tag.getString("name");
        }
        if (tag.contains("range")) {
            setRange(tag.getInt("range"));
        }
        alarmActive = tag.getBoolean("alarmActive");
        isActive = !tag.contains("isActive") || tag.getBoolean("isActive");
        isNeglected = tag.getBoolean("isNeglected");
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (level != null) {
            InventoryTools.dropItemsInWorld(level, inventory, worldPosition);
        }
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        if (!player.level().isClientSide() && isOwner(player)) {
            AWNPCMenus.openTownHall(player, worldPosition);
        }
        return true;
    }

    public List<NpcDeathEntry> getDeathList() {
        return deathNotices;
    }

    public int getRange() {
        return broadcastRange;
    }

    public void setRange(int val) {
        broadcastRange = Math.min(val, AWNPCStatics.townMaxRange);
        setChanged();
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public void setName(String name) {
        this.name = name;
        setChanged();
    }

    /** 1.12 NpcDeathEntry: enough data to resurrect the NPC from the spawner item. */
    public static class NpcDeathEntry {
        public ItemStack stackToSpawn = ItemStack.EMPTY;
        public String npcType;
        public String npcName;
        public String deathCause;
        public boolean resurrected;
        public boolean canRes;
        public boolean beingResurrected;
        public int[] pos;

        public NpcDeathEntry(CompoundTag tag) {
            readFromNBT(tag);
        }

        public NpcDeathEntry(NpcPlayerOwned npc, DamageSource source, boolean canRes) {
            this.stackToSpawn = ItemNpcSpawner.getSpawnerItemForNpc(npc);
            this.npcType = npc.getNpcFullType();
            this.npcName = npc.getCustomName() == null ? npc.getName().getString() : npc.getCustomName().getString();
            this.deathCause = source.getMsgId();
            this.canRes = canRes;
            this.pos = new int[]{(int) Math.floor(npc.getX()), (int) Math.floor(npc.getY()), (int) Math.floor(npc.getZ())};
        }

        public final void readFromNBT(CompoundTag tag) {
            stackToSpawn = NpcItemStackNbt.read(tag.getCompound("spawnerStack"));
            npcType = tag.getString("npcType");
            npcName = tag.getString("npcName");
            deathCause = tag.getString("deathCause");
            resurrected = tag.getBoolean("resurrected");
            canRes = tag.getBoolean("canRes");
            pos = tag.getIntArray("pos");
        }

        public CompoundTag writeToNBT(CompoundTag tag) {
            tag.put("spawnerStack", NpcItemStackNbt.write(stackToSpawn));
            tag.putString("npcType", npcType == null ? "" : npcType);
            tag.putString("npcName", npcName == null ? "" : npcName);
            tag.putString("deathCause", deathCause == null ? "" : deathCause);
            tag.putBoolean("resurrected", resurrected);
            tag.putBoolean("canRes", canRes);
            tag.putIntArray("pos", pos == null ? new int[0] : pos);
            return tag;
        }
    }
}
