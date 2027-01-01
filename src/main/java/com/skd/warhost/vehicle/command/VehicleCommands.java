package com.skd.warhost.vehicle.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.types.VehicleType;
import com.skd.warhost.vehicle.registry.VehicleRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Port-only /warhost vehicle command (the original had no vehicle command tree). */
public final class VehicleCommands {
    private VehicleCommands() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("vehicle")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> {
                    ctx.getSource().sendFailure(Component.translatable("command.warhost.vehicle.usage"));
                    return 0;
                })
                .then(Commands.literal("list")
                        .executes(ctx -> {
                            List<String> names = new ArrayList<>();
                            for (IVehicleType type : VehicleType.vehicleTypes) {
                                if (type != null) {
                                    names.add(type.getConfigName());
                                }
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal(String.join(", ", names)), false);
                            return names.size();
                        }))
                .then(Commands.literal("spawn")
                        .then(Commands.argument("type", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(configNames(), builder))
                                .executes(ctx -> spawn(ctx.getSource(), StringArgumentType.getString(ctx, "type"), 0))
                                .then(Commands.argument("level", IntegerArgumentType.integer(0, 4))
                                        .executes(ctx -> spawn(ctx.getSource(), StringArgumentType.getString(ctx, "type"),
                                                IntegerArgumentType.getInteger(ctx, "level"))))))
                .then(Commands.literal("pack")
                        .executes(ctx -> {
                            CommandSourceStack source = ctx.getSource();
                            ServerLevel level = source.getLevel();
                            Vec3 pos = source.getPosition();
                            List<VehicleBase> vehicles = level.getEntitiesOfClass(VehicleBase.class, new AABB(pos, pos).inflate(8));
                            if (vehicles.isEmpty()) {
                                source.sendFailure(Component.literal("No vehicle nearby"));
                                return 0;
                            }
                            vehicles.get(0).packVehicle();
                            source.sendSuccess(() -> Component.literal("Vehicle packed"), false);
                            return 1;
                        }));
    }

    private static List<String> configNames() {
        List<String> names = new ArrayList<>();
        for (IVehicleType type : VehicleType.vehicleTypes) {
            if (type != null) {
                names.add(type.getConfigName());
            }
        }
        return names;
    }

    private static int spawn(CommandSourceStack source, String configName, int level) {
        IVehicleType type = null;
        for (IVehicleType candidate : VehicleType.vehicleTypes) {
            if (candidate != null && candidate.getConfigName().equals(configName)) {
                type = candidate;
                break;
            }
        }
        if (type == null) {
            source.sendFailure(Component.literal("Unknown vehicle type: " + configName));
            return 0;
        }
        Vec3 pos = source.getPosition();
        Optional<VehicleBase> vehicle = VehicleType.getVehicleForType(source.getLevel(), type.getGlobalVehicleType(), level);
        if (vehicle.isEmpty()) {
            source.sendFailure(Component.literal("Failed to create vehicle"));
            return 0;
        }
        vehicle.get().moveTo(pos.x, pos.y, pos.z, source.getRotation().y, 0);
        vehicle.get().localTurretDestRot = vehicle.get().localTurretRotation = vehicle.get().localTurretRotationHome = vehicle.get().getYRot();
        source.getLevel().addFreshEntity(vehicle.get());
        source.sendSuccess(() -> Component.literal("Spawned " + configName + " level " + level), false);
        return 1;
    }
}
