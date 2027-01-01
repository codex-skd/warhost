package com.skd.warhost.core.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.core.registry.ResearchRegistry;
import com.skd.warhost.core.research.ResearchGoal;
import com.skd.warhost.core.research.ResearchTracker;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class CommandResearch {
    private static final String USAGE = "command.aw.research.usage";

    private CommandResearch() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("research")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("add")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder))
                                .then(Commands.argument("goal", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                ResearchRegistry.getAllResearchGoals().stream().map(ResearchGoal::getName), builder))
                                        .executes(context -> {
                                            CommandSourceStack source = context.getSource();
                                            String player = StringArgumentType.getString(context, "player");
                                            String goal = StringArgumentType.getString(context, "goal");
                                            if (!ResearchRegistry.researchExists(goal)) {
                                                source.sendFailure(Component.translatable(USAGE));
                                                return 0;
                                            }
                                            ResearchTracker.INSTANCE.addResearchFromNotes(source.getLevel(), player, goal);
                                            source.sendSuccess(() -> Component.literal("Research added"), false);
                                            return 1;
                                        }))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder))
                                .then(Commands.argument("goal", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                ResearchRegistry.getAllResearchGoals().stream().map(ResearchGoal::getName), builder))
                                        .executes(context -> {
                                            CommandSourceStack source = context.getSource();
                                            String player = StringArgumentType.getString(context, "player");
                                            String goal = StringArgumentType.getString(context, "goal");
                                            if (!ResearchRegistry.researchExists(goal)) {
                                                source.sendFailure(Component.translatable(USAGE));
                                                return 0;
                                            }
                                            ResearchTracker.INSTANCE.removeResearch(source.getLevel(), player, goal);
                                            source.sendSuccess(() -> Component.literal("Research removed"), false);
                                            return 1;
                                        }))))
                .then(Commands.literal("fill")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder))
                                .executes(context -> {
                                    CommandSourceStack source = context.getSource();
                                    ResearchTracker.INSTANCE.fillResearch(source.getLevel(), StringArgumentType.getString(context, "player"));
                                    source.sendSuccess(() -> Component.literal("Research filled"), false);
                                    return 1;
                                })))
                .then(Commands.literal("clear")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder))
                                .executes(context -> {
                                    CommandSourceStack source = context.getSource();
                                    ResearchTracker.INSTANCE.clearResearch(source.getLevel(), StringArgumentType.getString(context, "player"));
                                    source.sendSuccess(() -> Component.literal("Research cleared"), false);
                                    return 1;
                                })));
    }
}
