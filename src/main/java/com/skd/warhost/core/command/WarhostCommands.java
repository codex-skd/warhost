package com.skd.warhost.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.skd.warhost.core.Registration;
import com.skd.warhost.structure.builder.StructureBuilder;
import com.skd.warhost.structure.command.StructureCommands;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.scanner.StructureScanner;
import com.skd.warhost.structure.scanner.StructureExporter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.io.File;

@Mod.EventBusSubscriber(modid = "warhost", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WarhostCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("warhost")
                .then(Commands.literal("hello")
                        .executes(ctx -> {
                            ctx.getSource().sendSuccess(() -> Component.literal("Warhost ready"), false);
                            return 1;
                        }))
                .then(Commands.literal("spawnnpc")
                        .executes(ctx -> {
                            CommandSourceStack source = ctx.getSource();
                            ServerLevel level = source.getLevel();
                            Vec3 pos = source.getPosition();
                            net.minecraft.world.entity.Entity entity = Registration.NPC_FACTION.get().create(level);
                            if (entity != null) {
                                entity.moveTo(pos.x, pos.y, pos.z, source.getRotation().y, 0.0f);
                                level.addFreshEntity(entity);
                                source.sendSuccess(() -> Component.literal("Spawned faction NPC"), false);
                                return 1;
                            }
                            source.sendFailure(Component.literal("Failed to spawn NPC"));
                            return 0;
                        }))
                .then(Commands.literal("loadtemplates")
                        .then(Commands.argument("path", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String path = StringArgumentType.getString(ctx, "path");
                                    int count = StructureTemplateManager.loadDirectory(new File(path));
                                    ctx.getSource().sendSuccess(() -> Component.literal("Loaded " + count + " templates"), false);
                                    return count;
                                })))
                .then(Commands.literal("buildstructure")
                        .then(Commands.argument("name", StringArgumentType.string())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    StructureTemplate template = StructureTemplateManager.get(name);
                                    if (template == null) {
                                        ctx.getSource().sendFailure(Component.literal("Unknown template: " + name));
                                        return 0;
                                    }
                                    CommandSourceStack source = ctx.getSource();
                                    ServerLevel level = source.getLevel();
                                    Vec3 pos = source.getPosition();
                                    BlockPos origin = new BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
                                    StructureBuilder.buildTicked(level, origin, template, 256);
                                    source.sendSuccess(() -> Component.literal("Started build: " + name), false);
                                    return 1;
                                })))
                .then(Commands.literal("scan")
                        .then(Commands.argument("name", StringArgumentType.string())
                                .executes(ctx -> {
                                    CommandSourceStack source = ctx.getSource();
                                    ServerLevel level = source.getLevel();
                                    Vec3 pos = source.getPosition();
                                    BlockPos center = new BlockPos((int) pos.x, (int) pos.y, (int) pos.z);
                                    BlockPos min = center.offset(-2, 0, -2);
                                    BlockPos max = center.offset(2, 2, 2);
                                    String name = StringArgumentType.getString(ctx, "name");
                                    com.skd.warhost.structure.template.StructureTemplate t = StructureScanner.scan(level, min, max, name);
                                    if (t == null) {
                                        source.sendFailure(Component.literal("Scan failed"));
                                        return 0;
                                    }
                                    try {
                                        StructureExporter.export(t, new File(name + ".aws"));
                                        source.sendSuccess(() -> Component.literal("Scanned and exported " + name + ".aws"), false);
                                    } catch (Exception e) {
                                        source.sendFailure(Component.literal("Export failed: " + e.getMessage()));
                                        return 0;
                                    }
                                    return 1;
                                })))
                .then(StructureCommands.node())
                .then(com.skd.warhost.automation.command.CommandWarehouse.node())
                .then(com.skd.warhost.npc.command.CommandFaction.node())
                .then(com.skd.warhost.npc.command.CommandTeams.node())
                .then(com.skd.warhost.npc.command.CommandDebugAI.node())
                .then(com.skd.warhost.vehicle.command.VehicleCommands.node())
                .then(CommandResearch.node())
                .then(new CommandUtils().node()));
    }

    private WarhostCommands() {
    }
}
