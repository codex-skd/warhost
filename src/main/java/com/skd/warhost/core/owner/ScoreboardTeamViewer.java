package com.skd.warhost.core.owner;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

public class ScoreboardTeamViewer implements ITeamViewer {
    @Override
    public boolean areTeamMates(Level world, UUID player1, UUID player2, String playerName1, String playerName2) {
        return player1.equals(player2) || isSameTeam(world, playerName1, playerName2);
    }

    @Override
    public boolean areFriendly(Level world, UUID player1, @Nullable UUID player2, String playerName1, String playerName2) {
        return playerName1.equals(playerName2) || player1.equals(player2) || isSameTeam(world, playerName1, playerName2);
    }

    @Override
    public Set<ResourceLocation> getPlayerTeamNames(Level world, UUID playerId, String playerName) {
        PlayerTeam team = world.getScoreboard().getPlayersTeam(playerName);
        if (team == null) {
            return Collections.emptySet();
        }
        ResourceLocation key = ResourceLocation.tryParse(team.getName());
        if (key == null) {
            key = ResourceLocation.fromNamespaceAndPath("minecraft", team.getName().toLowerCase().replace(' ', '_'));
        }
        return Collections.singleton(key);
    }

    @Override
    public String getName() {
        return "minecraft";
    }

    private boolean isSameTeam(Level world, String playerName1, String playerName2) {
        var team = world.getScoreboard().getPlayersTeam(playerName1);
        return team != null && team.isAlliedTo(world.getScoreboard().getPlayersTeam(playerName2));
    }
}
