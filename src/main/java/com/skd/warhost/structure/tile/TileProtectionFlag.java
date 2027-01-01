package com.skd.warhost.structure.tile;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class TileProtectionFlag extends TileFlag {
    private static final String OWNER_TAG = "owner";
    private static final float UNBREAKABLE = -1F;
    private Owner owner = new Owner();

    public TileProtectionFlag(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileProtectionFlag(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.PROTECTION_FLAG_BE.get(), pos, state);
    }

    @Override
    protected void readNBT(CompoundTag tag) {
        super.readNBT(tag);
        if (tag.contains(OWNER_TAG)) {
            owner = Owner.fromTag(tag.getCompound(OWNER_TAG));
        }
    }

    @Override
    protected CompoundTag writeNBT(CompoundTag tag) {
        super.writeNBT(tag);
        if (isPlayerOwned()) {
            tag.put(OWNER_TAG, owner.toTag());
        }
        return tag;
    }

    @Override
    public ItemStack getItemStack() {
        ItemStack stack = new ItemStack(Registration.PROTECTION_FLAG.get());
        CompoundTag tag = new CompoundTag();
        writeNBT(tag);
        ItemData.setTag(stack, tag);
        return stack;
    }

    public void onActivatedBy(Player player) {
        if (isPlayerOwned() || getLevel() == null || getLevel().isClientSide()) {
            return;
        }
        if (!(getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        Optional<StructureEntry> structure = StructureMap.get(serverLevel).getStructureAt(serverLevel, worldPosition);
        if (structure.isEmpty()) {
            return;
        }
        StructureEntry st = structure.get();
        setOwner(player);
        st.setProtectionFlagPos(worldPosition);
        st.setConquered();
        player.displayClientMessage(Component.translatable("gui.ancientwarfarestructure.structure_conquered", st.getName()), true);
        serverLevel.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1, 1);
        setChanged();
        serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    private void setOwner(Player player) {
        owner = new Owner(player.getName().getString(), player.getUUID());
    }

    public boolean isPlayerOwned() {
        return !owner.name.isEmpty() || owner.uuid != null && !owner.uuid.equals(Owner.EMPTY.uuid);
    }

    public float getPlayerRelativeBlockHardness(Player player, float original) {
        return isOwnerOrSameTeamOrFriend(player) ? original : UNBREAKABLE;
    }

    public boolean shouldProtectAgainst(Player player) {
        return !isOwnerOrSameTeamOrFriend(player);
    }

    private boolean isOwnerOrSameTeamOrFriend(Player player) {
        if (!isPlayerOwned()) {
            return true;
        }
        return player.getUUID().equals(owner.uuid) || player.getName().getString().equals(owner.name) || player.isCreative();
    }
}
