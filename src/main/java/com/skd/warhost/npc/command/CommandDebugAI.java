package com.skd.warhost.npc.command;

import com.skd.warhost.core.command.ISubCommand;
import com.skd.warhost.core.gamedata.WorldData;
import com.skd.warhost.npc.config.AWNPCStatics;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class CommandDebugAI implements ISubCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("awnpcdebug")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    CommandSourceStack source = ctx.getSource();
                    AWNPCStatics.npcAIDebugMode = !AWNPCStatics.npcAIDebugMode;
                    if (source.getLevel() instanceof ServerLevel level) {
                        WorldData data = WorldData.get(level);
                        data.set("NpcAIDebugMode", AWNPCStatics.npcAIDebugMode);
                    }
                    source.sendSuccess(() -> Component.translatable("command.aw.npcdebug.used"), false);
                    return 1;
                });
    }

    @Override
    public String getName() {
        return "awnpcdebug";
    }

    @Override
    public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
        parent.then(node());
    }
}
