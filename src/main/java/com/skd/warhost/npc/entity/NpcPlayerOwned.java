package com.skd.warhost.npc.entity;

import com.skd.warhost.core.util.WorldTools;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.init.AWNPCSounds;
import com.skd.warhost.npc.npc_command.NpcCommand;
import com.skd.warhost.npc.orders.UpkeepOrder;
import com.skd.warhost.npc.registry.NpcDefault;
import com.skd.warhost.npc.registry.NpcDefaultsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.skd.warhost.core.inventory.compat.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class NpcPlayerOwned extends NpcBase implements IKeepFood {
    private static final String COMMAND_TAG = "command";
    private static final String TOWN_HALL_TAG = "townHall";
    private static final String UPKEEP_POS_TAG = "upkeepPos";

    public boolean isAlarmed = false;

    private NpcCommand.Command playerIssuedCommand = NpcCommand.Command.NONE;
    private int foodValueRemaining = 0;

    private BlockPos townHallPosition;
    private BlockPos upkeepAutoBlock;

    protected NpcPlayerOwned(EntityType<? extends NpcPlayerOwned> type, Level level) {
        super(type, level);
        NpcDefault npcDefault = NpcDefaultsRegistry.getOwnedNpcDefault(this);
        if (npcDefault != null) {
            if (getNavigation() instanceof GroundPathNavigation groundNavigation) {
                npcDefault.applyPathSettings(groundNavigation);
            }
            npcDefault.applyAttributes(this);
        }
        java.util.Arrays.fill(this.armorDropChances, 1.f);
        java.util.Arrays.fill(this.handDropChances, 1.f);
    }

    @Override
    public int getMaxFallDistance() {
        return super.getMaxFallDistance() - 1;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return isFemale() || getSkinSettings().isAlexModel() ? AWNPCSounds.HUMAN_FEMALE_HURT.get() : AWNPCSounds.HUMAN_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return isFemale() || getSkinSettings().isAlexModel() ? AWNPCSounds.HUMAN_FEMALE_DEATH.get() : AWNPCSounds.HUMAN_HURT.get();
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide()) {
            validateTownHallPosition();
            getTownHall().ifPresent(townHall -> townHall.handleNpcDeath(this, source));
        }
        super.die(source);
    }

    @Override
    protected void onRepack() {
        super.onRepack();
    }

    @Override
    public final int getArmorValueOverride() {
        return -1;
    }

    @Override
    public final int getAttackDamageOverride() {
        return -1;
    }

    private void setTownHallPosition(@Nullable BlockPos pos) {
        townHallPosition = pos;
    }

    @Override
    public Optional<BlockPos> getTownHallPosition() {
        return Optional.ofNullable(townHallPosition);
    }

    public Optional<com.skd.warhost.npc.tile.TileTownHall> getTownHall() {
        return getTownHallPosition().flatMap(pos -> WorldTools.getTile(level(), pos,
                com.skd.warhost.npc.tile.TileTownHall.class));
    }

    public void handleTownHallBroadcast(BlockPos position) {
        validateTownHallPosition();
        Optional<BlockPos> townHallPos = getTownHallPosition();
        if (townHallPos.isPresent()) {
            BlockPos pos = townHallPos.get();
            double curDist = distanceToSqr(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            double newDist = distanceToSqr(position.getX() + 0.5D, position.getY(), position.getZ() + 0.5D);
            if (newDist < curDist) {
                setTownHallPosition(position);
                if (upkeepAutoBlock == null || upkeepAutoBlock.equals(pos)) {
                    upkeepAutoBlock = position;
                }
            }
        } else {
            setTownHallPosition(position);
            if (upkeepAutoBlock == null) {
                upkeepAutoBlock = position;
            }
        }
        isAlarmed = getTownHall().map(townHall -> townHall.alarmActive).orElse(false);
    }

    private void validateTownHallPosition() {
        Optional<BlockPos> townHallPos = getTownHallPosition();
        if (townHallPos.isEmpty()) {
            return;
        }
        BlockPos pos = townHallPos.get();
        if (!level().isLoaded(pos)) {
            return;
        }
        Optional<BlockEntity> tile = WorldTools.getTile(level(), pos, BlockEntity.class);
        if (tile.isPresent() && tile.get() instanceof com.skd.warhost.npc.tile.TileTownHall) {
            return;
        }
        setTownHallPosition(null);
    }

    public NpcCommand.Command getCurrentCommand() {
        return playerIssuedCommand;
    }

    public void handlePlayerCommand(NpcCommand.Command cmd) {
        if (cmd.type == NpcCommand.CommandType.ATTACK) {
            handleAttackCommand(cmd);
            return;
        }
        setPlayerCommand(cmd);
    }

    private void handleAttackCommand(NpcCommand.Command cmd) {
        Entity entity = cmd.getEntityTarget(level());
        if (entity instanceof LivingEntity living && canTarget(living)) {
            setTarget(living);
        }
        setPlayerCommand(NpcCommand.Command.NONE);
    }

    public void setPlayerCommand(NpcCommand.Command cmd) {
        this.playerIssuedCommand = cmd;
    }

    @Override
    public boolean isHostileTowards(Entity entityTarget) {
        if (entityTarget instanceof NpcPlayerOwned || entityTarget instanceof Player) {
            return !getOwner().isOwnerOrSameTeamOrFriend(entityTarget);
        } else if (entityTarget instanceof NpcFaction faction) {
            return faction.isHostileTowards(this);
        }
        NpcDefault npcDefault = NpcDefaultsRegistry.getOwnedNpcDefault(this);
        return npcDefault instanceof com.skd.warhost.npc.registry.OwnedNpcDefault owned && owned.isTarget(entityTarget);
    }

    @Override
    public boolean canTarget(Entity entity) {
        return !getOwner().isOwnerOrSameTeamOrFriend(entity) && entity instanceof LivingEntity;
    }

    @Override
    public boolean canBeAttackedBy(Entity entity) {
        return !getOwner().isOwnerOrSameTeamOrFriend(entity);
    }

    @Override
    public int getFoodRemaining() {
        return foodValueRemaining;
    }

    @Override
    public void setFoodRemaining(int food) {
        this.foodValueRemaining = food;
    }

    @Override
    public Optional<BlockPos> getUpkeepPoint() {
        return UpkeepOrder.getUpkeepOrder(upkeepStack).map(UpkeepOrder::getUpkeepPosition)
                .orElse(Optional.ofNullable(upkeepAutoBlock));
    }

    @Override
    public void setUpkeepAutoPosition(@Nullable BlockPos pos) {
        upkeepAutoBlock = pos;
    }

    @Override
    public Direction getUpkeepBlockSide() {
        return UpkeepOrder.getUpkeepOrder(upkeepStack).map(UpkeepOrder::getUpkeepBlockSide).orElse(Direction.DOWN);
    }

    @Override
    public int getUpkeepDimensionId() {
        return UpkeepOrder.getUpkeepOrder(upkeepStack).map(UpkeepOrder::getUpkeepDimension)
                .orElse(level().dimension().location().hashCode());
    }

    @Override
    public int getUpkeepAmount() {
        return UpkeepOrder.getUpkeepOrder(upkeepStack).map(UpkeepOrder::getUpkeepAmount)
                .orElse(AWNPCStatics.npcDefaultUpkeepWithdraw);
    }

    @Override
    protected boolean tryCommand(Player player) {
        return hasCommandPermissions(player.getUUID(), player.getName().getString()) && super.tryCommand(player);
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource source, boolean recentlyHit) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = getItemBySlot(slot);
            if (!stack.isEmpty()) {
                spawnAtLocation(stack, 0.0F);
            }
            setItemSlot(slot, ItemStack.EMPTY);
        }
        if (!AWNPCStatics.persistOrdersOnDeath) {
            if (!ordersStack.isEmpty()) {
                spawnAtLocation(ordersStack, 0.0F);
            }
            if (!upkeepStack.isEmpty()) {
                spawnAtLocation(upkeepStack, 0.0F);
            }
            ordersStack = ItemStack.EMPTY;
            upkeepStack = ItemStack.EMPTY;
        }
    }

    public boolean withdrawFood(IItemHandler handler) {
        int amount = getUpkeepAmount() - getFoodRemaining();
        if (amount <= 0) {
            return true;
        }
        int eaten = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            int val = AWNPCStatics.getFoodValue(stack);
            if (val <= 0) {
                continue;
            }
            while (eaten < amount && !stack.isEmpty()) {
                eaten += val;
                handler.extractItem(slot, 1, false);
            }
        }
        setFoodRemaining(getFoodRemaining() + eaten);
        return getFoodRemaining() >= getUpkeepAmount();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getFoodRemaining() < getUpkeepAmount()) {
            int value = AWNPCStatics.getFoodValue(player.getItemInHand(hand));
            if (value > 0) {
                if (!level().isClientSide()) {
                    player.getItemInHand(hand).shrink(1);
                }
                foodValueRemaining += value;
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (foodValueRemaining > 0 && !isSleeping()) {
            foodValueRemaining--;
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        foodValueRemaining = tag.getInt("foodValue");
        if (tag.contains(COMMAND_TAG)) {
            playerIssuedCommand = new NpcCommand.Command(tag.getCompound(COMMAND_TAG));
        }
        if (tag.contains(TOWN_HALL_TAG)) {
            townHallPosition = BlockPos.of(tag.getLong(TOWN_HALL_TAG));
        }
        if (tag.contains(UPKEEP_POS_TAG)) {
            upkeepAutoBlock = BlockPos.of(tag.getLong(UPKEEP_POS_TAG));
        }
        onOrdersInventoryChanged();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("foodValue", foodValueRemaining);
        if (playerIssuedCommand != NpcCommand.Command.NONE) {
            tag.put(COMMAND_TAG, playerIssuedCommand.writeToNBT(new CompoundTag()));
        }
        if (townHallPosition != null) {
            tag.putLong(TOWN_HALL_TAG, townHallPosition.asLong());
        }
        if (upkeepAutoBlock != null) {
            tag.putLong(UPKEEP_POS_TAG, upkeepAutoBlock.asLong());
        }
    }
}
