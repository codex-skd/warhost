package com.skd.warhost.core.research;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketResearchInit;
import com.skd.warhost.core.network.PacketResearchStart;
import com.skd.warhost.core.network.PacketResearchUpdate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ResearchTracker {
    public static final ResearchTracker INSTANCE = new ResearchTracker();
    private final ResearchData clientData;

    private ResearchTracker() {
        clientData = new ResearchData();
    }

    @SubscribeEvent
    public static void playerLogInEvent(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ResearchData data = ResearchData.get(player.serverLevel());
            data.onPlayerLogin(player.getScoreboardName());
            NetworkHandler.sendToPlayer(player, new PacketResearchInit(data));
        }
    }

    public void clearResearch(Level world, String playerName) {
        if (world.isClientSide()) {
            clientData.clearResearchFor(playerName);
        } else {
            getResearchData(world).clearResearchFor(playerName);
            NetworkHandler.sendToAllPlayers(new PacketResearchInit(getResearchData(world)));
        }
    }

    public void removeResearch(Level world, String playerName, String research) {
        if (world.isClientSide()) {
            clientData.removeResearchFrom(playerName, research);
        } else {
            getResearchData(world).removeResearchFrom(playerName, research);
            NetworkHandler.sendToAllPlayers(new PacketResearchInit(getResearchData(world)));
        }
    }

    public void fillResearch(Level world, String playerName) {
        if (world.isClientSide()) {
            clientData.fillResearchFor(playerName);
        } else {
            getResearchData(world).fillResearchFor(playerName);
            NetworkHandler.sendToAllPlayers(new PacketResearchInit(getResearchData(world)));
        }
    }

    public void addResearch(Level world, String playerName, String research) {
        if (world.isClientSide()) {
            clientData.addResearchTo(playerName, research);
        } else {
            getResearchData(world).addResearchTo(playerName, research);
            NetworkHandler.sendToAllPlayers(new PacketResearchUpdate(playerName, research, true, true));
        }
    }

    public boolean hasPlayerCompleted(Level world, String player, String research) {
        if (world.isClientSide()) {
            return clientData.hasPlayerCompletedResearch(player, research);
        }
        return getResearchData(world).hasPlayerCompletedResearch(player, research);
    }

    public boolean addResearchFromNotes(Level world, String player, String research) {
        if (hasPlayerCompleted(world, player, research)) {
            return false;
        }
        addResearch(world, player, research);
        return true;
    }

    public boolean addProgressFromNotes(Level world, String player, String research) {
        if (world.isClientSide()) {
            return false;
        }
        ResearchGoal goal = com.skd.warhost.core.registry.ResearchRegistry.getResearch(research);
        return goal != null && getResearchData(world).addProgress(player, goal.getTotalResearchTime() / 4);
    }

    public Set<String> getCompletedResearchFor(Level world, String playerName) {
        if (world.isClientSide()) {
            return clientData.getResearchFor(playerName);
        }
        return getResearchData(world).getResearchFor(playerName);
    }

    public List<String> getResearchQueueFor(Level world, String playerName) {
        if (world.isClientSide()) {
            return Collections.emptyList();
        }
        return getResearchData(world).getQueuedResearch(playerName);
    }

    public Set<String> getResearchableGoals(Level world, String playerName) {
        if (world.isClientSide()) {
            return clientData.getResearchableGoals(playerName);
        }
        return getResearchData(world).getResearchableGoals(playerName);
    }

    private ResearchData getResearchData(Level world) {
        if (world.isClientSide()) {
            return clientData;
        }
        return ResearchData.get((ServerLevel) world);
    }

    public void onClientResearchReceived(CompoundTag researchDataTag) {
        this.clientData.readFromNBT(researchDataTag);
    }

    public Optional<String> getCurrentGoal(Level world, String playerName) {
        if (world.isClientSide()) {
            return clientData.getInProgressResearch(playerName);
        }
        return getResearchData(world).getInProgressResearch(playerName);
    }

    public int getProgress(Level world, String playerName) {
        if (world.isClientSide()) {
            return clientData.getResearchProgress(playerName);
        }
        return getResearchData(world).getResearchProgress(playerName);
    }

    public void setProgress(Level world, String playerName, int progress) {
        if (world.isClientSide()) {
            clientData.setCurrentResearchProgress(playerName, progress);
        } else {
            getResearchData(world).setCurrentResearchProgress(playerName, progress);
        }
    }

    public void removeQueuedGoal(Level world, String playerName, String goal) {
        if (world.isClientSide()) {
            clientData.removeQueuedResearch(playerName, goal);
        } else {
            getResearchData(world).removeQueuedResearch(playerName, goal);
            NetworkHandler.sendToAllPlayers(new PacketResearchUpdate(playerName, goal, false, false));
        }
    }

    public void addQueuedGoal(Level world, String playerName, String goal) {
        if (world.isClientSide()) {
            clientData.addQueuedResearch(playerName, goal);
        } else {
            getResearchData(world).addQueuedResearch(playerName, goal);
            NetworkHandler.sendToAllPlayers(new PacketResearchUpdate(playerName, goal, true, false));
        }
    }

    public void startResearch(Level world, String playerName, String goal) {
        if (world.isClientSide()) {
            clientData.startResearch(playerName, goal);
        } else {
            getResearchData(world).startResearch(playerName, goal);
            NetworkHandler.sendToAllPlayers(new PacketResearchStart(playerName, goal, true));
        }
    }

    public void finishResearch(Level world, String playerName, String goal) {
        if (world.isClientSide()) {
            clientData.finishResearch(playerName, goal);
        } else {
            getResearchData(world).finishResearch(playerName, goal);
            NetworkHandler.sendToAllPlayers(new PacketResearchStart(playerName, goal, false));
        }
    }
}
