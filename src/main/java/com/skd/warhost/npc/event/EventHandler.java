package com.skd.warhost.npc.event;

import com.skd.warhost.core.event.compat.WarhostServerEvents;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.faction.FactionTracker;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.tile.TileProtectionFlag;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class EventHandler {
    public static final String NO_SPAWN_PREVENTION_TAG = "noSpawnPrevention";
    public static final String GENERATED_INVENTORY_TAG = "generatedInventory";

    public static void registerEvents() {
        WarhostServerEvents.ALLOW_ENTITY_JOIN.register(EventHandler::onEntityJoinLevel);
        ServerPlayerEvents.JOIN.register(EventHandler::onPlayerLogin);
        UseBlockCallback.EVENT.register(EventHandler::onChestClicked);
        WarhostServerEvents.DESTROY_PROGRESS.register(EventHandler::playerBreakSpeed);
        PlayerBlockBreakEvents.BEFORE.register(EventHandler::onBlockBreak);
    }

    public static boolean onEntityJoinLevel(Entity entity, Level level) {
        return preventHostileSpawnsInStructures(entity, level);
    }

    private static boolean preventHostileSpawnsInStructures(Entity entity, Level level) {
        if (level.isClientSide() || !(entity instanceof Enemy) || entity.getTags().contains(NO_SPAWN_PREVENTION_TAG)) {
            return true;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }
        BlockPos pos = entity.blockPosition();
        return !TownMap.get(serverLevel).shouldPreventSpawnAtPos(serverLevel, pos);
    }

    public static void onPlayerLogin(ServerPlayer player) {
        FactionTracker.INSTANCE.onPlayerLogin(player);
    }

    public static InteractionResult onChestClicked(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isCreative() || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hitResult.getBlockPos();
        Optional<StructureEntry> structureAt = StructureMap.get(serverLevel).getStructureAt(serverLevel, pos);
        if (structureAt.isEmpty()) {
            return InteractionResult.PASS;
        }
        StructureEntry structure = structureAt.get();
        Optional<TileProtectionFlag> tile = com.skd.warhost.core.util.WorldTools.getTile(
                serverLevel, structure.getProtectionFlagPos(), TileProtectionFlag.class);
        if (tile.isPresent() && tile.get().shouldProtectAgainst(player)) {
            player.displayClientMessage(Component.translatable("gui.ancientwarfarenpc.no_chest_access_flag_not_claimed"), true);
            return InteractionResult.FAIL;
        }
        for (NpcFaction factionNpc : serverLevel.getEntitiesOfClass(NpcFaction.class, structure.getBB().getAABB())) {
            if (!factionNpc.isPassive()) {
                factionNpc.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
                player.displayClientMessage(Component.translatable("gui.ancientwarfarenpc.no_chest_access",
                        Character.toUpperCase(factionNpc.getFaction().charAt(0)) + factionNpc.getFaction().substring(1)), true);
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.PASS;
    }

    public static float playerBreakSpeed(Player player, BlockState state, BlockPos pos, float progress) {
        if (player.isCreative() || player.isSpectator() || !(player.level() instanceof ServerLevel serverLevel)) {
            return progress;
        }
        Optional<TileProtectionFlag> tile = StructureMap.get(serverLevel)
                .getStructureAt(serverLevel, pos == null ? BlockPos.ZERO : pos)
                .flatMap(structure -> com.skd.warhost.core.util.WorldTools.getTile(
                        serverLevel, structure.getProtectionFlagPos(), TileProtectionFlag.class));
        if (tile.isPresent() && tile.get().shouldProtectAgainst(player)) {
            return progress * 0.01f;
        }
        return progress;
    }

    public static boolean onBlockBreak(Level level, Player player, BlockPos pos, BlockState state,
            @Nullable BlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel
                && player.getMainHandItem().getItem() instanceof com.skd.warhost.npc.item.ItemScythe
                && com.skd.warhost.npc.item.ItemScythe.harvestAround(serverLevel, pos, player)) {
            return false;
        }
        return true;
    }

    private EventHandler() {
    }
}
