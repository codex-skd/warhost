package com.skd.warhost.structure.entity;

import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.structure.container.ContainerGateControl;
import com.skd.warhost.structure.gates.types.Gate;
import com.skd.warhost.structure.gates.types.GateRotatingBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Port of the 1.12 EntityGate: owns the moving gate model, collision and proxy blocks. */
public class EntityGate extends Entity {
    private static final String HEALTH_TAG = "health";
    private static final EntityDataAccessor<BlockPos> DATA_POS1 = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<BlockPos> DATA_POS2 = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> DATA_TYPE = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_EDGE = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_EDGE_MAX = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_STATUS = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Direction> DATA_ORIENT = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Integer> DATA_HEALTH = SynchedEntityData.defineId(EntityGate.class, EntityDataSerializers.INT);

    public BlockPos pos1 = BlockPos.ZERO;
    public BlockPos pos2 = BlockPos.ZERO;
    public float edgePosition;
    public float prevEdgePosition;
    private boolean clientEdgeInitialized;
    public float edgeMax;
    public float openingSpeed;
    public Gate gateType = Gate.getGateByID(0);
    private Owner owner = Owner.EMPTY;
    private int health;
    public int hurtAnimationTicks;
    private byte gateStatus;
    public Direction gateOrientation = Direction.SOUTH;
    private int hurtInvulTicks;
    private AABB renderBoundingBox = new AABB(0, 0, 0, 0, 0, 0);
    private BlockPos renderedTilePos;
    private int soundTicks = 15;
    private boolean wasPoweredA;
    private boolean wasPoweredB;

    public EntityGate(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setNoGravity(true);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_POS1, BlockPos.ZERO);
        builder.define(DATA_POS2, BlockPos.ZERO);
        builder.define(DATA_TYPE, 0);
        builder.define(DATA_EDGE, 0f);
        builder.define(DATA_EDGE_MAX, 0f);
        builder.define(DATA_STATUS, (byte) 0);
        builder.define(DATA_ORIENT, Direction.SOUTH);
        builder.define(DATA_HEALTH, 0);
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public void setOwner(Player player) {
        this.owner = new Owner(player);
    }

    public Owner getOwner() {
        return owner;
    }

    public void setPositions(BlockPos pos1, BlockPos pos2) {
        this.pos1 = pos1;
        this.pos2 = pos2;
        if (!level().isClientSide()) {
            entityData.set(DATA_POS1, pos1);
            entityData.set(DATA_POS2, pos2);
        }
    }

    public Gate getGateType() {
        return gateType;
    }

    public void setGateType(Gate type) {
        gateType = type;
        setHealth(type.getMaxHealth());
        if (!level().isClientSide()) {
            entityData.set(DATA_TYPE, type.getGlobalID());
        }
    }

