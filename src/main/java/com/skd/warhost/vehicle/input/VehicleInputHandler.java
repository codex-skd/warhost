package com.skd.warhost.vehicle.input;

import com.skd.warhost.core.input.InputHandler;
import com.skd.warhost.core.input.compat.KeyContexts;
import com.skd.warhost.vehicle.config.AWVehicleStatics;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleMenus;
import com.skd.warhost.vehicle.network.PacketVehicleInput;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashSet;
import java.util.Set;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

@Environment(EnvType.CLIENT)
public class VehicleInputHandler {
    private static final String CATEGORY = "key.categories.warhost.vehicle";

    private static final KeyMapping FORWARD = create(AWVehicleStatics.KEY_VEHICLE_FORWARD, GLFW.GLFW_KEY_W);
    private static final KeyMapping REVERSE = create(AWVehicleStatics.KEY_VEHICLE_REVERSE, GLFW.GLFW_KEY_S);
    private static final KeyMapping LEFT = create(AWVehicleStatics.KEY_VEHICLE_LEFT, GLFW.GLFW_KEY_A);
    private static final KeyMapping RIGHT = create(AWVehicleStatics.KEY_VEHICLE_RIGHT, GLFW.GLFW_KEY_D);
    private static final KeyMapping ASCEND_AIM_UP = create(AWVehicleStatics.KEY_VEHICLE_ASCEND_AIM_UP, GLFW.GLFW_KEY_R);
    private static final KeyMapping DESCEND_AIM_DOWN = create(AWVehicleStatics.KEY_VEHICLE_DESCEND_AIM_DOWN, GLFW.GLFW_KEY_F);
    private static final KeyMapping FIRE = create(AWVehicleStatics.KEY_VEHICLE_FIRE, GLFW.GLFW_KEY_SPACE);
    private static final KeyMapping AMMO_PREV = create(AWVehicleStatics.KEY_VEHICLE_AMMO_PREV, GLFW.GLFW_KEY_T);
    private static final KeyMapping AMMO_NEXT = create(AWVehicleStatics.KEY_VEHICLE_AMMO_NEXT, GLFW.GLFW_KEY_G);
    private static final KeyMapping TURRET_LEFT = create(AWVehicleStatics.KEY_VEHICLE_TURRET_LEFT, GLFW.GLFW_KEY_Z);
    private static final KeyMapping TURRET_RIGHT = create(AWVehicleStatics.KEY_VEHICLE_TURRET_RIGHT, GLFW.GLFW_KEY_X);
    private static final KeyMapping MOUSE_AIM = create(AWVehicleStatics.KEY_VEHICLE_MOUSE_AIM, GLFW.GLFW_KEY_C);
    private static final KeyMapping AMMO_SELECT = create(AWVehicleStatics.KEY_VEHICLE_AMMO_SELECT, GLFW.GLFW_KEY_V);

    private static KeyMapping create(String name, int key) {
        KeyMapping mapping = new KeyMapping(name, key, CATEGORY);
        KeyContexts.set(mapping, VehicleKeyConflictContext.INSTANCE);
        return mapping;
    }

    private static final Set<IVehicleMovementHandler> MOVEMENT_HANDLERS = new LinkedHashSet<>();
    private static boolean initialized = false;

    private VehicleInputHandler() {
    }

    public static void initKeyBindings() {
        KeyBindingHelper.registerKeyBinding(FORWARD);
        KeyBindingHelper.registerKeyBinding(REVERSE);
        KeyBindingHelper.registerKeyBinding(LEFT);
        KeyBindingHelper.registerKeyBinding(RIGHT);
        KeyBindingHelper.registerKeyBinding(ASCEND_AIM_UP);
        KeyBindingHelper.registerKeyBinding(DESCEND_AIM_DOWN);
        KeyBindingHelper.registerKeyBinding(FIRE);
        KeyBindingHelper.registerKeyBinding(AMMO_PREV);
        KeyBindingHelper.registerKeyBinding(AMMO_NEXT);
        KeyBindingHelper.registerKeyBinding(TURRET_LEFT);
        KeyBindingHelper.registerKeyBinding(TURRET_RIGHT);
        KeyBindingHelper.registerKeyBinding(MOUSE_AIM);
        KeyBindingHelper.registerKeyBinding(AMMO_SELECT);
        initCallbacks();
    }

