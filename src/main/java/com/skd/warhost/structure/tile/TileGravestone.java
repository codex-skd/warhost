package com.skd.warhost.structure.tile;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.server.TickTask;
import com.skd.warhost.structure.block.BlockGravestone;
import com.skd.warhost.structure.util.LootHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileGravestone extends BlockEntity implements ISpecialLootContainer, IDirectional, com.skd.warhost.structure.builder.TemplateDataReceiver {
    private Direction facing = Direction.NORTH;
    private int variant = 1;
    private LootSettings lootSettings = new LootSettings();

    public static int normalizeVariant(int variant) {
        return variant <= 0 ? 1 : Math.min(variant, 8);
    }

    public TileGravestone(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileGravestone(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.GRAVESTONE_BE.get(), pos, state);
    }

    @Override
    public Direction getFacing() {
        return facing;
    }

    @Override
    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public void setVariant(int variant) {
        this.variant = normalizeVariant(variant);
        scheduleVariantSync();
    }

    public int getVariant() {
        return variant;
    }

    @Override
    public void setLootSettings(LootSettings settings) {
        lootSettings = settings;
    }

    @Override
    public LootSettings getLootSettings() {
        return lootSettings;
    }

    public void activate(Player player) {
        if (6 <= getVariant() && getVariant() <= 8) {
            dropLoot(player);
        }
    }

    private void dropLoot(Player player) {
        if (getLevel() != null && !getLevel().isClientSide()) {
            LootHelper.dropLoot(this, player);
        }
    }

    /**
     * Fabric has no onLoad for block entities. The load event may fire before the chunk accepts block ticks, so the check waits for the next server task.
     */
    public static void registerEvents() {
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
            if (blockEntity instanceof TileGravestone gravestone) {
                level.getServer().tell(new TickTask(level.getServer().getTickCount(), gravestone::scheduleVariantSync));
            }
        });
    }

    private void scheduleVariantSync() {
        if (!isRemoved() && getLevel() != null && !getLevel().isClientSide()) {
            BlockState state = getBlockState();
            if (state.hasProperty(BlockGravestone.VARIANT)
                    && state.getValue(BlockGravestone.VARIANT) != normalizeVariant(variant)) {
                getLevel().scheduleTick(worldPosition, state.getBlock(), 1);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        variant = normalizeVariant(compound.getInt("variant"));
        lootSettings = LootSettings.deserializeNBT(compound.getCompound("lootSettings"));
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.put("lootSettings", lootSettings.serializeNBT());
        compound.putInt("variant", variant);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("lootSettings", lootSettings.serializeNBT());
        tag.putInt("variant", variant);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        if (teData.contains("variant")) {
            variant = normalizeVariant(teData.getInt("variant"));
        }
        if (teData.contains("lootSettings")) {
            lootSettings = LootSettings.deserializeNBT(teData.getCompound("lootSettings"));
        }
        setChanged();
        scheduleVariantSync();
    }
}
