package com.skd.warhost.npc.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.core.util.StringTools;
import com.skd.warhost.npc.gamedata.Team;
import com.skd.warhost.npc.gamedata.TeamData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class CommandTeams {
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("awteams")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("list").executes(ctx -> {
                    if (ctx.getSource().getLevel() instanceof ServerLevel level) {
                        for (Team team : TeamData.get(level).getTeams()) {
                            ctx.getSource().sendSuccess(() -> Component.literal(team.getName().toString()), false);
                        }
                    }
                    return 1;
                }))
                .then(Commands.literal("describe")
                        .then(Commands.argument("team", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        getTeamNames(ctx.getSource()), builder))
                                .executes(ctx -> {
                                    if (!(ctx.getSource().getLevel() instanceof ServerLevel level)) {
                                        return 0;
                                    }
                                    ResourceLocation name = ResourceLocation.tryParse(StringArgumentType.getString(ctx, "team"));
                                    Optional<Team> team = name == null ? Optional.empty() : TeamData.get(level).getTeam(name);
                                    if (team.isPresent()) {
                                        ctx.getSource().sendSuccess(() -> Component.translatable("command.aw.teams.team_members",
                                                StringTools.joinElements(", ", team.get().getMembers())), false);
                                        outputTeamStandings(ctx.getSource(), team.get());
                                    } else {
                                        ctx.getSource().sendFailure(Component.translatable("command.aw.teams.team_does_not_exist"));
                                    }
                                    return 1;
                                })))
                .then(Commands.literal("player")
                        .executes(ctx -> showPlayer(ctx.getSource(), ctx.getSource().getTextName()))
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        ctx.getSource().getServer().getPlayerNames(), builder))
                                .executes(ctx -> showPlayer(ctx.getSource(), StringArgumentType.getString(ctx, "player")))));
    }

    private static Iterable<String> getTeamNames(CommandSourceStack source) {
        if (source.getLevel() instanceof ServerLevel level) {
            return TeamData.get(level).getTeams().stream().map(team -> team.getName().toString())
                    .collect(Collectors.toList());
        }
        return java.util.Collections.emptyList();
    }

    private static int showPlayer(CommandSourceStack source, String playerName) {
        if (!(source.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.aw.teams.member_of"), false);
        for (Team team : TeamData.get(level).getPlayerTeams(playerName)) {
            source.sendSuccess(() -> Component.translatable("command.aw.teams.team_name", team.getName().toString()), false);
            outputTeamStandings(source, team);
        }
        return 1;
    }

    private static void outputTeamStandings(CommandSourceStack source, Team team) {
        source.sendSuccess(() -> Component.translatable("command.aw.teams.standings"), false);
        team.getFactionStandings().forEach(standing ->
                source.sendSuccess(() -> Component.literal(standing.getKey() + ": " + standing.getValue()), false));
    }

    private CommandTeams() {
    }
}
