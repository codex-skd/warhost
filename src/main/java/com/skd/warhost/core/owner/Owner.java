package com.skd.warhost.core.owner;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Owner {
    public static final Owner EMPTY = new Owner(new UUID(0, 0), "");

    private static final String OWNER_NAME_TAG = "ownerName";
    private static final String OWNER_ID_TAG = "ownerId";

    public String name;
    public UUID uuid;

    public Owner() {
        this(new UUID(0, 0), "");
    }

    private Owner(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public Owner(String name, UUID uuid) {
        this.uuid = uuid == null ? new UUID(0, 0) : uuid;
        this.name = name == null ? "" : name;
    }

    public Owner(Player player) {
        this(player.getName().getString(), player.getUUID());
    }

    public Owner(ByteBuf buffer) {
        this(new UUID(buffer.readLong(), buffer.readLong()), new FriendlyByteBuf(buffer).readUtf());
    }

    public Owner(Level world, String name) {
        String resolvedName = name == null ? "" : name;
        UUID id = new UUID(0, 0);
        if (world instanceof ServerLevel serverLevel) {
            Player player = serverLevel.getServer().getPlayerList().getPlayerByName(resolvedName);
            if (player != null) {
                id = player.getUUID();
            }
        }
        this.uuid = id;
        this.name = resolvedName;
    }

    public boolean isOwnerOrSameTeamOrFriend(@Nullable Entity entity) {
        if (entity instanceof IOwnable ownable) {
            Owner owner = ownable.getOwner();
            return isOwnerOrSameTeamOrFriend(entity.level(), owner.getUUID(), owner.getName());
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwner() != null) {
            Entity owner = ownable.getOwner();
            return isOwnerOrSameTeamOrFriend(entity.level(), owner.getUUID(), owner.getName().getString());
        }
        return entity != null && isOwnerOrSameTeamOrFriend(entity.level(), entity.getUUID(), entity.getName().getString());
    }

    public boolean isOwnerOrSameTeamOrFriend(Level world, @Nullable UUID playerId, String playerName) {
        return TeamViewerRegistry.areFriendly(world, uuid, playerId, name, playerName);
    }

    public String getName() {
        return name;
    }

    public UUID getUUID() {
        return uuid;
    }

    public void serializeToBuffer(ByteBuf buffer) {
        buffer.writeLong(uuid.getMostSignificantBits());
        buffer.writeLong(uuid.getLeastSignificantBits());
        new FriendlyByteBuf(buffer).writeUtf(name);
    }

    public CompoundTag serializeToNBT(CompoundTag tag) {
        if (this == EMPTY) {
            return tag;
        }
        tag.putString(OWNER_NAME_TAG, name);
        tag.putUUID(OWNER_ID_TAG, uuid);
        return tag;
    }

    public static Owner deserializeFromNBT(CompoundTag tag) {
        if (tag.contains(OWNER_NAME_TAG)) {
            UUID id = tag.contains(OWNER_ID_TAG) ? tag.getUUID(OWNER_ID_TAG) : new UUID(0, 0);
            return new Owner(id, tag.getString(OWNER_NAME_TAG));
        }
        return Owner.EMPTY;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        if (uuid != null) {
            tag.putUUID("uuid", uuid);
        }
        return tag;
    }

    public static Owner fromTag(CompoundTag tag) {
        Owner owner = new Owner();
        owner.name = tag.getString("name");
        if (tag.hasUUID("uuid")) {
            owner.uuid = tag.getUUID("uuid");
        }
        return owner;
    }

    public boolean playerHasCommandPermissions(Level world, UUID playerId, String playerName) {
        return this != Owner.EMPTY && TeamViewerRegistry.areTeamMates(world, uuid, playerId, name, playerName);
    }
}
