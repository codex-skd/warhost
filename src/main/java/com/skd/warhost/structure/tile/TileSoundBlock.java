package com.skd.warhost.structure.tile;

import com.skd.warhost.core.util.SongPlayData;
import com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues;
import com.skd.warhost.structure.util.BlockSongPlayData;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TileSoundBlock extends BlockEntity implements com.skd.warhost.structure.builder.TemplateDataReceiver {
    private static final long MIN_TIME_BETWEEN_ENTRY_PLAYS = 1200;
    private int tuneIndex = -1;
    private int currentDelay;
    private int playerCheckDelay;
    private final BlockSongPlayData tuneData = new BlockSongPlayData();
    private BlockState disguiseState;
    private boolean stoppedForAll = false;
    private final Map<UUID, PersistentValues> playerSpecificValues = new HashMap<>();

    public TileSoundBlock(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileSoundBlock(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.SOUND_BLOCK_BE.get(), pos, state);
    }

    public static void tick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, TileSoundBlock te) {
        if (!level.isClientSide() || te.stoppedForAll || te.tuneData.size() == 0) {
            return;
        }
        if (!te.tuneData.getTimeOfDay().takesPlaceNow(level)) {
            return;
        }
        if (te.tuneData.getPlayOnPlayerEntry()) {
            te.processPlayerEntry(level, pos);
            return;
        }
        if (te.tuneData.getWhenInRange() && !te.isPlayerInRange(pos)) {
            return;
        }
        if (te.currentDelay > 0) {
            te.currentDelay--;
            return;
        }
        te.startSong(level, pos);
        if (te.tuneData.getLimitedRepetitions()) {
            PersistentValues values = te.getOrCreatePlayerSpecificValues();
            values.numberOfTimesRepeated++;
            if (values.numberOfTimesRepeated >= te.tuneData.getRepetitions()) {
                values.stopped = true;
                com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketSoundBlockPlayerSpecValues(pos, values));
            }
        }
        int min = te.tuneData.getMinDelay();
        int max = te.tuneData.getMaxDelay();
        int diff = Math.max(0, max - min) * 20;
        te.currentDelay = min * 20 + (diff > 0 ? level.getRandom().nextInt(diff) : 0);
    }

    private void processPlayerEntry(net.minecraft.world.level.Level level, BlockPos pos) {
        if (playerCheckDelay-- > 0) {
            return;
        }
        playerCheckDelay = 20;
        if (!isPlayerInRange(pos)) {
            return;
        }
        PersistentValues values = getOrCreatePlayerSpecificValues();
        if (values.stopped) {
            return;
        }
        long now = level.getGameTime();
        if (values.lastTimePlayerNear < 0 || now - values.lastTimePlayerNear > MIN_TIME_BETWEEN_ENTRY_PLAYS) {
            startSong(level, pos);
            values.lastTimePlayerNear = now;
            if (tuneData.getPlayOnce()) {
                values.stopped = true;
            }
            com.skd.warhost.core.network.NetworkHandler.sendToServer(new PacketSoundBlockPlayerSpecValues(pos, values));
        } else {
            values.lastTimePlayerNear = now;
        }
    }

    private boolean isPlayerInRange(BlockPos pos) {
        net.minecraft.world.entity.player.Player player = com.skd.warhost.structure.client.ClientPlayerAccess.get();
        return player != null && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= tuneData.getPlayerRange() * tuneData.getPlayerRange();
    }

    private PersistentValues getOrCreatePlayerSpecificValues() {
        net.minecraft.world.entity.player.Player player = com.skd.warhost.structure.client.ClientPlayerAccess.get();
        if (player == null) {
            return new PersistentValues();
        }
        return playerSpecificValues.computeIfAbsent(player.getUUID(), id -> new PersistentValues());
    }

    private void startSong(net.minecraft.world.level.Level level, BlockPos pos) {
        if (tuneData.size() == 0) {
            return;
        }
        if (tuneData.getIsRandom()) {
            tuneIndex = level.getRandom().nextInt(tuneData.size());
        } else {
            tuneIndex = tuneIndex + 1 < tuneData.size() ? tuneIndex + 1 : 0;
        }
        SongPlayData.SongEntry entry = tuneData.get(tuneIndex);
        entry.getSound().ifPresent(sound -> level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                sound, net.minecraft.sounds.SoundSource.RECORDS, entry.volume() / 100f, 1f, false));
    }

    public void turnOffByProtectionFlag() {
        if (tuneData.getProtectionFlagTurnOff()) {
            stoppedForAll = true;
            setChanged();
            if (getLevel() != null) {
                getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tuneData.readFromNBT(tag.getCompound("tuneData"));
        tuneIndex = tag.getInt("tuneIndex");
        if (tag.contains("range")) {
            tuneData.setPlayerRange(tag.getInt("range"));
        }
        String id = tag.getString("block");
        if (!id.isEmpty()) {
            Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.tryParse(id));
            if (block != null) {
                disguiseState = block.defaultBlockState();
            }
        }
        stoppedForAll = tag.getBoolean("stoppedForAll");
        readPlayerSpecificValues(tag);
    }

    private void readPlayerSpecificValues(CompoundTag tag) {
        playerSpecificValues.clear();
        ListTag list = tag.getList("playerSpecificValues", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag pair = list.getCompound(i);
            PersistentValues values = new PersistentValues();
            values.deserializeNBT(pair.getCompound("values"));
            playerSpecificValues.put(pair.getUUID("playerId"), values);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tuneData", tuneData.writeToNBT(new CompoundTag()));
        tag.putInt("tuneIndex", tuneIndex);
        if (disguiseState != null) {
            tag.putString("block", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(disguiseState.getBlock()).toString());
        }
        tag.putBoolean("stoppedForAll", stoppedForAll);
        writePlayerSpecificValues(tag);
    }

    private void writePlayerSpecificValues(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, PersistentValues> entry : playerSpecificValues.entrySet()) {
            CompoundTag pair = new CompoundTag();
            pair.putUUID("playerId", entry.getKey());
            pair.put("values", entry.getValue().serializeNBT());
            list.add(pair);
        }
        tag.put("playerSpecificValues", list);
    }

    public BlockSongPlayData getSongs() {
        return tuneData;
    }

    public BlockState getDisguiseState() {
        return disguiseState;
    }

    public void setDisguiseState(ItemStack itemStack) {
        if (!(itemStack.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        Block block = blockItem.getBlock();
        if (block != getBlockState().getBlock() && block.defaultBlockState().isSolid()) {
            disguiseState = block.defaultBlockState();
            setChanged();
            if (getLevel() != null) {
                getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    public void updatePlayerSpecValues(UUID playerId, boolean stopped, long lastTimePlayerNear, int numberOfTimesRepeated) {
        PersistentValues values = playerSpecificValues.computeIfAbsent(playerId, id -> new PersistentValues());
        values.stopped = stopped;
        values.lastTimePlayerNear = lastTimePlayerNear;
        values.numberOfTimesRepeated = numberOfTimesRepeated;
        setChanged();
    }

    public void resetStateValues() {
        stoppedForAll = false;
        playerSpecificValues.clear();
        if (getLevel() != null) {
            getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static class PersistentValues {
        private long lastTimePlayerNear = -1;
        private boolean stopped = false;
        private int numberOfTimesRepeated = 0;

        public boolean isStopped() {
            return stopped;
        }

        public int getNumberOfTimesRepeated() {
            return numberOfTimesRepeated;
        }

        public long getLastTimePlayerNear() {
            return lastTimePlayerNear;
        }

        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putLong("lastTimePlayerNear", lastTimePlayerNear);
            tag.putBoolean("stopped", stopped);
            tag.putInt("numberOfTimesRepeated", numberOfTimesRepeated);
            return tag;
        }

        public void deserializeNBT(CompoundTag tag) {
            lastTimePlayerNear = tag.getLong("lastTimePlayerNear");
            stopped = tag.getBoolean("stopped");
            numberOfTimesRepeated = tag.getInt("numberOfTimesRepeated");
        }
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        if (teData.contains("tuneData")) {
            tuneData.readFromNBT(teData.getCompound("tuneData"));
        }
        setChanged();
    }
}
