package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.builder.TemplateDataReceiver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileAdvancedSpawner extends BlockEntity implements TemplateDataReceiver {
    private static final String SPAWNER_SETTINGS_TAG = "spawnerSettings";
    private SpawnerSettings settings = new SpawnerSettings();

    public TileAdvancedSpawner(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        settings.setWorld(null, pos);
    }

    public TileAdvancedSpawner(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.ADVANCED_SPAWNER_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileAdvancedSpawner te) {
        if (level.isClientSide()) {
            return;
        }
        if (!te.settings.hasWorld()) {
            te.settings.setWorld(level, pos);
            te.settings.updateSpawnProperties();
        }
        te.settings.onUpdate();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (getLevel() != null && getLevel().isClientSide()) {
            // Keep the instance: an open menu may hold it.
            settings.readFromNBT(tag.getCompound(SPAWNER_SETTINGS_TAG));
            settings.setWorld(getLevel(), worldPosition);
            return;
        }
        settings = new SpawnerSettings();
        settings.readFromNBT(tag.getCompound(SPAWNER_SETTINGS_TAG));
        if (getLevel() != null) {
            settings.setWorld(getLevel(), worldPosition);
            settings.updateSpawnProperties();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag settingsTag = new CompoundTag();
        settings.writeToNBT(settingsTag);
        tag.put(SPAWNER_SETTINGS_TAG, settingsTag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        CompoundTag settingsTag = new CompoundTag();
        settings.writeToNBT(settingsTag);
        tag.put(SPAWNER_SETTINGS_TAG, settingsTag);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        if (teData.contains(SPAWNER_SETTINGS_TAG)) {
            settings = new SpawnerSettings();
            settings.readFromNBT(teData.getCompound(SPAWNER_SETTINGS_TAG));
        } else {
            settings = new SpawnerSettings();
            settings.readFromNBT(teData);
        }
        if (getLevel() != null) {
            settings.setWorld(getLevel(), worldPosition);
        }
        setChanged();
    }

    public SpawnerSettings getSettings() {
        return settings;
    }

    public void setSettings(SpawnerSettings settings) {
        this.settings = settings;
        if (getLevel() != null) {
            this.settings.setWorld(getLevel(), worldPosition);
            this.settings.updateSpawnProperties();
        }
        setChanged();
    }

    public float getBlockHardness() {
        return settings.blockHardness;
    }

    public void onBlockBroken() {
        if (getLevel() == null || getLevel().isClientSide()) {
            return;
        }
        int xp = settings.getXpToDrop();
        while (xp > 0) {
            int split = Math.min(xp, 10);
            xp -= split;
            getLevel().addFreshEntity(new ExperienceOrb(getLevel(), worldPosition.getX() + 0.5d, worldPosition.getY(), worldPosition.getZ() + 0.5d, split));
        }
    }
}
