package com.skd.warhost.core.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketManualReload;
import com.skd.warhost.core.platform.compat.Platform;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CommandUtils extends RootCommand {
    public static final String NAME = "awutils";

    public CommandUtils() {
        registerSubCommand(new EntityListCommand());
        registerSubCommand(new BiomeListCommand());
        registerSubCommand(new BlockListCommand());
        registerSubCommand(new ReloadManualCommand());
        registerSubCommand(new LootTableListCommand());
        registerSubCommand(new ChunkLoadCommand());
    }

    @Override
    public String getName() {
        return NAME;
    }

    private abstract static class ExportCommand implements ISubCommand {
        @Override
        public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
            parent.then(Commands.literal(getName())
                    .executes(context -> export(context.getSource(), getDefaultFileName()))
                    .then(Commands.argument("fileName", StringArgumentType.word())
                            .executes(context -> export(context.getSource(), StringArgumentType.getString(context, "fileName")))));
        }

        private int export(CommandSourceStack source, String fileName) {
            Path directory = Platform.configDir().resolve("warhost").resolve("exports");
            try {
                Files.createDirectories(directory);
                Path file = directory.resolve(fileName);
                List<String> lines = new ArrayList<>();
                lines.add(getHeader());
                lines.addAll(getLines(source));
                Files.write(file, lines);
                source.sendSuccess(() -> Component.literal("File exported to " + file.toAbsolutePath()), false);
                return 1;
            } catch (IOException e) {
                source.sendFailure(Component.literal("Export failed: " + e.getMessage()));
                return 0;
            }
        }

        protected abstract String getHeader();

        protected abstract String getDefaultFileName();

        protected abstract List<String> getLines(CommandSourceStack source);
    }

    private static class EntityListCommand extends ExportCommand {
        @Override
        protected String getHeader() {
            return "Registry Name,Entity Name,Entity Class";
        }

        @Override
        protected String getDefaultFileName() {
            return "entitylist.csv";
        }

        @Override
        protected List<String> getLines(CommandSourceStack source) {
            return BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                    .map(id -> {
                        return BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                                .map(type -> String.join(",", id.toString(), type.getDescriptionId(), type.getCategory().getName()))
                                .orElse(id.toString());
                    })
                    .sorted(Comparator.naturalOrder()).toList();
        }

        @Override
        public String getName() {
            return "exportentities";
        }
    }

    private static class BiomeListCommand extends ExportCommand {
        @Override
        protected String getHeader() {
            return "Registry Name";
        }

        @Override
        protected String getDefaultFileName() {
            return "biomelist.csv";
        }

        @Override
        protected List<String> getLines(CommandSourceStack source) {
            return source.getServer().registryAccess().registryOrThrow(Registries.BIOME).keySet().stream()
                    .map(ResourceLocation::toString).sorted().toList();
        }

        @Override
        public String getName() {
            return "exportbiomes";
        }
    }

    private static class BlockListCommand extends ExportCommand {
        @Override
        protected String getHeader() {
            return "Registry Name,Block Name";
        }

        @Override
        protected String getDefaultFileName() {
            return "blocklist.csv";
        }

        @Override
        protected List<String> getLines(CommandSourceStack source) {
            return BuiltInRegistries.BLOCK.keySet().stream()
                    .map(id -> {
                        var block = BuiltInRegistries.BLOCK.get(id);
                        return String.join(",", id.toString(), block.getName().getString());
                    })
                    .sorted(Comparator.naturalOrder()).toList();
        }

        @Override
        public String getName() {
            return "exportblocks";
        }
    }

    private static class ReloadManualCommand implements ISubCommand {
        @Override
        public String getName() {
            return "reloadmanual";
        }

        @Override
        public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
            parent.then(Commands.literal(getName()).executes(context -> {
                ServerPlayer player = context.getSource().getPlayer();
                if (player != null) {
                    NetworkHandler.sendToPlayer(player, new PacketManualReload());
                }
                return 1;
            }));
        }
    }

    private static class LootTableListCommand extends ExportCommand {
        @Override
        protected String getHeader() {
            return "Registry Name";
        }

        @Override
        protected String getDefaultFileName() {
            return "loottablelist.csv";
        }

        @Override
        protected List<String> getLines(CommandSourceStack source) {
            return source.getServer().reloadableRegistries().getKeys(Registries.LOOT_TABLE).stream()
                    .map(ResourceLocation::toString).sorted().toList();
        }

        @Override
        public String getName() {
            return "exportloottables";
        }
    }

    private static class ChunkLoadCommand implements ISubCommand {
        @Override
        public String getName() {
            return "loadChunks";
        }

        @Override
        public void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
            parent.then(Commands.literal(getName())
                    .then(Commands.argument("diameterInChunks", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                ServerPlayer player = context.getSource().getPlayer();
                                if (player == null) {
                                    return 0;
                                }
                                int range = IntegerArgumentType.getInteger(context, "diameterInChunks");
                                ServerLevel level = player.serverLevel();
                                int centerX = player.chunkPosition().x;
                                int centerZ = player.chunkPosition().z;
                                for (int x = centerX - range; x <= centerX + range; x++) {
                                    for (int z = centerZ - range; z <= centerZ + range; z++) {
                                        level.getChunk(x, z);
                                    }
                                }
                                context.getSource().sendSuccess(() -> Component.literal("Loaded chunks around player"), false);
                                return 1;
                            })));
        }
    }
}
