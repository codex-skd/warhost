package com.skd.warhost.structure.template;

import com.mojang.logging.LogUtils;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.types.VehicleType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vehicle placement rule ported from the 1.12 awVehicle plugin. Unlike the generic entity rule the
 * vehicle yaw and turret yaw turn against the structure rotation.
 */
public class TemplateRuleVehicle extends TemplateRuleEntity {
    public static final String PLUGIN_NAME = "AWVehicle";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<Integer> UNSUPPORTED_TYPES_LOGGED = ConcurrentHashMap.newKeySet();

    private float turretRotation;

    @Override
    public void parseFromText(String data) {
        super.parseFromText(data);
        if (parsedRule != null && parsedRule.contains("turretRotation", Tag.TAG_ANY_NUMERIC)) {
            turretRotation = parsedRule.getFloat("turretRotation");
        }
    }

    @Override
    protected Entity createEntity(Level level) {
        int type = tag == null ? -1 : tag.getInt("vehType");
        int materialLevel = tag == null ? 0 : tag.getInt("matLvl");
        IVehicleType vehicleType = VehicleType.getVehicleType(type);
        if (vehicleType == null || !vehicleType.isEnabled()) {
            setFailureReason("skip: unavailable vehType " + type);
            if (UNSUPPORTED_TYPES_LOGGED.add(type)) {
                LOGGER.warn("Skipping AWVehicle rules with vehType {} (missing or disabled type)", type);
            }
            return null;
        }
        Optional<VehicleBase> vehicle = VehicleType.getVehicleForType(level, type, materialLevel);
        if (vehicle.isEmpty()) {
            setFailureReason("could not create vehicle type " + type);
            return null;
        }
        return vehicle.get();
    }

    @Override
    protected void updateEntityOnPlacement(Level level, Entity entity, int turns, BlockPos pos) {
        super.updateEntityOnPlacement(level, entity, turns, pos);
        entity.setYRot((rotation - 90.0f * turns) % 360.0f);
        if (entity instanceof VehicleBase vehicle) {
            float turret = (turretRotation - 90.0f * turns) % 360.0f;
            vehicle.localTurretRotation = turret;
            vehicle.localTurretDestRot = turret;
        }
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }
}
