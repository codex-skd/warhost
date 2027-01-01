package com.skd.warhost.core.registry.compat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/**
 * Registry bootstrap for the compat layer, whose registry-facing names mirror NeoForge on purpose.
 * Call this from {@code onInitialize}, passing every recorded deferred register so their declaring
 * classes are loaded before validation and registration.
 */
public final class RegistryBootstrap {
    // Same relative order as vanilla; the NPC spawn egg item resolves its entity type while it is being created.
    private static final List<ResourceLocation> REGISTRY_ORDER = List.of(
            Registries.SOUND_EVENT.location(),
            Registries.BLOCK.location(),
            Registries.ENTITY_TYPE.location(),
            Registries.ITEM.location(),
            Registries.BLOCK_ENTITY_TYPE.location(),
            Registries.MENU.location(),
            Registries.RECIPE_TYPE.location(),
            Registries.RECIPE_SERIALIZER.location(),
            Registries.CREATIVE_MODE_TAB.location());

    private RegistryBootstrap() {
    }

    /**
     * Registers each recorded deferred register once in the established registry order.
     * The given registers must contain every recorded register by identity so their declaring
     * classes are loaded; throws if one is missing or if a new register class initializes too late.
     */
    public static void registerAll(DeferredRegister<?>... registers) {
        List<DeferredRegister<?>> recorded = DeferredRegister.allRegisters();
        List<ResourceLocation> missing = new ArrayList<>();
        for (DeferredRegister<?> register : recorded) {
            boolean passed = false;
            for (DeferredRegister<?> given : registers) {
                if (given == register) {
                    passed = true;
                    break;
                }
            }
            if (!passed) {
                missing.add(register.registryLocation());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Deferred register(s) not passed to RegistryBootstrap.registerAll: " + missing);
        }
        int initialCount = recorded.size();
        List<DeferredRegister<?>> remaining = new ArrayList<>(recorded);
        Set<DeferredRegister<?>> processed = new HashSet<>();

        for (ResourceLocation registryLocation : REGISTRY_ORDER) {
            for (DeferredRegister<?> register : remaining) {
                if (register.registryLocation().equals(registryLocation)) {
                    register.registerAll();
                    processed.add(register);
                }
            }
        }

        for (DeferredRegister<?> register : remaining) {
            if (processed.add(register)) {
                register.registerAll();
            }
        }

        if (DeferredRegister.allRegisters().size() != initialCount) {
            throw new IllegalStateException("A deferred register class initialized too late during registration; its entries would be silently lost");
        }
    }
}
