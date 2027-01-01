package com.skd.warhost.npc.npc_command;

import com.skd.warhost.core.util.EntityTools;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import com.skd.warhost.npc.item.ItemCommandBaton;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class NpcCommand {
    public enum CommandType {
        MOVE, ATTACK,
        ATTACK_AREA,
        GUARD,
        SET_HOME, SET_UPKEEP, CLEAR_HOME, CLEAR_UPKEEP, CLEAR_COMMAND, NONE;

        public boolean isPersistent() {
            return this == ATTACK || this == GUARD || this == ATTACK_AREA;
        }
    }

    public static void handleCommandClient(CommandType type, @Nullable HitResult hit) {
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return;
        }
        if (hit instanceof EntityHitResult entityHit) {
            com.skd.warhost.core.network.NetworkHandler.sendToServer(
                    new com.skd.warhost.npc.network.PacketNpcCommand(type, entityHit.getEntity().getId()));
        } else if (hit instanceof BlockHitResult blockHit) {
            com.skd.warhost.core.network.NetworkHandler.sendToServer(
                    new com.skd.warhost.npc.network.PacketNpcCommand(type, blockHit.getBlockPos()));
        }
    }

    public static void handleServerCommand(Player player, CommandType type, boolean block, BlockPos pos, int entityID) {
        Command cmd = block ? new Command(type, pos) : new Command(type, entityID);
        List<Entity> targets = ItemCommandBaton.getCommandedEntities(player.level(),
                EntityTools.getItemFromEitherHand(player, ItemCommandBaton.class));
        for (Entity entity : targets) {
            if (entity instanceof NpcPlayerOwned owned) {
                owned.handlePlayerCommand(cmd);
            }
        }
    }

    public static class Command {
        public static final Command NONE = new Command(CommandType.NONE, BlockPos.ZERO);
        private static final String IDMSB_TAG = "idmsb";
        private static final String IDLSB_TAG = "idlsb";

        public CommandType type = CommandType.NONE;
        public BlockPos pos = BlockPos.ZERO;
        private boolean blockTarget;
        private UUID entityUUID;
        private int entityID;
        private Entity entity;

        public Command() {
        }

        public Command(CompoundTag tag) {
            readFromNBT(tag);
        }

        public Command(CommandType type, BlockPos pos) {
            this.type = type;
            this.pos = pos;
            blockTarget = true;
        }

        public Command(CommandType type, int entityID) {
            this.type = type;
            this.entityID = entityID;
            blockTarget = false;
        }

        public Command copy() {
            Command cmd = new Command();
            cmd.type = type;
            cmd.pos = pos;
            cmd.entity = entity;
            cmd.entityID = entityID;
            cmd.entityUUID = entityUUID;
            cmd.blockTarget = blockTarget;
            return cmd;
        }

        public void readFromNBT(CompoundTag tag) {
            type = CommandType.values()[tag.getInt("type")];
            blockTarget = tag.getBoolean("block");
            pos = BlockPos.of(tag.getLong("pos"));
            if (tag.contains(IDMSB_TAG) && tag.contains(IDLSB_TAG)) {
                entityUUID = new UUID(tag.getLong(IDMSB_TAG), tag.getLong(IDLSB_TAG));
            }
            entityID = tag.getInt("entityid");
        }

        public CompoundTag writeToNBT(CompoundTag tag) {
            tag.putInt("type", type.ordinal());
            tag.putBoolean("block", blockTarget);
            tag.putLong("pos", pos.asLong());
            if (entityUUID != null) {
                tag.putLong(IDMSB_TAG, entityUUID.getMostSignificantBits());
                tag.putLong(IDLSB_TAG, entityUUID.getLeastSignificantBits());
            }
            tag.putInt("entityid", entityID);
            return tag;
        }

        private void findEntity(Level level) {
            if (blockTarget || entity != null) {
                return;
            }
            if (entityUUID == null) {
                entity = level.getEntity(entityID);
                if (entity != null) {
                    entityUUID = entity.getUUID();
                }
            } else {
                entity = level.players().stream().filter(p -> p.getUUID().equals(entityUUID)).findFirst().orElse(null);
            }
        }

        @Nullable
        public Entity getEntityTarget(Level level) {
            if (blockTarget) {
                return null;
            }
            if (entity == null) {
                findEntity(level);
            }
            return entity;
        }
    }
}
