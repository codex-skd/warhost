package com.skd.warhost.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class SimpleSubCommand implements ISubCommand {
    private final String name;
    private final ISubCommandExecutor executor;

    public SimpleSubCommand(String name, ISubCommandExecutor executor) {
        this.name = name;
        this.executor = executor;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
        parent.then(Commands.literal(name).executes(context -> executor.execute(context)));
    }

    public interface ISubCommandExecutor {
        int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }
}
