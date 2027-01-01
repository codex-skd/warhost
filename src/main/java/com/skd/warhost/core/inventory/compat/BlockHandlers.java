package com.skd.warhost.core.inventory.compat;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public final class BlockHandlers {
    @FunctionalInterface
    private interface Provider<T extends BlockEntity> {
        @Nullable
        IItemHandler get(T blockEntity, @Nullable Direction side);
    }

    private static final Map<BlockEntityType<?>, Provider<?>> PROVIDERS = new HashMap<>();

    private BlockHandlers() {
    }

    public static <T extends BlockEntity> void register(BlockEntityType<T> type,
            BiFunction<T, @Nullable Direction, @Nullable IItemHandler> provider) {
        Provider<T> handlerProvider = provider::apply;
        PROVIDERS.put(type, handlerProvider);
        ItemStorage.SIDED.registerForBlockEntity((blockEntity, side) -> {
            IItemHandler handler = handlerProvider.get(blockEntity, side);
            return handler == null ? null : TransferBridge.asStorage(handler);
        }, type);
    }

    public static void install() {
        HandlerLookup.setLookup((level, pos, side) -> {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                Provider<?> provider = PROVIDERS.get(blockEntity.getType());
                if (provider != null) {
                    return get(provider, blockEntity, side);
                }
            }
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, side);
            return storage == null ? null : TransferBridge.asHandler(storage);
        });
    }

    private static <T extends BlockEntity> IItemHandler get(Provider<T> provider, BlockEntity blockEntity,
            @Nullable Direction side) {
        // The map is keyed by the exact BlockEntityType, so the entity has the provider's type T.
        @SuppressWarnings("unchecked")
        T typed = (T) blockEntity;
        return provider.get(typed, side);
    }
}