    public void repackEntity() {
        if (level().isClientSide() || isRemoved()) {
            return;
        }
        gateType.onGateStartClose(this);
        ItemEntity entity = new ItemEntity(level(), getX(), getY() + 0.5d, getZ(), Gate.getItemToConstruct(gateType.getGlobalID()));
        level().addFreshEntity(entity);
        discard();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide()) {
            gateType.onGateStartClose(this);
            BlockPos min = com.skd.warhost.core.util.BlockTools.getMin(pos1, pos2);
            BlockPos max = com.skd.warhost.core.util.BlockTools.getMax(pos1, pos2);
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                if (level().getBlockState(pos).is(com.skd.warhost.structure.init.AWStructureBlocks.GATE_PROXY.get())) {
                    level().removeBlock(pos, false);
                }
            }
            playSound(gateType.breakSound, 1, 1);
        }
        super.remove(reason);
    }

    private void setOpeningStatus(byte status) {
        gateStatus = status;
        if (!level().isClientSide()) {
            entityData.set(DATA_STATUS, status);
        }
        if (status == -1) {
            gateType.onGateStartClose(this);
        }
    }

    public boolean isClosed() {
        return gateStatus == 0 && edgePosition == 0;
    }

    public byte getOpeningStatus() {
        return gateStatus;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int value) {
        int newHealth = Math.max(value, 0);
        if (newHealth < health) {
            hurtAnimationTicks = 20;
        }
        health = newHealth;
        if (!level().isClientSide()) {
            entityData.set(DATA_HEALTH, newHealth);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        boolean gateOwner = getOwner().isOwnerOrSameTeamOrFriend(player);
        if (player.isCreative() || getOwner() == Owner.EMPTY || gateOwner) {
            if (player.isShiftKeyDown() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                        new ContainerGateControl(id, inventory, getId()), Component.translatable("container.warhost.gate_control")),
                        buffer -> buffer.writeInt(getId()));
                if (player.containerMenu instanceof ContainerGateControl container) {
                    container.sendInitData();
                }
            } else {
                activateGate();
            }
            return InteractionResult.CONSUME;
        }
        player.displayClientMessage(Component.translatable("guistrings.gate.use_error"), false);
        return InteractionResult.FAIL;
    }

    public void activateGate() {
        if (gateStatus == 1 && gateType.canActivate(this, false)) {
            setOpeningStatus((byte) -1);
        } else if (gateStatus == -1 && gateType.canActivate(this, true)) {
            setOpeningStatus((byte) 1);
        } else if (edgePosition == 0 && gateType.canActivate(this, true)) {
            setOpeningStatus((byte) 1);
        } else if (gateType.canActivate(this, false)) {
            setOpeningStatus((byte) -1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (!clientEdgeInitialized) {
                prevEdgePosition = entityData.get(DATA_EDGE);
                clientEdgeInitialized = true;
            } else {
                prevEdgePosition = edgePosition;
            }
            syncFromData();
            gateType.updateRenderBoundingBox(this);
            gateType.setCollisionBoundingBox(this);
            return;
        }
        float prevEdge = edgePosition;
        if (hurtInvulTicks > 0) {
            hurtInvulTicks--;
        }
        if (!level().isClientSide()) {
            checkForPowerUpdates();
        }
        gateType.setRenderedTileIfNotPresent(this);
        if (hurtAnimationTicks > 0) {
            hurtAnimationTicks--;
        }
        if (gateStatus == 1) {
            edgePosition += gateType.getMoveSpeed();
            if (soundTicks == 15) {
                playGateMoveSound(pos1);
            }
            soundTicks++;
            if (edgePosition >= edgeMax) {
                edgePosition = edgeMax;
                gateStatus = 0;
                soundTicks = 15;
                gateType.onGateFinishOpen(this);
            }
        } else if (gateStatus == -1) {
            edgePosition -= gateType.getMoveSpeed();
            if (soundTicks == 15) {
                playGateMoveSound(pos1);
            }
            soundTicks++;
            if (edgePosition <= 0) {
                edgePosition = 0;
                gateStatus = 0;
                soundTicks = 15;
                gateType.onGateFinishClose(this);
            }
        }
        openingSpeed = prevEdge - edgePosition;
        if (!level().isClientSide()) {
            entityData.set(DATA_EDGE, edgePosition);
            entityData.set(DATA_EDGE_MAX, edgeMax);
            entityData.set(DATA_STATUS, gateStatus);
            entityData.set(DATA_ORIENT, gateOrientation);
        }
        gateType.setCollisionBoundingBox(this);
    }

    private void syncFromData() {
        BlockPos newPos1 = entityData.get(DATA_POS1);
        BlockPos newPos2 = entityData.get(DATA_POS2);
        Gate newGateType = Gate.getGateByID(entityData.get(DATA_TYPE));
        Direction newOrientation = entityData.get(DATA_ORIENT);
        if (!newPos1.equals(pos1) || !newPos2.equals(pos2) || newGateType != gateType || newOrientation != gateOrientation) {
            renderBoundingBox = new AABB(0, 0, 0, 0, 0, 0);
        }
        pos1 = newPos1;
        pos2 = newPos2;
        gateType = newGateType;
        edgePosition = entityData.get(DATA_EDGE);
        edgeMax = entityData.get(DATA_EDGE_MAX);
        gateStatus = entityData.get(DATA_STATUS);
        gateOrientation = newOrientation;
        health = entityData.get(DATA_HEALTH);
    }

    private void playGateMoveSound(BlockPos pos) {
        level().playSound(null, pos, gateType.moveSound, SoundSource.AMBIENT, 2, 1);
        soundTicks = 0;
    }

    private void checkForPowerUpdates() {
        int y = Math.min(pos2.getY(), pos1.getY());
        boolean foundPowerA = level().hasNeighborSignal(new BlockPos(pos1.getX(), y, pos1.getZ()));
        boolean foundPowerB = level().hasNeighborSignal(new BlockPos(pos2.getX(), y, pos2.getZ()));
        boolean activate = (foundPowerA && !wasPoweredA) || (foundPowerB && !wasPoweredB);
        wasPoweredA = foundPowerA;
        wasPoweredB = foundPowerB;
        if (activate) {
            activateGate();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || amount < 0) {
            return false;
        }
        if (level().isClientSide()) {
            return true;
        }
        if (!source.is(DamageTypeTags.IS_EXPLOSION)) {
            if (hurtInvulTicks > 0) {
                return false;
            }
            hurtInvulTicks = 10;
        } else {
            amount *= 10;
        }
        playSound(gateType.hurtSound, 1, 1);
        if (source.getEntity() instanceof LivingEntity living && !living.getMainHandItem().isEmpty()) {
            ItemStack held = living.getMainHandItem();
            if (gateType.isWood(gateType.getVariant())) {
                amount = held.getItem() instanceof AxeItem ? amount / 2 : amount / 4;
            } else {
                amount = held.getItem() instanceof PickaxeItem ? amount / 3 : amount / 4;
            }
        }
        setHealth((int) (getHealth() - amount));
        if (getHealth() <= 0) {
            discard();
        }
        return !isRemoved();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypeTags.IS_LIGHTNING);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canChangeDimensions(Level from, Level to) {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return renderBoundingBox;
    }

    public AABB getRenderBoundingBox() {
        return renderBoundingBox;
    }

    public void setRenderBoundingBox(AABB renderBoundingBox) {
        this.renderBoundingBox = renderBoundingBox;
    }

    public Optional<BlockPos> getRenderedTilePos() {
        return Optional.ofNullable(renderedTilePos);
    }

    public void setRenderedTilePos(BlockPos pos) {
        renderedTilePos = pos;
    }

    public boolean isBridge() {
        return gateType instanceof GateRotatingBridge;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setPositions(BlockPos.of(tag.getLong("pos1")), BlockPos.of(tag.getLong("pos2")));
        realignEntityPosition();
        setGateType(Gate.getGateByID(tag.getInt("type")));
        owner = Owner.deserializeFromNBT(tag);
        edgePosition = tag.getFloat("edge");
        edgeMax = tag.getFloat("edgeMax");
        setHealth(tag.getInt(HEALTH_TAG));
        gateStatus = tag.getByte("status");
        gateOrientation = Direction.from3DDataValue(tag.getByte("orient"));
        wasPoweredA = tag.getBoolean("power");
        wasPoweredB = tag.getBoolean("power2");
        if (!level().isClientSide()) {
            entityData.set(DATA_EDGE_MAX, edgeMax);
            entityData.set(DATA_ORIENT, gateOrientation);
        }
        gateType.updateRenderBoundingBox(this);
    }

    private void realignEntityPosition() {
        BlockPos min = com.skd.warhost.core.util.BlockTools.getMin(pos1, pos2);
        BlockPos max = com.skd.warhost.core.util.BlockTools.getMax(pos1, pos2);
        setPos(min.getX() + ((max.getX() - min.getX() + 1) / 2d), min.getY(), min.getZ() + ((max.getZ() - min.getZ() + 1) / 2d));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("pos1", pos1.asLong());
        tag.putLong("pos2", pos2.asLong());
        tag.putInt("type", gateType.getGlobalID());
        getOwner().serializeToNBT(tag);
        tag.putFloat("edge", edgePosition);
        tag.putFloat("edgeMax", edgeMax);
        tag.putInt(HEALTH_TAG, getHealth());
        tag.putByte("status", gateStatus);
        tag.putByte("orient", (byte) gateOrientation.get3DDataValue());
        tag.putBoolean("power", wasPoweredA);
        tag.putBoolean("power2", wasPoweredB);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        syncFromData();
    }

    @Override
    public boolean isInWater() {
        return false;
    }

    @Override
    public void move(net.minecraft.world.entity.MoverType type, Vec3 movement) {
        // gates are fixed in place
    }
}
