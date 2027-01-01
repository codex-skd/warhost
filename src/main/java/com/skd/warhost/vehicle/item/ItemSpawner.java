package com.skd.warhost.vehicle.item;

import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.types.VehicleType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemSpawner extends ItemBaseVehicle {
    public ItemSpawner(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public Component getName(ItemStack stack) {
        int type = VehicleItemData.getVehicleType(stack);
        IVehicleType vehicle = VehicleType.getVehicleType(type);
        if (vehicle != null) {
            return Component.translatable(vehicle.getDisplayName() + ".name");
        }
        return super.getName(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (stack.isEmpty()) {
            return InteractionResultHolder.fail(stack);
        }
        if (!VehicleItemData.getSpawnData(stack).isEmpty()) {
            if (rayTraceAndSpawnVehicle(level, player, hand, stack)) {
                return InteractionResultHolder.fail(stack);
            }
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    private boolean rayTraceAndSpawnVehicle(Level level, Player player, InteractionHand hand, ItemStack stack) {
        CompoundTag tag = VehicleItemData.getSpawnData(stack);
        int materialLevel = tag.getInt(VehicleItemData.LEVEL_TAG);
        int type = VehicleItemData.getVehicleType(stack);
        Optional<VehicleBase> v = VehicleType.getVehicleForType(level, type, materialLevel);
        if (v.isEmpty()) {
            return true;
        }
        VehicleBase vehicle = v.get();
        if (tag.contains(VehicleItemData.HEALTH_TAG)) {
            vehicle.setHealth(tag.getFloat(VehicleItemData.HEALTH_TAG));
        }
        BlockHitResult rayTrace = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (rayTrace.getType() != HitResult.Type.BLOCK) {
            return true;
        }
        this.spawnVehicle(level, player, vehicle, rayTrace);
        if (!player.isCreative()) {
            stack.shrink(1);
            if (stack.getCount() <= 0) {
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
        }
        return false;
    }

    private void spawnVehicle(Level level, Player player, VehicleBase vehicle, BlockHitResult rayTrace) {
        Vec3 hitVec = rayTrace.getLocation();
        if (rayTrace.getDirection().getAxis().isHorizontal()) {
            Vec3 dirVec = new Vec3(rayTrace.getDirection().getStepX(), 0, rayTrace.getDirection().getStepZ());
            float halfWidth = vehicle.getBbWidth() / 2f;
            hitVec = hitVec.add(dirVec.x * halfWidth, 0, dirVec.z * halfWidth);
        }
        vehicle.moveTo(hitVec.x, hitVec.y, hitVec.z, -player.getYRot() + 180, 0);
        vehicle.localTurretDestRot = vehicle.localTurretRotation = vehicle.localTurretRotationHome = vehicle.getYRot();
        if (AWVehicleStatics.generalSettings.useVehicleSetupTime) {
            vehicle.setSetupState(true, 100);
        }
        level.addFreshEntity(vehicle);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = VehicleItemData.getSpawnData(stack);
        if (!tag.isEmpty()) {
            int materialLevel = tag.getInt(VehicleItemData.LEVEL_TAG);
            tooltip.add(Component.literal("Material Level: " + materialLevel).withStyle(ChatFormatting.GRAY));
            if (tag.contains(VehicleItemData.HEALTH_TAG)) {
                tooltip.add(Component.literal("Vehicle Health: " + tag.getFloat(VehicleItemData.HEALTH_TAG)).withStyle(ChatFormatting.GRAY));
            }
            IVehicleType type = VehicleType.getVehicleType(VehicleItemData.getVehicleType(stack));
            if (type != null) {
                for (String line : type.getDisplayTooltip()) {
                    tooltip.add(Component.translatable(line).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    public static List<ItemStack> getDisplayItems() {
        List<ItemStack> items = new ArrayList<>();
        for (IVehicleType type : VehicleType.vehicleTypes) {
            if (type == null || type.getMaterialType() == null || !type.isEnabled()) {
                continue;
            }
            for (int i = 0; i < type.getMaterialType().getNumOfLevels(); i++) {
                items.add(type.getStackForLevel(i));
            }
        }
        return items;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @SuppressWarnings("unused")
    private static BlockPos toBlockPos(Vec3 vec) {
        return BlockPos.containing(vec);
    }
}
