package com.skd.warhost.automation.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.automation.tile.warehouse2.WarehouseDebugger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Port of /awwarehouse, exposed as /warhost awwarehouse. */
public final class CommandWarehouse {
    private CommandWarehouse() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("awwarehouse")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    ctx.getSource().sendFailure(Component.translatable("command.aw.warehouse.usage"));
                    return 0;
                })
                .then(Commands.literal("startdebug")
                        .executes(ctx -> run(ctx.getSource(), true, BlockPos.containing(ctx.getSource().getPosition())))
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                .executes(ctx -> run(ctx.getSource(), true, new BlockPos(
                                                        IntegerArgumentType.getInteger(ctx, "x"),
                                                        IntegerArgumentType.getInteger(ctx, "y"),
                                                        IntegerArgumentType.getInteger(ctx, "z"))))))))
                .then(Commands.literal("stopdebug")
                        .executes(ctx -> run(ctx.getSource(), false, BlockPos.containing(ctx.getSource().getPosition())))
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                .executes(ctx -> run(ctx.getSource(), false, new BlockPos(
                                                        IntegerArgumentType.getInteger(ctx, "x"),
                                                        IntegerArgumentType.getInteger(ctx, "y"),
                                                        IntegerArgumentType.getInteger(ctx, "z"))))))));
    }

    private static int run(CommandSourceStack source, boolean start, BlockPos pos) {
        if (start) {
            WarehouseDebugger.startTrackingWarehouse(source.getLevel(), pos);
        } else {
            WarehouseDebugger.stopTrackingWarehouse(source.getLevel(), pos);
        }
        source.sendSuccess(() -> Component.translatable(start ? "command.aw.warehouse.started" : "command.aw.warehouse.stopped"), false);
        return 1;
    }
}
