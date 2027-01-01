package com.skd.warhost.core.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;

public interface ISubCommand {
    String getName();

    void register(LiteralArgumentBuilder<CommandSourceStack> parent);
}
