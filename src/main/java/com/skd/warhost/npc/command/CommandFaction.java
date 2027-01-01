package com.skd.warhost.npc.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.npc.faction.FactionTracker;
import com.skd.warhost.npc.registry.FactionRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class CommandFaction {
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("awfaction")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("get")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        ctx.getSource().getServer().getPlayerNames(), builder))
                                .executes(ctx -> showFactionStandings(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "player")))));
    }

    private static int showFactionStandings(CommandSourceStack source, String playerName) {
        Level level = source.getLevel();
        source.sendSuccess(() -> Component.translatable("command.aw.faction.status.player", playerName), false);
        for (String faction : FactionRegistry.getFactionNames()) {
            int standing = FactionTracker.INSTANCE.getStandingFor(level, playerName, faction);
            source.sendSuccess(() -> Component.translatable("command.aw.faction.status.value", faction, standing), false);
        }
        return 1;
    }

    private CommandFaction() {
    }
}
