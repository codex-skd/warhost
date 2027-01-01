package com.skd.warhost.core.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 1.12 parent command tree adapted to Brigadier: subcommands attach their own literals.
 */
public abstract class ParentCommand implements ISubCommand {
    private final Map<String, ISubCommand> subCommands = new TreeMap<>();

    protected ParentCommand() {
    }

    protected void registerSubCommand(ISubCommand subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(Locale.ROOT), subCommand);
    }

    @Override
    public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
        subCommands.values().forEach(subCommand -> subCommand.register(parent));
    }

    public Map<String, ISubCommand> getSubCommands() {
        return subCommands;
    }
}
