package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.block.BlockCoffin;
import com.skd.warhost.structure.util.LootHelper;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;
import java.util.Optional;

public abstract class TileCoffin extends TileMulti implements ISpecialLootContainer, com.skd.warhost.structure.builder.TemplateDataReceiver {
    protected BlockCoffin.CoffinDirection direction = BlockCoffin.CoffinDirection.NORTH;
    private boolean opening = false;
    private boolean open = false;
    private float prevLidAngle = 0;
    private float lidAngle = 0;
    private int openTime = 0;
    private LootSettings lootSettings = new LootSettings();
    private static final float OPEN_ANGLE = 15F;

    protected TileCoffin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract BlockCoffin.IVariant getVariant();

    @Override
    public void setPlacementDirection(Level world, BlockPos pos, BlockState state, Direction horizontalFacing, float rotationYaw) {
        setDirection(BlockCoffin.CoffinDirection.fromFacing(horizontalFacing));
    }

    @Override
    protected void readNBT(CompoundTag compound) {
        super.readNBT(compound);
        direction = BlockCoffin.CoffinDirection.fromName(compound.getString("direction"));
        opening = compound.getBoolean("opening");
        open = compound.getBoolean("open");
        if (open) {
            lidAngle = prevLidAngle = OPEN_ANGLE;
        }
        if (compound.contains("lidAngle")) {
            lidAngle = compound.getFloat("lidAngle");
            prevLidAngle = compound.getFloat("prevLidAngle");
            openTime = compound.getInt("openTime");
        }
        lootSettings = LootSettings.deserializeNBT(compound.getCompound("lootSettings"));
    }

    @Override
    protected void writeNBT(CompoundTag compound) {
        super.writeNBT(compound);
        compound.putString("direction", direction.getName());
        compound.putBoolean("opening", opening);
        compound.putBoolean("open", open);
        compound.put("lootSettings", lootSettings.serializeNBT());
    }

    public void setDirection(BlockCoffin.CoffinDirection direction) {
        this.direction = direction;
    }

    public BlockCoffin.CoffinDirection getDirection() {
        return direction;
    }

    public void open() {
        Optional<BlockPos> mainPos = getMainBlockPos();
        if (mainPos.isEmpty() || mainPos.get().equals(worldPosition)) {
            if (!open && !opening) {
                playSound();
                opening = true;
                notifyUpdate();
            }
            return;
        }
        if (getLevel() != null && getLevel().getBlockEntity(mainPos.get()) instanceof TileCoffin te) {
            te.open();
        }
    }

    protected abstract void playSound();

    private void dropLoot(@Nullable Player player) {
        if (getLevel() == null || getLevel().isClientSide() || isOpen()) {
            return;
        }
        Optional<BlockPos> mainPos = getMainBlockPos();
        if (mainPos.isEmpty() || mainPos.get().equals(worldPosition)) {
            LootHelper.dropLoot(this, player);
            return;
        }
        if (getLevel().getBlockEntity(mainPos.get()) instanceof TileCoffin te) {
            te.dropLoot(player);
        }
    }

    private boolean isOpen() {
        return getValueFromMain(TileCoffin.class, TileCoffin::isOpen, open, () -> true);
    }

    @Override
    public void onBlockBroken(BlockState state) {
        if (getLevel() != null && !getLevel().isClientSide()) {
            dropLoot(getLevel().getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 100, false));
        }
        super.onBlockBroken(state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileCoffin te) {
        te.update();
    }

    private void update() {
        if (opening && !open) {
            prevLidAngle = lidAngle;
            openTime++;
            float halfAngle = OPEN_ANGLE / 2;
            float halfTime = (float) getTotalOpenTime() / 2;
            if (openTime > halfTime) {
                float ratio = (getTotalOpenTime() - openTime) / halfTime;
                lidAngle = OPEN_ANGLE - (halfAngle * ratio * ratio);
            } else {
                float ratio = openTime / halfTime;
                lidAngle = halfAngle * ratio * ratio;
            }
            if (lidAngle >= OPEN_ANGLE) {
                if (getLevel() != null) {
                    dropLoot(getLevel().getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 100, false));
                }
                prevLidAngle = lidAngle;
                open = true;
            }
            notifyUpdate();
        }
    }

    private void notifyUpdate() {
        setChanged();
        if (getLevel() != null) {
            getLevel().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    protected abstract int getTotalOpenTime();

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putFloat("lidAngle", lidAngle);
        tag.putFloat("prevLidAngle", prevLidAngle);
        tag.putInt("openTime", openTime);
        return tag;
    }

    public AABB getRenderBoundingBox() {
        BlockPos min = worldPosition;
        BlockPos max = worldPosition;
        for (BlockPos additional : getAdditionalPositions(getBlockState())) {
            min = new BlockPos(Math.min(min.getX(), additional.getX()), Math.min(min.getY(), additional.getY()), Math.min(min.getZ(), additional.getZ()));
            max = new BlockPos(Math.max(max.getX(), additional.getX()), Math.max(max.getY(), additional.getY()), Math.max(max.getZ(), additional.getZ()));
        }
        return new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1);
    }

    public float getPrevLidAngle() {
        return prevLidAngle;
    }

    public float getLidAngle() {
        return lidAngle;
    }

    @Override
    public void setLootSettings(LootSettings settings) {
        this.lootSettings = settings;
    }

    @Override
    public LootSettings getLootSettings() {
        return getValueFromMain(TileCoffin.class, TileCoffin::getLootSettings, lootSettings, LootSettings::new);
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        readNBT(teData);
        // Only template application resolves the id; saved coffins keep their table.
        lootSettings.getLootTableName()
                .ifPresent(id -> lootSettings.setLootTableName(LootTableEquivalences.resolve(id)));
        setChanged();
    }
}
