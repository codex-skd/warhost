package com.skd.warhost.structure.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import com.skd.warhost.structure.builder.StructureBuilderWorldGen;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.gamedata.StructureMap;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.worldgen.WorldGenLoader;
import com.skd.warhost.core.platform.compat.Platform;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

/**
 * Port of the original {@code /awstructure} command tree. Exposed as
 * {@code /warhost awstructure ...} so the existing /warhost subcommands keep working.
 */
public final class StructureCommands {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] FACING_SUGGESTIONS = {"north", "east", "south", "west"};

    private StructureCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("awstructure")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    ctx.getSource().sendFailure(Component.translatable("command.aw.structure.usage"));
                    return 0;
                })
                .then(Commands.literal("delete")
                        .then(Commands.argument("templateName", StringArgumentType.string())
                                .executes(ctx -> delete(ctx.getSource(), StringArgumentType.getString(ctx, "templateName"), false))
                                .then(Commands.argument("removeFile", StringArgumentType.word())
                                        .executes(ctx -> delete(ctx.getSource(), StringArgumentType.getString(ctx, "templateName"),
                                                "true".equalsIgnoreCase(StringArgumentType.getString(ctx, "removeFile")))))))
                .then(Commands.literal("build")
                        .then(Commands.argument("templateName", StringArgumentType.string())
                                .then(Commands.argument("x", IntegerArgumentType.integer())
                                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                                        .executes(ctx -> build(ctx.getSource(),
                                                                StringArgumentType.getString(ctx, "templateName"),
                                                                IntegerArgumentType.getInteger(ctx, "x"),
                                                                IntegerArgumentType.getInteger(ctx, "y"),
                                                                IntegerArgumentType.getInteger(ctx, "z"),
                                                                "south"))
                                                        .then(Commands.argument("face", StringArgumentType.word())
                                                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(FACING_SUGGESTIONS, builder))
                                                                .executes(ctx -> build(ctx.getSource(),
                                                                        StringArgumentType.getString(ctx, "templateName"),
                                                                        IntegerArgumentType.getInteger(ctx, "x"),
                                                                        IntegerArgumentType.getInteger(ctx, "y"),
                                                                        IntegerArgumentType.getInteger(ctx, "z"),
                                                                        StringArgumentType.getString(ctx, "face")))))))))
                .then(Commands.literal("reload")
                        .executes(ctx -> {
                            CommandSourceStack source = ctx.getSource();
                            WorldGenLoader.reloadTemplates(source.getServer());
                            source.sendSuccess(() -> Component.translatable("command.aw.structure.reloaded"), false);
                            return 1;
                        }))
                .then(Commands.literal("save")
                        .executes(ctx -> save(ctx.getSource(), null))
                        .then(Commands.argument("templateName", StringArgumentType.word())
                                .executes(ctx -> save(ctx.getSource(), StringArgumentType.getString(ctx, "templateName")))))
                .then(Commands.literal("scannerTp")
                        .then(Commands.argument("templateName", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        com.skd.warhost.structure.tile.ScannerTracker.getTrackedScannerNames(), builder))
                                .executes(ctx -> {
                                    CommandSourceStack source = ctx.getSource();
                                    net.minecraft.server.level.ServerPlayer player = source.getPlayer();
                                    if (player == null) {
                                        return 0;
                                    }
                                    com.skd.warhost.structure.tile.ScannerTracker.ScannerPos pos =
                                            com.skd.warhost.structure.tile.ScannerTracker.getScannerPosByName(
                                                    StringArgumentType.getString(ctx, "templateName"));
                                    if (pos == null) {
                                        source.sendFailure(Component.literal("Scanner not tracked"));
                                        return 0;
                                    }
                                    com.skd.warhost.structure.tile.ScannerTracker.teleportAboveScannerBlock(player, pos);
                                    return 1;
                                })))
                .then(Commands.literal("scannersReexport")
                        .executes(ctx -> reexportScanners(ctx.getSource(), false))
                        .then(Commands.argument("reloadMainSettings", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                .executes(ctx -> reexportScanners(ctx.getSource(),
                                        com.mojang.brigadier.arguments.BoolArgumentType.getBool(ctx, "reloadMainSettings")))))
                .then(Commands.literal("showBoundingBoxes")
                        .executes(ctx -> toggleBoundingBoxes(ctx.getSource(), true)))
                .then(Commands.literal("hideBoundingBoxes")
                        .executes(ctx -> toggleBoundingBoxes(ctx.getSource(), false)))
                .then(Commands.literal("name")
                        .executes(ctx -> {
                            CommandSourceStack source = ctx.getSource();
                            ServerLevel level = source.getLevel();
                            BlockPos pos = BlockPos.containing(source.getPosition());
                            Optional<StructureEntry> structure = StructureMap.get(level).getStructureAt(level, pos);
                            source.sendSuccess(() -> structure
                                    .map(entry -> Component.translatable("command.aw.structure.name", entry.getName()))
                                    .orElseGet(() -> Component.translatable("command.aw.structure.no_structure")), false);
                            return 1;
                        }))
                .then(StatsCommands.node());
    }

    private static int build(CommandSourceStack source, String name, int x, int y, int z, String faceName) {
        StructureTemplate template = StructureTemplateManager.get(name);
        if (template == null) {
            source.sendFailure(Component.translatable("command.aw.structure.not_found", name));
            return 0;
        }
        Direction face = Direction.byName(faceName.toLowerCase(Locale.ROOT));
        if (face == null) {
            face = Direction.SOUTH;
        }
        new StructureBuilderWorldGen(source.getLevel(), template, face, new BlockPos(x, y, z)).instantConstruction();
        source.sendSuccess(() -> Component.translatable("command.aw.structure.built", name, x, y, z), false);
        return 1;
    }

    private static int save(CommandSourceStack source, String templateName) {
        net.minecraft.server.level.ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Player required"));
            return 0;
        }
        net.minecraft.world.item.ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            source.sendFailure(Component.translatable("command.aw.structure.incomplete_data"));
            return 0;
        }
        com.skd.warhost.structure.item.ItemStructureSettings settings =
                com.skd.warhost.structure.item.ItemStructureSettings.getSettingsFor(stack);
        if (!settings.hasPos1() || !settings.hasPos2() || !settings.hasBuildKey()) {
            source.sendFailure(Component.translatable("command.aw.structure.incomplete_data"));
            return 0;
        }
        String name = settings.hasName() ? settings.name() : templateName;
        if (name == null || name.isEmpty()) {
            source.sendFailure(Component.translatable("command.aw.structure.incomplete_data"));
            return 0;
        }
        com.skd.warhost.structure.item.ItemStructureScanner.setStructureName(stack, name);
        if (com.skd.warhost.structure.item.ItemStructureScanner.scanStructure(source.getLevel(), stack)) {
            source.sendSuccess(() -> Component.translatable("command.aw.structure.exported", name), false);
            return 1;
        }
        source.sendFailure(Component.translatable("command.aw.structure.incomplete_data"));
        return 0;
    }

    private static int reexportScanners(CommandSourceStack source, boolean reloadMainSettings) {
        net.minecraft.server.level.ServerPlayer player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        com.skd.warhost.structure.tile.ScannerTracker.reexportAll(player, reloadMainSettings);
        return 1;
    }

    private static int toggleBoundingBoxes(CommandSourceStack source, boolean show) {
        net.minecraft.server.level.ServerPlayer player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        com.skd.warhost.core.network.NetworkHandler.sendToPlayer(player,
                new com.skd.warhost.structure.network.PacketShowBoundingBoxes(show));
        return 1;
    }

    private static int delete(CommandSourceStack source, String name, boolean removeFile) {
        if (!StructureTemplateManager.removeTemplate(name)) {
            source.sendFailure(Component.translatable("command.aw.structure.not_found", name));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.aw.structure.template_removed", name), false);
        if (removeFile) {
            if (deleteTemplateFile(name)) {
                source.sendSuccess(() -> Component.translatable("command.aw.structure.file_deleted", name), false);
            } else {
                source.sendSuccess(() -> Component.translatable("command.aw.structure.file_not_found", name), false);
            }
        }
        return 1;
    }

    private static boolean deleteTemplateFile(String name) {
        Path includeDirectory = Platform.configDir().resolve("warhost").resolve("structures").resolve("included");
        Path file = includeDirectory.resolve(name + ".aws").normalize();
        // Never allow the template name to escape the include directory.
        if (!file.startsWith(includeDirectory.normalize())) {
            return false;
        }
        if (!Files.exists(file)) {
            return false;
        }
        try {
            Files.delete(file);
        } catch (IOException e) {
            LOGGER.error("Unable to delete file {}", file, e);
        }
        return true;
    }
}
