package com.skd.warhost.npc.gamedata;

import com.skd.warhost.core.owner.TeamViewerRegistry;
import com.skd.warhost.core.util.NBTHelper;
import com.skd.warhost.npc.faction.FactionEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class TeamData extends SavedData {
    public static final String DATA_NAME = "AWTeamData";
    private static TeamData clientData;
    private static Level clientLevel;

    private HashMap<String, Set<Team>> playerTeamsLookup = new HashMap<>();
    private HashMap<ResourceLocation, Team> teams = new HashMap<>();
    private Map<String, Set<LeavingTeam>> playerLeavingTeams = new HashMap<>();

    private static final int LEAVING_EXPIRATION_TIME = 5 * 20 * 60 * 20;
    private static final int LEAVING_CHECK_INTERVAL = 20 * 60;
    private long nextLeavingCheck = Long.MIN_VALUE;
    private static final int MEMBERSHIP_CHECK_INTERVAL = 20 * 5;
    private long nextMembershipCheck = Long.MIN_VALUE;

    public TeamData() {
    }

    public TeamData(CompoundTag tag) {
        read(tag);
    }

    public static TeamData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            if (clientData == null || clientLevel != level) {
                clientLevel = level;
                clientData = new TeamData();
            }
            return clientData;
        }
        return serverLevel.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TeamData::new, (tag, provider) -> new TeamData(tag), null), DATA_NAME);
    }

    private void addTeamMemberUpdateStanding(ResourceLocation teamName, String playerName, FactionData factionData) {
        Team team = addTeamMember(teamName, playerName);
        com.skd.warhost.core.network.NetworkHandler.sendToAllPlayers(
                new com.skd.warhost.npc.network.PacketTeamMembershipUpdate(teamName, playerName,
                        com.skd.warhost.npc.network.PacketTeamMembershipUpdate.Action.ADD));
        team.updateFactionStandings(factionData, playerName);
        com.skd.warhost.core.network.NetworkHandler.sendToAllPlayers(
                new com.skd.warhost.npc.network.PacketTeamStandingsUpdate(teamName, team.getFactionStandings()));
        setDirty();
    }

    public Team addTeamMember(ResourceLocation teamName, String playerName) {
        Team team = teams.computeIfAbsent(teamName, Team::new);
        team.addMember(playerName);
        playerTeamsLookup.computeIfAbsent(playerName, key -> new HashSet<>()).add(team);

        if (playerLeavingTeams.containsKey(playerName)) {
            playerLeavingTeams.get(playerName).removeIf(leavingTeam -> leavingTeam.getTeamName().equals(teamName));
        }
        setDirty();
        return team;
    }

    private void removeTeamMember(ResourceLocation teamName, String player, long totalWorldTime) {
        removeTeamMember(teamName, player, totalWorldTime, true);
    }

    public void removeTeamMember(ResourceLocation teamName, String player, long totalWorldTime, boolean isServer) {
        Team team = teams.get(teamName);
        if (team == null) {
            return;
        }
        team.removeMember(player);
        if (playerTeamsLookup.containsKey(player)) {
            playerTeamsLookup.get(player).remove(team);
        }
        addToPlayerLeavingTeams(teamName, player, totalWorldTime);
        if (isServer) {
            com.skd.warhost.core.network.NetworkHandler.sendToAllPlayers(
                    new com.skd.warhost.npc.network.PacketTeamMembershipUpdate(teamName, player,
                            com.skd.warhost.npc.network.PacketTeamMembershipUpdate.Action.REMOVE));
        }
        setDirty();
    }

    private void addToPlayerLeavingTeams(ResourceLocation teamName, String player, long totalWorldTime) {
        playerLeavingTeams.computeIfAbsent(player, key -> new HashSet<>())
                .add(new LeavingTeam(totalWorldTime, teamName));
    }

    private void read(CompoundTag nbt) {
        ListTag teamsNBT = nbt.getList("teams", Tag.TAG_COMPOUND);
        for (int i = 0; i < teamsNBT.size(); i++) {
            Team team = Team.deserializeNBT(teamsNBT.getCompound(i));
            teams.put(team.getName(), team);
            for (String member : team.getMembers()) {
                playerTeamsLookup.computeIfAbsent(member, key -> new HashSet<>()).add(team);
            }
        }
        playerLeavingTeams = NBTHelper.getMap(nbt.getList("playerLeavingTeams", Tag.TAG_COMPOUND),
                t -> t.getString("playerName"),
                t -> NBTHelper.getSet(t.getList("leavingTeams", Tag.TAG_COMPOUND),
                        leavingTeamNBT -> LeavingTeam.deserializeNBT((CompoundTag) leavingTeamNBT)));
    }

    @Override
    public CompoundTag save(CompoundTag compound, HolderLookup.Provider registries) {
        ListTag teamsNBT = new ListTag();
        for (Team team : teams.values()) {
            teamsNBT.add(team.serializeNBT());
        }
        if (!teamsNBT.isEmpty()) {
            compound.put("teams", teamsNBT);
        }
        compound.put("playerLeavingTeams", NBTHelper.mapToCompoundList(playerLeavingTeams,
                (tag, key) -> tag.putString("playerName", key),
                (tag, leavingTeams) -> tag.put("leavingTeams", NBTHelper.getTagList(leavingTeams, LeavingTeam::serializeNBT))));
        return compound;
    }

    public void checkAndUpdatePlayerTeamMemberships(Player player) {
        String playerName = player.getName().getString();
        Set<ResourceLocation> teamNames = TeamViewerRegistry.getPlayerTeamNames(player.level(), player.getUUID(), playerName);

        FactionData factionData = FactionData.get(player.level());
        for (ResourceLocation teamName : teamNames) {
            addTeamMemberUpdateStanding(teamName, playerName, factionData);
        }

        if (playerTeamsLookup.containsKey(playerName)) {
            for (Team team : new HashSet<>(playerTeamsLookup.get(playerName))) {
                if (!teamNames.contains(team.getName())) {
                    removeTeamMember(team.getName(), playerName, player.level().getGameTime());
                }
            }
        }
    }

    public int getWorstStandingFor(Level level, UUID playerUUID, String playerName, String factionName, long totalWorldTime) {
        if (!level.isClientSide()) {
            checkTeamMembershipChanges(level, playerUUID, playerName);
        }
        return getWorstStandingFor(playerName, factionName, totalWorldTime);
    }

    public int getWorstStandingFor(String playerName, String factionName, long totalWorldTime) {
        int currentStanding = getWorstCurrentTeamsStanding(playerName, factionName);
        int leavingStanding = getWorstLeavingTeamStanding(playerName, factionName, totalWorldTime);
        return Math.min(currentStanding, leavingStanding);
    }

    private void checkTeamMembershipChanges(Level level, UUID playerUUID, String playerName) {
        if (nextMembershipCheck > level.getGameTime()) {
            return;
        }
        nextMembershipCheck = level.getGameTime() + MEMBERSHIP_CHECK_INTERVAL;

        Set<String> domainsToRefresh = TeamViewerRegistry.getRegularlyCheckedViewerNames();
        Set<ResourceLocation> currentPlayerTeamNames = TeamViewerRegistry.getRegularlyCheckedPlayerTeamNames(level, playerUUID, playerName);

        Set<ResourceLocation> teamsToRemoveFrom = new HashSet<>();
        Set<Team> playerTeams = playerTeamsLookup.getOrDefault(playerName, new HashSet<>());
        for (Team team : playerTeams) {
            ResourceLocation teamName = team.getName();
            if (domainsToRefresh.contains(teamName.getNamespace()) && !currentPlayerTeamNames.contains(teamName)) {
                teamsToRemoveFrom.add(teamName);
            }
        }

        teamsToRemoveFrom.forEach(teamName -> removeTeamMember(teamName, playerName, level.getGameTime()));

        for (ResourceLocation teamName : currentPlayerTeamNames) {
            if (!teams.containsKey(teamName) || !teams.get(teamName).isMember(playerName)) {
                addTeamMemberUpdateStanding(teamName, playerName, FactionData.get(level));
            }
        }
    }

    private int getWorstCurrentTeamsStanding(String playerName, String factionName) {
        int worstStanding = Integer.MAX_VALUE;
        if (!playerTeamsLookup.containsKey(playerName)) {
            return worstStanding;
        }
        for (Team team : playerTeamsLookup.get(playerName)) {
            worstStanding = Math.min(worstStanding, team.getFactionStanding(factionName));
        }
        return worstStanding;
    }

    private int getWorstLeavingTeamStanding(String playerName, String factionName, long totalWorldTime) {
        checkLeavingExpiration(totalWorldTime);
        int worstStanding = Integer.MAX_VALUE;
        if (playerLeavingTeams.containsKey(playerName)) {
            for (LeavingTeam team : playerLeavingTeams.get(playerName)) {
                if (teams.containsKey(team.getTeamName())) {
                    worstStanding = Math.min(worstStanding, teams.get(team.getTeamName()).getFactionStanding(factionName));
                }
            }
        }
        return worstStanding;
    }

    private void checkLeavingExpiration(long totalWorldTime) {
        if (nextLeavingCheck > totalWorldTime) {
            return;
        }
        nextLeavingCheck = totalWorldTime + LEAVING_CHECK_INTERVAL;
        for (Set<LeavingTeam> leavingTeams : playerLeavingTeams.values()) {
            leavingTeams.removeIf(leavingTeam -> leavingTeam.getLeftWorldTime() + LEAVING_EXPIRATION_TIME < totalWorldTime);
        }
    }

    public void adjustStanding(Level level, FactionData factionData, String playerName, String factionName, int change) {
        Player player = level.players().stream()
                .filter(p -> p.getName().getString().equals(playerName)).findFirst().orElse(null);
        if (player != null && !level.isClientSide()) {
            checkTeamMembershipChanges(level, player.getUUID(), playerName);
        }

        if (!playerTeamsLookup.containsKey(playerName)) {
            factionData.adjustStandingFor(level, playerName, factionName, change);
            return;
        }

        factionData.adjustStandingFor(level, playerName, factionName, change);
        for (Team team : playerTeamsLookup.get(playerName)) {
            team.adjustStandingFor(level, factionData, factionName, change, playerName);
            com.skd.warhost.core.network.NetworkHandler.sendToAllPlayers(
                    new com.skd.warhost.npc.network.PacketTeamStandingUpdate(team.getName(), factionName,
                            team.getFactionStanding(factionName)));
        }
        setDirty();
    }

    public void updateTeamStandings(ResourceLocation teamName, FactionEntry factionEntry) {
        if (teams.containsKey(teamName)) {
            teams.get(teamName).setFactionStandings(factionEntry);
        }
        setDirty();
    }

    public void updateTeamStanding(ResourceLocation teamName, String factionName, int standing) {
        if (teams.containsKey(teamName)) {
            teams.get(teamName).setFactionStanding(factionName, standing);
        }
        setDirty();
    }

    public Collection<Team> getTeams() {
        return teams.values();
    }

    public Optional<Team> getTeam(ResourceLocation teamName) {
        return Optional.ofNullable(teams.get(teamName));
    }

    public Set<Team> getPlayerTeams(String playerName) {
        return playerTeamsLookup.getOrDefault(playerName, new HashSet<>());
    }

    private static class LeavingTeam {
        private final long leftWorldTime;
        private final ResourceLocation teamName;

        private LeavingTeam(long leftWorldTime, ResourceLocation teamName) {
            this.leftWorldTime = leftWorldTime;
            this.teamName = teamName;
        }

        private long getLeftWorldTime() {
            return leftWorldTime;
        }

        private ResourceLocation getTeamName() {
            return teamName;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            return teamName.equals(((LeavingTeam) o).teamName);
        }

        @Override
        public int hashCode() {
            return teamName.hashCode();
        }

        public CompoundTag serializeNBT() {
            CompoundTag ret = new CompoundTag();
            ret.putLong("leftWorldTime", leftWorldTime);
            ret.putString("teamName", teamName.toString());
            return ret;
        }

        public static LeavingTeam deserializeNBT(CompoundTag tag) {
            ResourceLocation name = ResourceLocation.tryParse(tag.getString("teamName"));
            return new LeavingTeam(tag.getLong("leftWorldTime"),
                    name == null ? ResourceLocation.fromNamespaceAndPath("minecraft", "unknown") : name);
        }
    }
}
