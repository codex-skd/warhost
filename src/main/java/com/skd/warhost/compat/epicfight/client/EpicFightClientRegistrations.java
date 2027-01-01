package com.skd.warhost.compat.epicfight.client;

import com.skd.warhost.compat.epicfight.EpicFightRegistrations;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;

import java.util.function.Supplier;

/**
 * Client-only Epic Fight renderer registration. Must only be loaded on the physical client;
 * {@link com.skd.warhost.compat.epicfight.EpicFightCompat} guards the call with the dist check.
 */
public final class EpicFightClientRegistrations {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init() {
        EpicFightClientEventHooks.Registry.ADD_PATCHED_ENTITY.registerEvent(event -> {
            for (Supplier<EntityType<?>> type : EpicFightRegistrations.typeSuppliers()) {
                event.addPatchedEntityRenderer(type.get(),
                        renderType -> new PHumanoidRenderer(Meshes.BIPED, event.getContext(), renderType));
            }
        });
    }

    private EpicFightClientRegistrations() {
    }
}
