package com.skd.warhost.core.registry.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Deferred registry facade mirroring NeoForge's {@code DeferredRegister} name and usage on purpose.
 */
public final class DeferredRegister<T> {
    private static final List<DeferredRegister<?>> REGISTERS = new ArrayList<>();

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final List<Registration<T, ? extends T>> registrations = new ArrayList<>();
    private final List<DeferredHolder<T, ? extends T>> entriesView = new ArrayList<>();
    private boolean registrationAttempted;

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = Objects.requireNonNull(registryKey, "registryKey");
        this.namespace = Objects.requireNonNull(namespace, "namespace");
    }

    /** Creates and records a deferred register, mirroring NeoForge's factory signature. */
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        DeferredRegister<T> register = new DeferredRegister<>(registryKey, namespace);
        REGISTERS.add(register);
        return register;
    }

    /** Adds a registration whose factory takes no arguments. */
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> factory) {
        Objects.requireNonNull(factory, "factory");
        return register(name, (Function<ResourceLocation, I>) ignored -> factory.get());
    }

    /** Adds a registration whose factory receives its resulting identifier. */
    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> factory) {
        if (registrationAttempted) {
            throw new IllegalStateException("Cannot add entries after registration has started for " + registryKey.location());
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        ResourceKey<T> key = ResourceKey.create(registryKey, id);
        DeferredHolder<T, I> holder = new DeferredHolder<>(key);
        registrations.add(new Registration<>(holder, factory::apply));
        entriesView.add(holder);
        return holder;
    }

    /** Returns an unmodifiable, insertion-ordered view of entries. */
    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entriesView);
    }

    public String getNamespace() {
        return namespace;
    }

    /** Registers entries once, preserving their declaration order. */
    @SuppressWarnings("unchecked")
    public void registerAll() {
        if (registrationAttempted) {
            throw new IllegalStateException("Deferred register " + registryKey.location() + " for namespace " + namespace + " was already processed");
        }
        registrationAttempted = true;

        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(registryKey.location());
        if (registry == null) {
            throw new IllegalStateException("No built-in registry found for " + registryKey.location());
        }

        for (Registration<T, ? extends T> registration : registrations) {
            registration.register(registry);
        }
    }

    ResourceLocation registryLocation() {
        return registryKey.location();
    }

    static List<DeferredRegister<?>> allRegisters() {
        return Collections.unmodifiableList(REGISTERS);
    }

    private record Registration<T, I extends T>(DeferredHolder<T, I> holder, Factory<I> factory) {
        private void register(Registry<T> registry) {
            I value = Objects.requireNonNull(factory.create(holder.getId()), "Factory returned null for " + holder.getId());
            Registry.register(registry, holder.getId(), value);
            holder.bind(value, registry.getHolderOrThrow(holder.getKey()));
        }
    }

    @FunctionalInterface
    private interface Factory<I> {
        I create(ResourceLocation id);
    }
}
