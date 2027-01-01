package com.skd.warhost.vehicle.entity.types;

import com.skd.warhost.vehicle.VehicleVarHelpers.BatteringRamVarHelper;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.materials.VehicleMaterial;
import com.skd.warhost.vehicle.helpers.VehicleFiringVarsHelper;
import com.skd.warhost.vehicle.init.AWVehicleSounds;
import com.skd.warhost.vehicle.registry.ArmorRegistry;
import com.skd.warhost.vehicle.registry.UpgradeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class VehicleTypeBatteringRam extends VehicleType {
    public VehicleTypeBatteringRam(int typeNum) {
        super(typeNum);
        this.configName = "battering_ram";
        this.baseHealth = AWVehicleStatics.vehicleStats.vehicleBatteringRamHealth;
        this.vehicleMaterial = VehicleMaterial.materialWood;
        this.validArmors.add(ArmorRegistry.armorStone);
        this.validArmors.add(ArmorRegistry.armorIron);
        this.validArmors.add(ArmorRegistry.armorObsidian);

        this.validUpgrades.add(UpgradeRegistry.speedUpgrade);
        this.validUpgrades.add(UpgradeRegistry.reloadUpgrade);

        this.width = 2.7f;
        this.height = 2.1f;
        this.mountable = true;
        this.drivable = true;
        this.combatEngine = true;
        this.powerAdjustable = false;
        this.pitchAdjustable = false;
        this.yawAdjustable = false;
        this.riderSits = true;
        this.riderMovesWithTurret = false;
        this.accuracy = 0.99f;
        this.baseStrafeSpeed = 1.f;
        this.baseForwardSpeed = 4.5f * 0.05f;
        this.basePitchMax = 0.f;
        this.basePitchMin = 0.f;
        this.turretRotationMax = 0.f;
        this.turretForwardsOffset = 2.6f;
        this.turretVerticalOffset = 1.8f;
        this.turretHorizontalOffset = -.3f;
        this.minAttackDistance = 1.f;
        this.riderForwardsOffset = 0.f;
        this.riderVerticalOffset = 0.65f;
        this.riderHorizontalOffset = 0.325f;
        this.displayName = "item.vehicleSpawner.8";
        this.displayTooltip.add("item.vehicleSpawner.tooltip.weight");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.mobile");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.noturret");
        this.displayTooltip.add("item.vehicleSpawner.tooltip.ram");
        this.storageBaySize = 0;
        this.armorBaySize = 6;
        this.upgradeBaySize = 3;
    }

    @Override
    public VehicleFiringVarsHelper getFiringVarsHelper(VehicleBase veh) {
        return new BatteringRamVarHelper(veh);
    }

    @Override
    public ResourceLocation getTextureForMaterialLevel(int level) {
        String suffix = level >= 0 && level < 5 ? String.valueOf(level + 1) : "1";
        return ResourceLocation.fromNamespaceAndPath("warhost", "textures/model/vehicle/battering_ram_" + suffix + ".png");
    }

    public static BlockPos[] getEffectedPositions(VehicleBase vehicle) {
        BlockPos[] positions = new BlockPos[7];
        Vec3 offset = vehicle.getMissileOffset();
        float bx = (float) (vehicle.getX() + offset.x);
        float by = (float) (vehicle.getY() + offset.y);
        float bz = (float) (vehicle.getZ() + offset.z);
        BlockPos blockHit = new BlockPos((int) bx, (int) by, (int) bz);

        positions[0] = blockHit;
        positions[1] = new BlockPos(blockHit.getX() - 1, blockHit.getY(), blockHit.getZ());
        positions[2] = new BlockPos(blockHit.getX(), blockHit.getY() - 1, blockHit.getZ());
        positions[3] = new BlockPos(blockHit.getX(), blockHit.getY(), blockHit.getZ() - 1);
        positions[4] = new BlockPos(blockHit.getX() + 1, blockHit.getY(), blockHit.getZ());
        positions[5] = new BlockPos(blockHit.getX(), blockHit.getY() + 1, blockHit.getZ());
        positions[6] = new BlockPos(blockHit.getX(), blockHit.getY(), blockHit.getZ() + 1);
        return positions;
    }

    @Override
    public void playFiringSound(VehicleBase vehicleBase) {
        vehicleBase.playSound(AWVehicleSounds.BATTERING_RAM_LAUNCH.get(), 2, 1);
    }
}
