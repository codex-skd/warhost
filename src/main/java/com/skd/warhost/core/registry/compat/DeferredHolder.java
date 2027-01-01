package com.skd.warhost.core.registry.compat;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/**
 * Deferred value holder mirroring NeoForge's {@code DeferredHolder} name and usage on purpose.
 */
public final class DeferredHolder<T, I extends T> implements Holder<T>, Supplier<I> {
    private final ResourceKey<T> key;
    private I value;
    private Holder.Reference<T> reference;

    DeferredHolder(ResourceKey<T> key) {
        this.key = Objects.requireNonNull(key, "key");
    }

    /** Creates an unbound holder for the given registry and identifier. */
    public static <T> DeferredHolder<T, T> create(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id) {
        return new DeferredHolder<>(ResourceKey.create(registryKey, id));
    }

    @Override
    public I get() {
        if (value == null) {
            throw new IllegalStateException("Deferred value " + key.location() + " has not been registered yet");
        }
        return value;
    }

    @Override
    public I value() {
        return get();
    }

    /** Returns the registry key represented by this deferred holder. */
    public ResourceKey<T> getKey() {
        return key;
    }

    /** Returns the identifier represented by this deferred holder. */
    public ResourceLocation getId() {
        return key.location();
    }

    @Override
    public boolean isBound() {
        return reference != null;
    }

    void bind(I registeredValue, Holder.Reference<T> registeredReference) {
        if (isBound()) {
            throw new IllegalStateException("Deferred value " + key.location() + " has already been registered");
        }
        value = Objects.requireNonNull(registeredValue, "registeredValue");
        reference = Objects.requireNonNull(registeredReference, "registeredReference");
    }

    private Holder.Reference<T> reference() {
        if (reference == null) {
            throw new IllegalStateException("Deferred value " + key.location() + " has not been registered yet");
        }
        return reference;
    }

    @Override
    public boolean is(ResourceLocation location) {
        return reference().is(location);
    }

    @Override
    public boolean is(ResourceKey<T> otherKey) {
        return reference().is(otherKey);
    }

    @Override
    public boolean is(Predicate<ResourceKey<T>> predicate) {
        return reference().is(predicate);
    }

    @Override
    public boolean is(Holder<T> other) {
        return reference().is(other);
    }

    @Override
    public boolean is(TagKey<T> tag) {
        return reference().is(tag);
    }

    @Override
    public Stream<TagKey<T>> tags() {
        return reference().tags();
    }

    @Override
    public Either<ResourceKey<T>, T> unwrap() {
        return reference().unwrap();
    }

    @Override
    public Optional<ResourceKey<T>> unwrapKey() {
        return reference().unwrapKey();
    }

    @Override
    public boolean canSerializeIn(HolderOwner<T> owner) {
        return reference().canSerializeIn(owner);
    }

    @Override
    public Holder.Kind kind() {
        return reference().kind();
    }
}
