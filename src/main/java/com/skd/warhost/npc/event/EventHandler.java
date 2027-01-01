package com.skd.warhost.npc.event;

import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.faction.FactionTracker;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.gamedata.TownMap;
import com.skd.warhost.structure.tile.TileProtectionFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EventHandler {
    public static final String NO_SPAWN_PREVENTION_TAG = "noSpawnPrevention";
    public static final String GENERATED_INVENTORY_TAG = "generatedInventory";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        preventHostileSpawnsInStructures(event);
    }

    private static void preventHostileSpawnsInStructures(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        Level level = event.getLevel();
        if (level.isClientSide() || !(entity instanceof Enemy) || entity.getTags().contains(NO_SPAWN_PREVENTION_TAG)) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (TownMap.get(serverLevel).shouldPreventSpawnAtPos(serverLevel, pos)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FactionTracker.INSTANCE.onPlayerLogin(player);
        }
    }

    @SubscribeEvent
    public static void onChestClicked(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isCreative() || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = event.getPos();
        StructureMap.get(serverLevel).getStructureAt(serverLevel, pos).ifPresent(structure -> {
            Optional<TileProtectionFlag> tile = com.skd.warhost.core.util.WorldTools.getTile(
                    serverLevel, structure.getProtectionFlagPos(), TileProtectionFlag.class);
            if (tile.isPresent() && tile.get().shouldProtectAgainst(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                player.displayClientMessage(Component.translatable("gui.ancientwarfarenpc.no_chest_access_flag_not_claimed"), true);
            } else {
                for (NpcFaction factionNpc : serverLevel.getEntitiesOfClass(NpcFaction.class, structure.getBB().getAABB())) {
                    if (!factionNpc.isPassive()) {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.FAIL);
                        factionNpc.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
                        player.displayClientMessage(Component.translatable("gui.ancientwarfarenpc.no_chest_access",
                                Character.toUpperCase(factionNpc.getFaction().charAt(0)) + factionNpc.getFaction().substring(1)), true);
                        return;
                    }
                }
            }
        });
    }

    @SubscribeEvent
    public static void playerBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.isCreative() || player.isSpectator() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        StructureMap.get(serverLevel).getStructureAt(serverLevel, event.getPosition().orElse(BlockPos.ZERO))
                .flatMap(structure -> com.skd.warhost.core.util.WorldTools.getTile(
                        serverLevel, structure.getProtectionFlagPos(), TileProtectionFlag.class))
                .ifPresent(tile -> {
                    if (tile.shouldProtectAgainst(player)) {
                        event.setNewSpeed(event.getOriginalSpeed() * 0.01f);
                    }
                });
    }

    @SubscribeEvent
    public static void onBlockBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel
                && event.getPlayer().getMainHandItem().getItem() instanceof com.skd.warhost.npc.item.ItemScythe
                && com.skd.warhost.npc.item.ItemScythe.harvestAround(serverLevel, event.getPos(), event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    private EventHandler() {
    }
}