    private static void initCallbacks() {
        if (initialized) {
            return;
        }
        initialized = true;
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(FORWARD, REVERSE, p -> p.setForwardInput((byte) 1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(REVERSE, FORWARD, p -> p.setForwardInput((byte) -1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(RIGHT, LEFT, p -> p.setTurnInput((byte) 1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(LEFT, RIGHT, p -> p.setTurnInput((byte) -1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(ASCEND_AIM_UP, DESCEND_AIM_DOWN, p -> p.setPowerInput((byte) 1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(DESCEND_AIM_DOWN, ASCEND_AIM_UP, p -> p.setPowerInput((byte) -1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(TURRET_RIGHT, TURRET_LEFT, p -> p.setRotationInput((byte) 1)));
        MOVEMENT_HANDLERS.add(new IVehicleMovementHandler.Impl(TURRET_LEFT, TURRET_RIGHT, p -> p.setRotationInput((byte) -1)));

        InputHandler.registerCallback(MOUSE_AIM, () -> AWVehicleStatics.clientSettings.enableMouseAim = !AWVehicleStatics.clientSettings.enableMouseAim);
        InputHandler.registerCallback(FIRE, new VehicleCallback(VehicleInputHandler::handleFireAction));
        InputHandler.registerCallback(ASCEND_AIM_UP, new VehicleCallback(v -> v.firingHelper.handleAimKeyInput(-1, 0)));
        InputHandler.registerCallback(DESCEND_AIM_DOWN, new VehicleCallback(v -> v.firingHelper.handleAimKeyInput(1, 0)));
        InputHandler.registerCallback(TURRET_LEFT, new VehicleCallback(v -> v.firingHelper.handleAimKeyInput(0, -1)));
        InputHandler.registerCallback(TURRET_RIGHT, new VehicleCallback(v -> v.firingHelper.handleAimKeyInput(0, 1)));
        InputHandler.registerCallback(AMMO_NEXT, new VehicleCallback(VehicleBase::setNextAmmo));
        InputHandler.registerCallback(AMMO_PREV, new VehicleCallback(VehicleBase::setPreviousAmmo));
        InputHandler.registerCallback(AMMO_SELECT, new VehicleCallback(VehicleInputHandler::handleAmmoSelectAction));
    }

    private static void handleAmmoSelectAction(VehicleBase vehicle) {
        Minecraft mc = Minecraft.getInstance();
        if (!vehicle.isAmmoLoaded()) {
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.translatable("gui.ancientwarfarevehicles.ammo.no_ammo"), true);
            }
            return;
        }
        if (!vehicle.vehicleType.getValidAmmoTypes().isEmpty()) {
            AWVehicleMenus.openVehicleAmmoSelection(mc.player, vehicle);
        }
    }

    private static void handleFireAction(VehicleBase vehicle) {
        Minecraft mc = Minecraft.getInstance();
        String configName = vehicle.vehicleType.getConfigName();
        if (!vehicle.isAmmoLoaded() && !(configName.equals("battering_ram") || configName.equals("boat_transport")
                || configName.equals("chest_cart"))) {
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.translatable("gui.ancientwarfarevehicles.ammo.no_ammo"), true);
            }
        }
        if (vehicle.isAimable()) {
            vehicle.firingHelper.handleFireInput();
        }
    }

    public static void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (mc.player.getVehicle() instanceof VehicleBase vehicle) {
            handleTickInput(vehicle);
            if (AWVehicleStatics.clientSettings.enableMouseAim && vehicle.tickCount % 5 == 0) {
                handleMouseAimUpdate(vehicle);
            }
        }
    }

    private static void handleMouseAimUpdate(VehicleBase vehicle) {
        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit != null && hit.getType() != HitResult.Type.MISS) {
            vehicle.firingHelper.handleAimInput(hit.getLocation());
        }
    }

    private static void handleTickInput(VehicleBase vehicle) {
        PacketVehicleInput pkt = new PacketVehicleInput(vehicle);
        MOVEMENT_HANDLERS.stream()
                .filter(h -> h.getKeyBinding().isDown() && !h.getReverseKeyBinding().isDown())
                .forEach(h -> h.updatePacket(pkt));
        com.skd.warhost.core.network.NetworkHandler.sendToServer(pkt);
    }

    public static void registerEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(VehicleInputHandler::onClientTick);
    }
}
