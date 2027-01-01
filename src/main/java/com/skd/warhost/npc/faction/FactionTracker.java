package com.skd.warhost.npc.faction;

import com.skd.warhost.npc.gamedata.FactionData;
import com.skd.warhost.npc.gamedata.TeamData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;
import java.util.function.ToIntFunction;

public class FactionTracker {
    public static final FactionTracker INSTANCE = new FactionTracker();

    public void onPlayerLogin(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        FactionData data = FactionData.get(serverLevel);
        data.onPlayerLogin(player);

        TeamData teamData = TeamData.get(serverLevel);
        teamData.checkAndUpdatePlayerTeamMemberships(player);
    }

    public void adjustStandingFor(Level level, String playerName, String factionName, int adjustment) {
        if (level.isClientSide()) {
            throw new IllegalArgumentException("Cannot adjust standing on client world!");
        }
        FactionData data = FactionData.get(level);
        TeamData teamData = TeamData.get(level);
        teamData.adjustStanding(level, data, playerName, factionName, adjustment);
    }

    public void setStandingFor(Level level, String playerName, String factionName, int standing) {
        if (level.isClientSide()) {
            throw new IllegalArgumentException("Cannot set standing on client world!");
        }
        FactionData.get(level).setStandingFor(playerName, factionName, standing);
    }

    public boolean isHostileToPlayer(Level level, UUID playerUUID, String playerName, String factionName) {
        return getStandingFor(level, playerUUID, playerName, factionName) < 0;
    }

    private int getStandingFor(Level level, UUID playerUUID, String playerName, String factionName) {
        return getStandingFor(level, playerName, factionName,
                teamData -> teamData.getWorstStandingFor(level, playerUUID, playerName, factionName, level.getGameTime()));
    }

    public int getStandingFor(Level level, String playerName, String factionName) {
        return getStandingFor(level, playerName, factionName,
                teamData -> teamData.getWorstStandingFor(playerName, factionName, level.getGameTime()));
    }

    private int getStandingFor(Level level, String playerName, String factionName, ToIntFunction<TeamData> getTeamStanding) {
        FactionData data = FactionData.get(level);
        int teamStanding = getTeamStanding.applyAsInt(TeamData.get(level));
        int playerStanding = data.getStandingFor(playerName, factionName);
        return Math.min(playerStanding, teamStanding);
    }
}
